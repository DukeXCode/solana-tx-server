package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment

class SolanaService {
    /**
     * @param amount amount of transaction in SOL
     * @param uuid reference for transaction
     */
    fun createPaymentUrl(amount: Double, uuid: String): String {
        return "solana:${Environment.publicKey}?amount=${amount}&reference=$uuid"
    }
}
