package ch.dukex.solana_tx_server.api

import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import kotlin.time.Duration.Companion.seconds

fun Application.configureSockets() {
    install(WebSockets) {
        pingPeriod = 15.seconds
        timeout = 15.seconds
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }
    routing {
        webSocket("/connect") {
            WSHandler(SolanaService()).handleSession(this)
        }
    }
}
