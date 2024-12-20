package ch.dukex.solana_tx_server

data class PaymentSession(
    val reference: String,
    val amount: Double,
    val merchantId: String,
    var status: PaymentStatus = PaymentStatus.PENDING,
    val transactionSignature: String? = null
)

enum class PaymentStatus {
    PENDING,
    INITIATED,
    CONFIRMED,
    FAILED
}
