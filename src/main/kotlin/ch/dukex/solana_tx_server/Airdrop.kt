package ch.dukex.solana_tx_server

import org.sol4k.Connection
import org.sol4k.PublicKey
import org.sol4k.RpcUrl

/**
 * Airdrops sol for test dev purposes
 */
fun main() {
    val connection = Connection(RpcUrl.DEVNET)
    val wallet = PublicKey("Bt2nv6GoaPJTUtzrQdY2yWbWFTs2Niv73DtJXhRm5661")
    val signature = connection.requestAirdrop(wallet, 1_000_000)
    println(signature)
}