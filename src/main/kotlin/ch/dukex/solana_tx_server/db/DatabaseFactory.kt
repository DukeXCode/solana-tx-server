package ch.dukex.solana_tx_server.db

import ch.dukex.solana_tx_server.Environment
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.ktorm.database.Database

object DatabaseFactory {
    fun init(): Database {
        val config =
            HikariConfig().apply {
                jdbcUrl = "jdbc:postgresql://${Environment.dbHost}:${Environment.dbPort}/${Environment.dbName}"
                driverClassName = "org.postgresql.Driver"
                username = Environment.dbUser
                password = Environment.dbPassword
                maximumPoolSize = 10
            }
        return Database.connect(HikariDataSource(config))
    }
}
