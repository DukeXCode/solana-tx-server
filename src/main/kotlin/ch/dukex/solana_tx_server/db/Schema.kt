package ch.dukex.solana_tx_server.db

import ch.dukex.solana_tx_server.PaymentSession
import ch.dukex.solana_tx_server.PaymentStatus
import org.ktorm.database.Database
import org.ktorm.dsl.*
import org.ktorm.schema.Table
import org.ktorm.schema.datetime
import org.ktorm.schema.decimal
import org.ktorm.schema.varchar
import java.time.LocalDateTime
import java.time.ZoneOffset

object PaymentSessionEntity : Table<Nothing>("payment_session") {
    val reference = varchar("reference").primaryKey()
    val amount = decimal("amount")
    val merchantId = varchar("merchant_id")
    val status = varchar("status")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

class PaymentSessionRepository(private val database: Database) {
    fun createPaymentSession(paymentSession: PaymentSession): PaymentSession {
        database.insert(PaymentSessionEntity) {
            set(it.reference, paymentSession.reference)
            set(it.amount, paymentSession.amount.toBigDecimal())
            set(it.merchantId, paymentSession.merchantId)
            set(it.status, paymentSession.status.name)
            set(it.createdAt, LocalDateTime.now(ZoneOffset.UTC))
            set(it.updatedAt, LocalDateTime.now(ZoneOffset.UTC))
        }
        return paymentSession
    }

    fun getPaymentSessionByReference(reference: String): PaymentSession? {
        return database
            .from(PaymentSessionEntity)
            .select()
            .where { PaymentSessionEntity.reference eq reference }
            .map { row -> mapRowToPaymentSession(row) }
            .firstOrNull()
    }

    fun updatePaymentSessionStatus(reference: String, status: PaymentStatus): Boolean {
        val updatedRows =
            database.update(PaymentSessionEntity) {
                set(it.status, status.name)
                set(it.updatedAt, LocalDateTime.now(ZoneOffset.UTC))
                where { it.reference eq reference }
            }
        return updatedRows > 0
    }

    private fun mapRowToPaymentSession(row: QueryRowSet): PaymentSession {
        return PaymentSession(
            reference = checkNotNull(row[PaymentSessionEntity.reference]) { "payment_session.reference was null" },
            amount = checkNotNull(row[PaymentSessionEntity.amount]) { "payment_session.amount was null" }.toDouble(),
            merchantId = checkNotNull(row[PaymentSessionEntity.merchantId]) { "payment_session.merchant_id was null" },
            status = PaymentStatus.valueOf(checkNotNull(row[PaymentSessionEntity.status]) { "payment_session.status was null" }),
        )
    }

    fun getAllPendingPaymentSessions(): List<PaymentSession> {
        return database
            .from(PaymentSessionEntity)
            .select()
            .where { PaymentSessionEntity.status eq PaymentStatus.PENDING.name }
            .map { mapRowToPaymentSession(it) }
    }
}
