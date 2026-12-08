package domain

/** The poster is reissued twice a year: winter from November to April, summer from May to October. */
enum class Edition {
    WINTER,
    SUMMER;

    val other: Edition get() = if (this == WINTER) SUMMER else WINTER

    companion object {
        fun forDay(day: Day): Edition = if (day.month in 5..10) SUMMER else WINTER
    }
}

/** The season label printed on the edition, e.g. "2026/27" or "2027", for the next or current run of that edition. */
fun Edition.yearLabel(today: Day): String = when (this) {
    Edition.WINTER -> {
        val start = when {
            today.month >= 11 -> today.year
            today.month <= 4 -> today.year - 1
            else -> today.year // reprinted in summer: the coming winter
        }
        "$start/${((start + 1) % 100).toString().padStart(2, '0')}"
    }
    Edition.SUMMER -> (if (today.month >= 11) today.year + 1 else today.year).toString()
}
