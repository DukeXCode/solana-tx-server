package ch.dukex.solana_tx_server

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

const val DEVNET = "https://api.devnet.solana.com"

class SolanaRpcClient {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                encodeDefaults = true
                ignoreUnknownKeys = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
    }

    suspend fun getSignaturesForAddress(address: String): GetSignaturesForAddressResponse {
        val request = RpcRequestBody(
            id = 1,
            method = "getSignaturesForAddress",
            params = listOf(
                JsonPrimitive(address),
                buildJsonObject {
                    put("limit", 1_000)
                }
            )
        )
        return client.post(DEVNET) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    @Serializable
    data class RpcRequestBody(
        val jsonrpc: String = "2.0",
        val id: Int,
        val method: String,
        val params: List<JsonElement>
    )

    @Serializable
    data class GetSignaturesForAddressResponse(
        val result: List<GetSignaturesForAddressResult>
    ) {
        @Serializable
        data class GetSignaturesForAddressResult(
            val signature: String,
            val blockTime: Long,
            val confirmationStatus: String
        )
    }

    suspend fun getTransaction(signature: String): GetTransactionResponse {
        val request = RpcRequestBody(
            id = 1,
            method = "getTransaction",
            params = listOf(
                JsonPrimitive(signature),
                JsonPrimitive("json")
            )
        )
        return client.post(DEVNET) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    @Serializable
    data class GetTransactionResponse(
        val result: Result
    ) {
        @Serializable
        data class Result(
            val blockTime: Long,
            val transaction: Transaction
        ) {
            @Serializable
            data class Transaction(
                val message: Message
            ) {
                @Serializable
                data class Message(
                    val accountKeys: List<String>
                )
            }
        }
    }
}
