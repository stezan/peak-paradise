package domain

import platform.todayYmd

/** A calendar date with no time zone, enough for arrival and departure days. */
data class Day(val year: Int, val month: Int, val day: Int) : Comparable<Day> {

    val epochDays: Long get() = daysFromCivil(year, month, day)

    /** 0 = Monday … 6 = Sunday. */
    val dayOfWeek: Int get() = (((epochDays + 3) % 7 + 7) % 7).toInt()

    fun plusDays(days: Int): Day = fromEpochDays(epochDays + days)

    fun nightsUntil(other: Day): Int = (other.epochDays - epochDays).toInt()

    override fun compareTo(other: Day): Int = epochDays.compareTo(other.epochDays)

    companion object {
        fun today(): Day = todayYmd().let { Day(it[0], it[1], it[2]) }

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

        // Howard Hinnant's civil-date algorithms.
        private fun daysFromCivil(y0: Int, m: Int, d: Int): Long {
            val y = (if (m <= 2) y0 - 1 else y0).toLong()
            val era = (if (y >= 0) y else y - 399) / 400
            val yoe = y - era * 400
            val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
            val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
            return era * 146097 + doe - 719468
        }

        fun fromEpochDays(z0: Long): Day {
            val z = z0 + 719468
            val era = (if (z >= 0) z else z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
            val m = (if (mp < 10) mp + 3 else mp - 9).toInt()
            val y = (yoe + era * 400).toInt() + if (m <= 2) 1 else 0
            return Day(y, m, d)
        }
    }
}
