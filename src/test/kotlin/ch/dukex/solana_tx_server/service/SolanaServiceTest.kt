package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment
import ch.dukex.solana_tx_server.SolanaRpcClient
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.runBlocking
import org.sol4k.Keypair
import kotlin.test.Test
import kotlin.test.assertEquals

class SolanaServiceTest {
    @Test
    fun createPaymentUrl() {
        mockkObject(Environment)
        val pubKey = "mvines9iiHiQTysrwkJjGf2gb9Ex9jXJX8ns3qwf2kN"
        every { Environment.publicKey } returns pubKey
        val uuid = Keypair.generate().publicKey.toBase58()

        val actual = SolanaService().createPaymentUrl(1.0, uuid)

        assertEquals(actual = actual, expected = "solana:$pubKey?amount=1.0&reference=$uuid")
    }

    @Test
    fun findTransactionByReference() {
        runBlocking {
            mockkObject(Environment)
            val pubKey = "mvines9iiHiQTysrwkJjGf2gb9Ex9jXJX8ns3qwf2kN"
            every { Environment.publicKey } returns pubKey

            val solanaRpcClient = mockk<SolanaRpcClient>()
            val service = SolanaService(solanaRpcClient)
            val reference = Keypair.generate().publicKey.toBase58()

            val expectedSignature = SolanaRpcClient.GetSignaturesForAddressResponse.GetSignaturesForAddressResult(
                "sig2",
                20,
                "finalized"
            )
            val signaturesResponse = SolanaRpcClient.GetSignaturesForAddressResponse(
                listOf(
                    SolanaRpcClient.GetSignaturesForAddressResponse.GetSignaturesForAddressResult(
                        "sig1",
                        10,
                        "finalized"
                    ),
                    expectedSignature
                )
            )
            coEvery { solanaRpcClient.getSignaturesForAddress(pubKey) } returns signaturesResponse
            val txResponseOne = SolanaRpcClient.GetTransactionResponse(
                SolanaRpcClient.GetTransactionResponse.Result(
                    10,
                    SolanaRpcClient.GetTransactionResponse.Result.Transaction(
                        SolanaRpcClient.GetTransactionResponse.Result.Transaction.Message(
                            listOf("jdfh7u4z8hdsfkjhjaitz8hfdkajfoiujef98")
                        )
                    )
                )
            )
            val expectedTx = SolanaRpcClient.GetTransactionResponse.Result.Transaction(
                SolanaRpcClient.GetTransactionResponse.Result.Transaction.Message(
                    listOf("fiwuir932ie49023igidafhuesafhoidsagkfldh", reference)
                )
            )
            val txResponseTwo = SolanaRpcClient.GetTransactionResponse(
                SolanaRpcClient.GetTransactionResponse.Result(10, expectedTx)
            )
            coEvery { solanaRpcClient.getTransaction("sig1") } returns txResponseOne
            coEvery { solanaRpcClient.getTransaction("sig2") } returns txResponseTwo
            val expected = SolanaService.TransactionWithSignature(expectedSignature, expectedTx)

            val actual = service.findTransactionByReference(reference)

            assertEquals(actual = actual, expected = expected)
        }
    }
}
