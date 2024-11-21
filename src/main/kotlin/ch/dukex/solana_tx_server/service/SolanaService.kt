package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment
import java.util.UUID

private const val LAMPORTS_PER_SOL = 1000000000

class SolanaService {
    fun createPaymentUrl(amountInSol: Double): String {
        val lamports = amountInSol * LAMPORTS_PER_SOL
        val reference = UUID.randomUUID().toString()
        return "solana:${Environment.publicKey}?amount=$lamports&reference=$reference"
    }
}
