import { useEffect, useRef, useState } from "react";
import QRCode from "qrcode";
import type { Session } from "../lib/protocol";

type Props = {
  session: Session;
  onPaid?: () => void;
};

const QR_SIZE = 240;

export function PaymentCard({ session }: Props) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [copyState, setCopyState] = useState<"idle" | "copied" | "error">("idle");
  const [refCopyState, setRefCopyState] = useState<"idle" | "copied">("idle");
  const copyTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const refCopyTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas || !session.paymentUrl) return;

    QRCode.toCanvas(canvas, session.paymentUrl, {
      width: QR_SIZE,
      margin: 1,
      errorCorrectionLevel: "M",
      color: {
        dark: "#0E0D0B",
        light: "#F2EFE9",
      },
    }).catch((err) => {
      console.error("[qr] failed to render", err);
    });
  }, [session.paymentUrl]);

  useEffect(() => {
    return () => {
      if (copyTimerRef.current) clearTimeout(copyTimerRef.current);
      if (refCopyTimerRef.current) clearTimeout(refCopyTimerRef.current);
    };
  }, []);

  const copyUrl = async () => {
    if (!session.paymentUrl) return;
    try {
      await navigator.clipboard.writeText(session.paymentUrl);
      setCopyState("copied");
    } catch (err) {
      console.error("[clipboard] failed", err);
      setCopyState("error");
    }
    if (copyTimerRef.current) clearTimeout(copyTimerRef.current);
    copyTimerRef.current = setTimeout(() => setCopyState("idle"), 1500);
  };

  const copyRef = async () => {
    try {
      await navigator.clipboard.writeText(session.reference);
      setRefCopyState("copied");
    } catch (err) {
      console.error("[clipboard] failed", err);
    }
    if (refCopyTimerRef.current) clearTimeout(refCopyTimerRef.current);
    refCopyTimerRef.current = setTimeout(() => setRefCopyState("idle"), 1500);
  };

  const truncatedRef = `${session.reference.slice(0, 4)}…${session.reference.slice(-4)}`;
  const isPaid = session.status === "paid";

  return (
    <article
      className={`card${isPaid ? " card--paid" : ""}`}
      data-reference={session.reference}
    >
      <header className="card__header">
        <div className="card__amount">
          <span className="card__amount-value">{session.amount}</span>
          <span className="card__amount-unit">SOL</span>
        </div>
        <div className="card__status" data-status={session.status}>
          <span className="card__status-dot" aria-hidden />
          <span className="card__status-label">
            {isPaid ? "Paid" : "Waiting for payment…"}
          </span>
        </div>
      </header>

      <div className="card__qr">
        {session.paymentUrl ? (
          <canvas
            ref={canvasRef}
            width={QR_SIZE}
            height={QR_SIZE}
            aria-label="Solana Pay QR code"
          />
        ) : (
          <div className="card__qr-skeleton" aria-hidden />
        )}
      </div>

      <button
        type="button"
        className="card__copy"
        onClick={copyUrl}
        disabled={!session.paymentUrl}
      >
        {copyState === "copied"
          ? "Copied ✓"
          : copyState === "error"
            ? "Copy failed"
            : "Copy Solana Pay URL"}
      </button>

      <div className="card__ref">
        <span className="card__ref-label">ref</span>
        <code className="card__ref-value">{truncatedRef}</code>
        <button
          type="button"
          className="card__ref-copy"
          onClick={copyRef}
          aria-label="Copy reference"
        >
          {refCopyState === "copied" ? "✓" : "⧉"}
        </button>
      </div>
    </article>
  );
}
