package ch.dukex.solana_tx_server

object Environment {
    val publicKey = System.getenv("PUBLIC_KEY")
    val dbPort = System.getenv("DB_PORT")
    val dbName = System.getenv("DB_NAME")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")
}
