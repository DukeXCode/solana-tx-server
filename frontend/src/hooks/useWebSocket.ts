import { useCallback, useEffect, useRef, useState } from "react";
import type { ClientMessage, ServerMessage } from "../lib/protocol";

export type WSStatus = "connecting" | "open" | "reconnecting" | "closed";

type Options = {
  onMessage: (msg: ServerMessage) => void;
  onStatusChange?: (status: WSStatus) => void;
};

const RECONNECT_BASE_MS = 1_000;
const RECONNECT_CAP_MS = 10_000;

export function useWebSocket(url: string, { onMessage, onStatusChange }: Options) {
  const [status, setStatus] = useState<WSStatus>("connecting");
  const wsRef = useRef<WebSocket | null>(null);
  const reconnectAttemptsRef = useRef(0);
  const reconnectTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const unmountedRef = useRef(false);

  const onMessageRef = useRef(onMessage);
  const onStatusChangeRef = useRef(onStatusChange);
  onMessageRef.current = onMessage;
  onStatusChangeRef.current = onStatusChange;

  const updateStatus = useCallback((next: WSStatus) => {
    setStatus(next);
    onStatusChangeRef.current?.(next);
  }, []);

  useEffect(() => {
    unmountedRef.current = false;

    const connect = () => {
      if (unmountedRef.current) return;

      const isReconnect = reconnectAttemptsRef.current > 0;
      updateStatus(isReconnect ? "reconnecting" : "connecting");

      let ws: WebSocket;
      try {
        ws = new WebSocket(url);
      } catch {
        scheduleReconnect();
        return;
      }
      wsRef.current = ws;

      ws.onopen = () => {
        if (unmountedRef.current) {
          ws.close();
          return;
        }
        reconnectAttemptsRef.current = 0;
        updateStatus("open");
      };

      ws.onmessage = (event) => {
        if (unmountedRef.current) return;
        try {
          const parsed = JSON.parse(event.data as string) as ServerMessage;
          onMessageRef.current(parsed);
        } catch (err) {
          console.error("[ws] failed to parse message", err, event.data);
        }
      };

      ws.onerror = () => {
        // The close handler will fire next; no action needed here.
      };

      ws.onclose = () => {
        if (unmountedRef.current) return;
        wsRef.current = null;
        scheduleReconnect();
      };
    };

    const scheduleReconnect = () => {
      const attempt = reconnectAttemptsRef.current++;
      const delay = Math.min(RECONNECT_BASE_MS * 2 ** attempt, RECONNECT_CAP_MS);
      updateStatus("reconnecting");
      reconnectTimerRef.current = setTimeout(connect, delay);
    };

    connect();

    return () => {
      unmountedRef.current = true;
      if (reconnectTimerRef.current) clearTimeout(reconnectTimerRef.current);
      wsRef.current?.close();
      wsRef.current = null;
      updateStatus("closed");
    };
  }, [url, updateStatus]);

  const send = useCallback((msg: ClientMessage) => {
    const ws = wsRef.current;
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send(JSON.stringify(msg));
    }
  }, []);

  return { status, send };
}
