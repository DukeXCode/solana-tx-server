package ch.dukex.solana_tx_server

import kotlinx.coroutines.runBlocking
import kotlin.test.Test

class SolanaRpcClientTest {
    @Test
    fun getSignaturesForAddress() {
        runBlocking {
            SolanaRpcClient().getSignaturesForAddress("mvines9iiHiQTysrwkJjGf2gb9Ex9jXJX8ns3qwf2kN")
        }
    }

    @Test
    fun getTransaction() {
        runBlocking {
            SolanaRpcClient().getTransaction("VhkJS2DiCqVxyNmu78PKWdiomDKjcWSjYtJcPMKnCs6cVXtCDYiekGP462QMDk2JgDNvpLuvPUrHTsikivt2wn3")
        }
    }
}
