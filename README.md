# Solana TX Server

## Code Formatting

This project is formatted with ktfmt ([IntelliJ Plugin](https://plugins.jetbrains.com/plugin/14912-ktfmt))

## Tasks

- [ ] Use Flyway for db migration
- [ ] Specify versions in build.gradle
- [ ] Verify transaction amount
- [ ] Monitor transaction via WS-Endpoint: [Docs](https://solana.com/docs/rpc/websocket/signaturesubscribe)
- [ ] Keep track of all transaction states (currently only PENDING and CONFIRMED)
