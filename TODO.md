# TODO — Public Showcase Prep

## Critical (Fix Before Making Public)

- [x] Replace all `println()` with SLF4J logging (~~`SolanaService.kt:31`~~, `Airdrop.kt:12`)
- [x] Move `Airdrop.kt` to `src/test` or delete it — it's a dev script, not production code
- [x] Fix unsafe `!!` null assertions in `Schema.kt:57-60`
- [x] Set WebSocket frame size limit in `Sockets.kt:16` (currently `Long.MAX_VALUE`)
- [x] Set log level to `INFO` in `logback.xml` (currently `trace`)

## High Priority

- [x] Write a proper README — what the project does, architecture overview, env vars, how to run
- [x] Make database host configurable via env var (`DatabaseFactory.kt:12` hardcodes `localhost`)
- [x] Add input validation for `PaymentRequest` in `WSHandler.kt` (amount > 0, non-empty merchantId)
- [x] Improve exception handling in `SolanaService.kt:27-33` — currently swallows all RPC errors silently
- [x] Validate environment variables on startup (`Environment.kt`)

## Medium Priority

- [ ] Add Flyway for database migrations (replace manual `db_init.sql`)
- [ ] Add ktlint step to GitHub Actions CI workflow
- [ ] Make polling interval configurable (`PaymentSessionMonitor.kt:19` hardcodes 10s)
- [ ] Pin all dependency versions explicitly in `build.gradle.kts`
- [ ] Add graceful shutdown to `PaymentSessionMonitor.kt`

## Nice to Have

- [ ] Add a `Dockerfile`
- [ ] Add code coverage reporting to CI
- [ ] Add a `/health` endpoint
- [ ] Move hardcoded test wallet keys out of `SolanaRpcClientTest.kt` and `SolanaServiceTest.kt`
- [ ] Make DB connection pool size configurable (`DatabaseFactory.kt:16` hardcodes 10)
