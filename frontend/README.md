# solana-tx-server — payment demo frontend

A small showcase UI for the Kotlin WebSocket server in this repo. One click
opens a Solana Pay session; the server pushes back a payment URL, the URL
becomes a QR code, and the moment the on-chain transaction lands the card
flips to **Paid** via WebSocket.

## Stack

- **Bun** (>= 1.3) for the dev server and runtime
- **React 19** + **TypeScript 5**
- **`qrcode`** for QR rendering
- No router, no state library, no CSS framework — hand-rolled CSS

## Run

The frontend talks to the backend over WebSocket. Start the backend first.

```sh
# 1. Backend (in repo root)
export PUBLIC_KEY=... DB_PORT=5432 DB_NAME=solana DB_USER=postgres DB_PASSWORD=...
./gradlew run

# 2. Frontend (in another terminal)
cd frontend
bun install
bun run dev
```

The dev server prints a URL — open it (defaults to `http://localhost:3000`).
The "Create payment session" button is enabled once the WebSocket reports
`Connected`.

## Demo flow

1. Click **Create payment session**. A card appears with a QR code.
2. Scan the QR with a devnet wallet (Phantom, Solflare, etc.) and send
   `0.1 SOL`. The `reference` field of the Solana Pay URL is the
   server-generated base58 public key — that's what the server's
   `PaymentSessionMonitor` polls for.
3. Within ~10 seconds (one monitor poll) the card transitions to **Paid**:
   the border lights up gold, the status dot stops pulsing, the text flips
   to "Paid".

Multiple sessions can be in flight at once — each click adds a new card on
top of the stack.

## File layout

```
frontend/
├── index.html              entry, imports src/main.tsx
├── package.json
├── tsconfig.json
└── src/
    ├── main.tsx            React mount
    ├── App.tsx             orchestrator: WS, card list, create button
    ├── styles.css          all styles + design tokens
    ├── constants.ts        WS_URL, DEMO_AMOUNT, DEMO_MERCHANT_ID
    ├── lib/
    │   └── protocol.ts     types matching server's CustomWSMessage
    ├── hooks/
    │   └── useWebSocket.ts persistent WS with exponential backoff
    └── components/
        ├── PaymentCard.tsx
        ├── ConnectionPill.tsx
        └── CreateButton.tsx
```

## Retargeting the demo

Edit `src/constants.ts`:

```ts
export const WS_URL = "ws://localhost:8080/connect";
export const DEMO_AMOUNT = 0.1;       // SOL
export const DEMO_MERCHANT_ID = "demo-merchant";
```

`DEMO_AMOUNT` must be `> 0`; `DEMO_MERCHANT_ID` must be non-blank (the
server validates both).

## Known caveat: reconnect fragility

The server's `PaymentSessionMonitor` holds a `WebSocketSession` reference
per pending payment and sends `PaymentCompleted` directly to it. If the
client disconnects while a payment is still pending, the next monitor poll
will try to send on a closed session — at best the message is dropped, at
worst the monitor coroutine throws. This is a server-side issue, not
addressed here (no server changes were permitted for this demo).

The frontend's mitigation: when the WebSocket status leaves `open`, any
in-flight pending sessions are immediately marked as **Connection lost**
(grey status, no pulsing dot). They stay on screen but will not receive
a `Paid` transition.
