package ch.dukex.solana_tx_server.api

import ch.dukex.solana_tx_server.PaymentSession
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.sol4k.Keypair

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
                val paymentSession = PaymentSession(
                    reference = Keypair.generate().publicKey.toBase58(),
                    amount = message.amount,
                    merchantId = message.merchantId
                )
                session.send(createGeneratePaymentUrlMessage(message.amount, paymentSession.reference))
            }
            else -> session.send("Message not recognized")
        }
    }

    private fun createGeneratePaymentUrlMessage(amount: Double, reference: String): String {
        val paymentUrl = solanaService.createPaymentUrl(amount, reference)
        val message = CustomWSMessage.PaymentUrlGenerated(paymentUrl)
        return Json.encodeToString(message)
    }
}
