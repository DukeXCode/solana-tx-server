package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment
import ch.dukex.solana_tx_server.SolanaRpcClient

class SolanaService(
    private val client: SolanaRpcClient = SolanaRpcClient()
) {
    /**
     * @param amount amount of transaction in SOL
     * @param uuid reference for transaction base58 encoded
     */
    fun createPaymentUrl(amount: Double, uuid: String): String {
        return "solana:${Environment.publicKey}?amount=${amount}&reference=$uuid"
    }

    suspend fun findTransactionByReference(reference: String): SolanaRpcClient.GetTransactionResponse.Result.Transaction? {
        val results = client.getSignaturesForAddress(Environment.publicKey).result

        for (result in results) {
            val tx = client.getTransaction(result.signature).result.transaction
            if (tx.message.accountKeys.contains(reference)) {
                return tx
            }
        }
        return null
    }
}
