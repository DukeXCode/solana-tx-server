package ch.dukex.solana_tx_server.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class CustomWSMessage {
    @Serializable
    @SerialName("PaymentRequest")
    data class PaymentRequest(
        val amount: Double,
        val merchantId: String
    ) : CustomWSMessage()

    @Serializable
    @SerialName("PaymentUrlGenerated")
    data class PaymentUrlGenerated(
        val paymentUrl: String
    ): CustomWSMessage()

    @Serializable
    @SerialName("PaymentCompleted")
    data class PaymentCompleted(
        val reference: String,
        val merchantId: String
    ): CustomWSMessage()
}
