package ch.dukex.solana_tx_server

import ch.dukex.solana_tx_server.api.configureSockets
import ch.dukex.solana_tx_server.db.DatabaseFactory
import ch.dukex.solana_tx_server.db.PaymentSessionRepository
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

val db = run { Environment.validate(); DatabaseFactory.init() }
val paymentSessionMonitor =
    PaymentSessionMonitor(SolanaService(), repository = PaymentSessionRepository(db))

suspend fun main() {
    coroutineScope {
        launch { paymentSessionMonitor.monitor() }

        embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
            .start(wait = true)
    }
}

fun Application.module() {
    configureSerialization()
    configureSockets(db, paymentSessionMonitor)
}
