package ch.dukex.solana_tx_server

import ch.dukex.solana_tx_server.db.PaymentSessionRepository
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.coroutines.delay
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds

class PaymentSessionMonitor(
    private val solanaService: SolanaService,
    private val repository: PaymentSessionRepository,
    private val sessionAndCallbacks: MutableMap<PaymentSession, MonitorCallback> = ConcurrentHashMap(),
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun addSession(paymentSession: PaymentSession, callback: MonitorCallback) {
        sessionAndCallbacks += paymentSession to callback
    }

    suspend fun monitor() {
        while (true) {
            delay(10.seconds)
            log.trace("monitoring sessions: {}", sessionAndCallbacks)
            for (item in sessionAndCallbacks) {
                log.trace("monitoring session with ref: {}", item.key)
                val tx = solanaService.findTransactionByReference(item.key.reference)
                if (tx != null && item.key.status == PaymentStatus.PENDING) {
                    item.value.callback(item.value.session)
                    sessionAndCallbacks.remove(item.key)
                    completePaymentSession(item.key)
                    log.trace("completed tx: {}", tx)
                }
            }
        }
    }

    private fun completePaymentSession(paymentSession: PaymentSession) {
        paymentSession.status = PaymentStatus.CONFIRMED
        repository.updatePaymentSessionStatus(paymentSession.reference, PaymentStatus.CONFIRMED)
    }
}

data class MonitorCallback(
    val session: WebSocketSession,
    val callback: suspend (WebSocketSession) -> Unit
)
