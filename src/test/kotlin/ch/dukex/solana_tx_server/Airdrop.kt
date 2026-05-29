package ch.dukex.solana_tx_server

import org.sol4k.Connection
import org.sol4k.PublicKey
import org.sol4k.RpcUrl

/** Run manually to airdrop SOL to a devnet wallet. */
fun main() {
    val walletAddress = "<YOUR_DEVNET_ADDRESS>"
    val lamports = 1_000_000L

    val connection = Connection(RpcUrl.DEVNET)
    val signature = connection.requestAirdrop(PublicKey(walletAddress), lamports)
    println(signature)
}
