package ch.dukex.solana_tx_server.service

import ch.dukex.solana_tx_server.Environment
import io.mockk.every
import io.mockk.mockkObject
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals

class SolanaServiceTest {
    @Test
    fun createPaymentUrl() {
        mockkObject(Environment)
        val pubKey = "mvines9iiHiQTysrwkJjGf2gb9Ex9jXJX8ns3qwf2kN"
        every { Environment.publicKey } returns pubKey
        val uuid = UUID.randomUUID().toString()

        val actual = SolanaService().createPaymentUrl(1.0, uuid)

        assertEquals(actual = actual, expected = "solana:$pubKey?amount=1000000000&reference=$uuid")
    }
}
