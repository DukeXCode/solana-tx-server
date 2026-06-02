import type { WSStatus } from "../hooks/useWebSocket";

type Props = { status: WSStatus };

const LABEL: Record<WSStatus, string> = {
  connecting: "Connecting",
  open: "Connected",
  reconnecting: "Reconnecting",
  closed: "Disconnected",
};

export function ConnectionPill({ status }: Props) {
  return (
    <div className={`pill pill--${status}`} role="status" aria-live="polite">
      <span className="pill__dot" aria-hidden />
      <span className="pill__label">{LABEL[status]}</span>
    </div>
  );
}
