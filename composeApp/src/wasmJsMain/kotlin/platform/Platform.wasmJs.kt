package platform

private fun jsLanguage(): String =
    js("(navigator.languages && navigator.languages.length ? navigator.languages[0] : navigator.language) || 'en'")

private fun jsYear(): Int = js("new Date().getFullYear()")
private fun jsMonth(): Int = js("new Date().getMonth() + 1")
private fun jsDay(): Int = js("new Date().getDate()")
private fun jsOpen(url: String, target: String): Unit = js("void window.open(url, target)")
private fun jsCopy(text: String): Unit = js("void (navigator.clipboard ? navigator.clipboard.writeText(text) : null)")
private fun jsEncode(text: String): String = js("encodeURIComponent(text)")
private fun jsReducedMotion(): Boolean =
    js("!!(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches)")

actual fun browserLanguageTag(): String = jsLanguage()

actual fun todayYmd(): IntArray = intArrayOf(jsYear(), jsMonth(), jsDay())

actual fun openUrl(url: String, newTab: Boolean) = jsOpen(url, if (newTab) "_blank" else "_self")

actual fun copyToClipboard(text: String) = jsCopy(text)

actual fun encodeUriComponent(text: String): String = jsEncode(text)

actual fun prefersReducedMotion(): Boolean = jsReducedMotion()

private fun jsFrameHeight(): Int = js("parseInt(new URLSearchParams(window.location.search).get('vh') || '0', 10) || 0")

actual fun frameHeightOverride(): Int? = jsFrameHeight().takeIf { it in 300..3000 }
