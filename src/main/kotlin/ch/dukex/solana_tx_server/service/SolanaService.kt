package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment

private const val LAMPORTS_PER_SOL = 1_000_000_000

class SolanaService {
    fun createPaymentUrl(amountInSol: Double, uuid: String): String {
        val lamports = amountInSol * LAMPORTS_PER_SOL
        return "solana:${Environment.publicKey}?amount=${lamports.toBigDecimal().toPlainString()}&reference=$uuid"
    }
}
