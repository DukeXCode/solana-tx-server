package ch.dukex.solana_tx_server.api

import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import java.lang.IllegalArgumentException

class WSHandler(
    val solanaService: SolanaService
) {
    suspend fun handleSession(session: WebSocketSession) {
        for (frame in session.incoming) {
            when (frame) {
                is Frame.Text -> {
                    val message = Json.decodeFromString<CustomWSMessage>(frame.readText())
                    handleMessage(session, message)
                }

                else -> throw IllegalArgumentException("Only text messages are supported")
            }
        }
    }

    private suspend fun handleMessage(session: WebSocketSession, message: CustomWSMessage) {
        when (message) {
            is CustomWSMessage.PaymentRequest -> {
                session.send("Payment request received")
            }
        }
    }
}
