package ch.dukex.solana_tx_server.api

import ch.dukex.solana_tx_server.MonitorCallback
import ch.dukex.solana_tx_server.PaymentSession
import ch.dukex.solana_tx_server.PaymentSessionMonitor
import ch.dukex.solana_tx_server.db.PaymentSessionRepository
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.sol4k.Keypair

class WSHandler(
    private val solanaService: SolanaService,
    private val repository: PaymentSessionRepository,
    private val monitor: PaymentSessionMonitor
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
                if (message.amount <= 0) {
                    session.send("Invalid request: amount must be greater than 0")
                    return
                }
                if (message.merchantId.isBlank()) {
                    session.send("Invalid request: merchantId must not be empty")
                    return
                }
                val paymentSession = createPaymentSession(message)
                session.send(
                    createGeneratePaymentUrlMessage(paymentSession.amount, paymentSession.reference)
                )
                monitor.addSession(
                    paymentSession,
                    MonitorCallback(session) {
                        it.send(
                            createMessageOnTransactionCompleted(
                                paymentSession.reference, paymentSession.merchantId
                            )
                        )
                    })
            }

            else -> session.send("Message not recognized")
        }
    }

    private fun createPaymentSession(message: CustomWSMessage.PaymentRequest): PaymentSession {
        val paymentSession =
            PaymentSession(
                reference = Keypair.generate().publicKey.toBase58(),
                amount = message.amount,
                merchantId = message.merchantId
            )
        return repository.createPaymentSession(paymentSession)
    }

    private fun createGeneratePaymentUrlMessage(amount: Double, reference: String): String {
        val paymentUrl = solanaService.createPaymentUrl(amount, reference)
        val message = CustomWSMessage.PaymentUrlGenerated(paymentUrl)
        return Json.encodeToString(message)
    }

    private fun createMessageOnTransactionCompleted(reference: String, merchantId: String): String {
        val message = CustomWSMessage.PaymentCompleted(reference, merchantId)
        return Json.encodeToString(message)
    }
}
