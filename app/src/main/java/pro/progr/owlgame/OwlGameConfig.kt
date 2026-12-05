package pro.progr.owlgame

/** Runtime API endpoint supplied by the host application's composition root. */
data class OwlGameConfig(val apiBaseUrl: String) {
    init {
        require(apiBaseUrl.endsWith('/')) { "apiBaseUrl must end with '/'" }
        require(apiBaseUrl.startsWith("https://")) { "OwlGame API endpoint must use HTTPS" }
    }
}
