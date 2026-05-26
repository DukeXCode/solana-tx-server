package ch.dukex.solana_tx_server

import org.sol4k.Connection
import org.sol4k.PublicKey
import org.sol4k.RpcUrl

/** Run manually to airdrop SOL to a devnet wallet. */
fun main() {
    val walletAddress = "Bt2nv6GoaPJTUtzrQdY2yWbWFTs2Niv73DtJXhRm5661"
    val lamports = 1_000_000

    val connection = Connection(RpcUrl.DEVNET)
    val signature = connection.requestAirdrop(PublicKey(walletAddress), lamports)
    println(signature)
}
