import { useCallback, useRef, useState } from "react";
import { ConnectionPill } from "./components/ConnectionPill";
import { CreateButton } from "./components/CreateButton";
import { PaymentCard } from "./components/PaymentCard";
import { useWebSocket, type WSStatus } from "./hooks/useWebSocket";
import {
  parseReferenceFromUrl,
  type ClientMessage,
  type ServerMessage,
  type Session,
} from "./lib/protocol";
import { DEMO_AMOUNT, DEMO_MERCHANT_ID, WS_URL } from "./constants";

type PendingRequest = { amount: number; merchantId: string };

export function App() {
  const [sessions, setSessions] = useState<Map<string, Session>>(() => new Map());
  const [status, setStatus] = useState<WSStatus>("connecting");
  const pendingRequestsRef = useRef<PendingRequest[]>([]);

  const onMessage = useCallback((msg: ServerMessage) => {
    if (msg.type === "PaymentUrlGenerated") {
      const reference = parseReferenceFromUrl(msg.paymentUrl);
      const pending = pendingRequestsRef.current.shift();
      if (!reference || !pending) {
        console.warn("[ws] unexpected PaymentUrlGenerated", msg);
        return;
      }
      setSessions((prev) => {
        const next = new Map(prev);
        next.set(reference, {
          reference,
          amount: pending.amount,
          merchantId: pending.merchantId,
          status: "pending",
          paymentUrl: msg.paymentUrl,
        });
        return next;
      });
    } else if (msg.type === "PaymentCompleted") {
      setSessions((prev) => {
        const existing = prev.get(msg.reference);
        if (!existing) return prev;
        const next = new Map(prev);
        next.set(msg.reference, { ...existing, status: "paid" });
        return next;
      });
    }
  }, []);

  const onStatusChange = useCallback((next: WSStatus) => {
    setStatus(next);
    if (next !== "open") {
      // Connection lost — mark any pending sessions as lost. The server's
      // PaymentSessionMonitor still holds a reference to the closed
      // WebSocketSession for those sessions, so we cannot recover them
      // without a server change.
      pendingRequestsRef.current = [];
      setSessions((prev) => {
        let changed = false;
        const nextMap = new Map(prev);
        for (const [ref, session] of prev) {
          if (session.status === "pending") {
            nextMap.set(ref, { ...session, status: "lost" });
            changed = true;
          }
        }
        return changed ? nextMap : prev;
      });
    }
  }, []);

  const { send } = useWebSocket(WS_URL, { onMessage, onStatusChange });

  const handleCreate = useCallback(() => {
    if (status !== "open") return;
    const payload: ClientMessage = {
      type: "PaymentRequest",
      amount: DEMO_AMOUNT,
      merchantId: DEMO_MERCHANT_ID,
    };
    pendingRequestsRef.current.push({
      amount: payload.amount,
      merchantId: payload.merchantId,
    });
    send(payload);
  }, [send, status]);

  const ordered = Array.from(sessions.values()).reverse();

  return (
    <div className="app">
      <header className="app__header">
        <div className="app__brand">
          <span className="app__brand-mark" aria-hidden>
            ◐
          </span>
          <span className="app__brand-name">solana-tx-server</span>
          <span className="app__brand-tag">payment demo</span>
        </div>
        <ConnectionPill status={status} />
      </header>

      <main className="app__main">
        <section className="app__intro">
          <h1 className="app__title">Awaiting payments</h1>
          <p className="app__subtitle">
            Each click opens a new Solana Pay session. Scan the QR with a
            wallet on devnet — confirmation arrives over WebSocket in real time.
          </p>
        </section>

        <section className="stack" aria-label="Payment sessions">
          {ordered.length === 0 ? (
            <div className="stack__empty">
              <span className="stack__empty-glyph" aria-hidden>
                ⌖
              </span>
              <p className="stack__empty-text">
                No sessions yet. Create one below to begin.
              </p>
            </div>
          ) : (
            ordered.map((session) => (
              <PaymentCard key={session.reference} session={session} />
            ))
          )}
        </section>

        <CreateButton onClick={handleCreate} disabled={status !== "open"} />
      </main>

      <footer className="app__footer">
        <span>devnet</span>
        <span className="app__footer-sep" aria-hidden>
          ·
        </span>
        <span>merchant: {DEMO_MERCHANT_ID}</span>
        <span className="app__footer-sep" aria-hidden>
          ·
        </span>
        <span>amount: {DEMO_AMOUNT} SOL</span>
      </footer>
    </div>
  );
}
