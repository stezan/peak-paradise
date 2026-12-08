package platform

/** The visitor's preferred browser language tag, such as "it-IT" or "en-GB". */
expect fun browserLanguageTag(): String

/** Today's date in the visitor's time zone as [year, month (1-12), day]. */
expect fun todayYmd(): IntArray

expect fun openUrl(url: String, newTab: Boolean)

expect fun copyToClipboard(text: String)

expect fun encodeUriComponent(text: String): String

expect fun prefersReducedMotion(): Boolean

/** A fixed frame height from a `?vh=` query parameter, used only for full-page captures. */
expect fun frameHeightOverride(): Int?
