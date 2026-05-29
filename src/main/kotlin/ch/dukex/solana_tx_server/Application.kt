package ch.dukex.solana_tx_server

import ch.dukex.solana_tx_server.api.configureSockets
import ch.dukex.solana_tx_server.db.DatabaseFactory
import ch.dukex.solana_tx_server.db.PaymentSessionRepository
import ch.dukex.solana_tx_server.service.SolanaService
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.launch

val db = run { Environment.validate(); DatabaseFactory.init() }

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val paymentSessionMonitor =
        PaymentSessionMonitor(SolanaService(), repository = PaymentSessionRepository(db))
    launch { paymentSessionMonitor.monitor() }

    configureSerialization()
    configureSockets(db, paymentSessionMonitor)
}
