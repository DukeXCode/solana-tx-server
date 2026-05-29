# Solana TX Server

A small showcase project exploring real-time payment confirmation on Solana via WebSocket + RPC polling. A client opens a WebSocket, asks for a payment, gets back a [Solana Pay](https://docs.solanapay.com/) URL, and is notified the moment the on-chain transaction lands.

## Status

Showcase / work-in-progress. Targets Solana **devnet** only — the RPC endpoint is hardcoded in `SolanaRpcClient.kt`. See [`TODO.md`](./TODO.md) for outstanding work before this is production-ready.

## Architecture

Kotlin + [Ktor](https://ktor.io) WebSocket server, Postgres persistence via [ktorm](https://www.ktorm.org), Solana RPC access via [sol4k](https://github.com/sol4k/sol4k). Clients exchange three message types over WebSocket: `PaymentRequest`, `PaymentUrlGenerated`, `PaymentCompleted` (sealed class in `api/CustomWSMessage.kt`).

Components:

- `Application.kt` — entrypoint; starts the Netty server on `:8080` and launches the background monitor.
- `api/Sockets.kt`, `api/WSHandler.kt` — WebSocket endpoint `/connect`; handles incoming messages.
- `service/SolanaService.kt` — builds Solana Pay URLs and looks up transactions by reference key.
- `PaymentSessionMonitor.kt` — polls the chain every 10s for pending sessions and fires callbacks when a matching transaction is found.
- `db/Schema.kt`, `db/DatabaseFactory.kt` — ktorm-backed `payment_session` table; schema in `src/main/resources/db_init.sql`.

Payment flow:

```
Client                  Server                  Solana RPC
  │── PaymentRequest ────▶│
  │                        │── persist session ──▶ Postgres
  │◀── PaymentUrlGenerated│
  │                        │── poll signatures ──▶│   (every 10s)
  │                        │◀── tx found ─────────│
  │◀── PaymentCompleted ──│
```

## Environment variables

| Variable      | Purpose                                                           |
| ------------- |-------------------------------------------------------------------|
| `PUBLIC_KEY`  | Merchant Solana public key — receives funds, embedded in the URL  |
| `DB_PORT`     | Postgres port                                                     |
| `DB_HOST`    | Postres database hostname, default `localhost`                    |
| `DB_NAME`     | Postgres database name                                            |
| `DB_USER`     | Postgres user                                                     |
| `DB_PASSWORD` | Postgres password                                                 |

## Running

Requires JDK 21 and a running Postgres with the schema from `src/main/resources/db_init.sql` applied.

```sh
export PUBLIC_KEY=... DB_PORT=5432 DB_NAME=solana DB_USER=postgres DB_PASSWORD=...
./gradlew run
```

The server listens on `:8080`; connect a WebSocket client to `ws://localhost:8080/connect`.
