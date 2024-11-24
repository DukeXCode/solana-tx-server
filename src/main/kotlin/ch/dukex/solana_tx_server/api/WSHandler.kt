package ch.dukex.solana_tx_server.api

import ch.dukex.solana_tx_server.PaymentSession
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.sol4k.Keypair

class WSHandler(
    private val solanaService: SolanaService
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
                session.send(createGeneratePaymentUrlMessage(paymentSession.amount, paymentSession.reference))
                session.send(createMessageOnTransactionCompleted(paymentSession.reference, paymentSession.merchantId))
            }

            else -> session.send("Message not recognized")
        }
    }

    private fun createGeneratePaymentUrlMessage(amount: Double, reference: String): String {
        val paymentUrl = solanaService.createPaymentUrl(amount, reference)
        val message = CustomWSMessage.PaymentUrlGenerated(paymentUrl)
        return Json.encodeToString(message)
    }

    private suspend fun createMessageOnTransactionCompleted(reference: String, merchantId: String): String {
        coroutineScope {
            launch { trackTransaction(reference) }.join()
        }
        val message = CustomWSMessage.PaymentCompleted(reference, merchantId)
        return Json.encodeToString(message)
    }

    private suspend fun trackTransaction(reference: String) {
        var isCompleted = false
        while (!isCompleted) {
            coroutineScope {
                launch {
                    val transaction = solanaService.findTransactionByReference(reference) ?: return@launch
                    isCompleted = transaction.signature.confirmationStatus == "finalized"
                }.join()
            }
            delay(5_000)
        }
    }
}
