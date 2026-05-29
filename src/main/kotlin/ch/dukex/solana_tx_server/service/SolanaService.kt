package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment
import ch.dukex.solana_tx_server.SolanaRpcClient
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapNotNull
import org.slf4j.LoggerFactory

class SolanaService(private val client: SolanaRpcClient = SolanaRpcClient()) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * @param amount amount of transaction in SOL
     * @param uuid reference for transaction base58 encoded
     */
    fun createPaymentUrl(amount: Double, uuid: String): String {
        return "solana:${Environment.publicKey}?amount=${amount}&reference=$uuid"
    }

    suspend fun findTransactionByReference(reference: String): TransactionWithSignature? {
        val signatures = try {
            client.getSignaturesForAddress(Environment.publicKey).result
        } catch (e: Exception) {
            log.error("Failed to fetch signatures for address {}", Environment.publicKey, e)
            return null
        }

        return coroutineScope {
            signatures
                .map { result ->
                    async {
                        try {
                            val transaction = client.getTransaction(result.signature).result.transaction
                            TransactionWithSignature(signature = result, transaction = transaction)
                        } catch (e: Exception) {
                            log.warn("Failed to fetch transaction {}", result.signature, e)
                            null
                        }
                    }
                }
                .asFlow()
                .mapNotNull { deferred ->
                    deferred.await()?.takeIf { it.transaction.message.accountKeys.contains(reference) }
                }
                .firstOrNull()
        }
    }

    data class TransactionWithSignature(
        val signature: SolanaRpcClient.GetSignaturesForAddressResponse.GetSignaturesForAddressResult,
        val transaction: SolanaRpcClient.GetTransactionResponse.Result.Transaction
    )
}
