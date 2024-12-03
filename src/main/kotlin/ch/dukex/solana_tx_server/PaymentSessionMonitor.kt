package ch.dukex.solana_tx_server

import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.websocket.*
import kotlinx.coroutines.delay

class PaymentSessionMonitor(
    private val solanaService: SolanaService,
    private val sessionAndCallbacks: MutableMap<PaymentSession, MonitorCallback> = mutableMapOf()
) {
    fun addSession(paymentSession: PaymentSession, callback: MonitorCallback)  {
        sessionAndCallbacks += paymentSession to callback
    }

    suspend fun monitor() {
        while (true) {
            delay(10_000)
            for (item in sessionAndCallbacks) {
                if (solanaService.findTransactionByReference(item.key.reference) != null) {
                    item.value.callback(item.value.session)
                    sessionAndCallbacks.remove(item.key)
                }
            }
        }
    }
}

data class MonitorCallback(
    val session: WebSocketSession,
    val callback: suspend (WebSocketSession) -> Unit
)
