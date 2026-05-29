package ch.dukex.solana_tx_server

object Environment {
    val publicKey = System.getenv("PUBLIC_KEY")
    val dbHost = System.getenv("DB_HOST") ?: "localhost"
    val dbPort = System.getenv("DB_PORT")
    val dbName = System.getenv("DB_NAME")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    fun validate() {
        val missing = listOf(
            "PUBLIC_KEY" to publicKey,
            "DB_PORT" to dbPort,
            "DB_NAME" to dbName,
            "DB_USER" to dbUser,
            "DB_PASSWORD" to dbPassword,
        ).filter { (_, value) -> value.isNullOrBlank() }
         .map { (name, _) -> name }

        check(missing.isEmpty()) {
            "Missing required environment variables: ${missing.joinToString(", ")}"
        }
    }
}
