package localdatetime

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinxdatetimefun.localdatetime.extensions.atEndOfDay
import kotlinxdatetimefun.localdatetime.extensions.atStartOfDay
import kotlinxdatetimefun.localdatetime.extensions.fromUtcToZone
import kotlinxdatetimefun.localdatetime.extensions.fromZoneToUtc
import kotlinxdatetimefun.localdatetime.extensions.fromZoneToZone
import kotlinxdatetimefun.localdatetime.extensions.getLast
import kotlinxdatetimefun.localdatetime.extensions.getNext
import kotlinxdatetimefun.localdatetime.extensions.minusDays
import kotlinxdatetimefun.localdatetime.extensions.minusHours
import kotlinxdatetimefun.localdatetime.extensions.minusMinutes
import kotlinxdatetimefun.localdatetime.extensions.minusSeconds
import kotlinxdatetimefun.localdatetime.extensions.minusWeeks
import kotlinxdatetimefun.localdatetime.extensions.plusDays
import kotlinxdatetimefun.localdatetime.extensions.plusHours
import kotlinxdatetimefun.localdatetime.extensions.plusMinutes
import kotlinxdatetimefun.localdatetime.extensions.plusSeconds
import kotlinxdatetimefun.localdatetime.extensions.plusWeeks
import kotlinxdatetimefun.localdatetime.extensions.toLocalDate
import kotlinxdatetimefun.localdatetime.extensions.toLocalTime
import kotlinxdatetimefun.localdatetime.extensions.withDay
import kotlinxdatetimefun.localdatetime.extensions.withHour
import kotlinxdatetimefun.localdatetime.extensions.withLocalTime
import kotlinxdatetimefun.localdatetime.extensions.withMinute
import kotlinxdatetimefun.localdatetime.extensions.withMonth
import kotlinxdatetimefun.localdatetime.extensions.withNanosecond
import kotlinxdatetimefun.localdatetime.extensions.withSecond
import kotlinxdatetimefun.localdatetime.extensions.withYear
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LocalDateTimeMutatingExtensionsTest {
    // Test data
    private val testDateTime =
        LocalDateTime(
            year = 2023,
            month = 6,
            day = 15,
            hour = 12,
            minute = 30,
            second = 45,
            nanosecond = 123_456_789,
        )
    private val testTime =
        LocalTime(
            hour = 8,
            minute = 15,
            second = 30,
            nanosecond = 500_000_000,
        )
    private val testTimeZone = TimeZone.of("UTC")

    @Test
    fun `toLocalDate should extract correct date components`() {
        val result = testDateTime.toLocalDate()
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(15, result.day)
    }

    @Test
    fun `toLocalTime should extract correct time components`() {
        val result = testDateTime.toLocalTime()
        assertEquals(12, result.hour)
        assertEquals(30, result.minute)
        assertEquals(45, result.second)
        assertEquals(123_456_789, result.nanosecond)
    }

    @Test
    fun `atStartOfDay should set time to midnight`() {
        val result = testDateTime.atStartOfDay()
        assertEquals(0, result.hour)
        assertEquals(0, result.minute)
        assertEquals(0, result.second)
        assertEquals(0, result.nanosecond)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
    }

    @Test
    fun `atEndOfDay should set time to last moment of day`() {
        val result = testDateTime.atEndOfDay()
        assertEquals(23, result.hour)
        assertEquals(59, result.minute)
        assertEquals(59, result.second)
        assertEquals(999_999_999, result.nanosecond)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
    }

    @Test
    fun `withMonth should change month and adjust day accordingly`() {
        val dateTime =
            LocalDateTime(
                year = 2026,
                month = 3,
                day = 31,
                hour = 12,
                minute = 30,
                second = 45,
                nanosecond = 123_456_789,
            )
        val monthOfFebruary = 2
        val daysOfFebruary2026 = 28
        val result = dateTime.withMonth(monthOfFebruary)
        assertEquals(dateTime.year, result.year)
        assertEquals(monthOfFebruary, result.month.number)
        assertEquals(daysOfFebruary2026, result.day)
        assertEquals(dateTime.hour, result.hour)
        assertEquals(dateTime.minute, result.minute)
        assertEquals(dateTime.second, result.second)
        assertEquals(dateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withLocalTime should combine date with new time`() {
        val result = testDateTime.withLocalTime(testTime)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(testTime.hour, result.hour)
        assertEquals(testTime.minute, result.minute)
        assertEquals(testTime.second, result.second)
        assertEquals(testTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `getNext does not skip the Sunday when daylight saving starts`() {
        val zone = TimeZone.of("America/New_York")
        val saturday = LocalDateTime(2024, 3, 9, 23, 30)
        val sunday = LocalDateTime(2024, 3, 10, 23, 30)

        assertEquals(sunday, saturday.getNext(DayOfWeek.SUNDAY, timeZone = zone))
        assertEquals(saturday, sunday.getLast(DayOfWeek.SATURDAY, timeZone = zone))
    }

    @Test
    fun `day and week shifts keep the local time when daylight saving ends`() {
        val zone = TimeZone.of("America/New_York")
        val start = LocalDateTime(2024, 11, 3, 0, 30)
        val nextDay = LocalDateTime(2024, 11, 4, 0, 30)
        val nextWeek = LocalDateTime(2024, 11, 10, 0, 30)

        assertEquals(nextDay, start.plusDays(1, zone))
        assertEquals(start, nextDay.minusDays(1, zone))
        assertEquals(nextWeek, start.plusWeeks(1, zone))
        assertEquals(start, nextWeek.minusWeeks(1, zone))
    }

    @Test
    fun `plusDays should correctly add days`() {
        val result = testDateTime.plusDays(10, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(25, result.day)
    }

    @Test
    fun `minusDays should correctly subtract days`() {
        val result = testDateTime.minusDays(15, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(5, result.month.number)
        assertEquals(31, result.day)
    }

    @Test
    fun `plusHours should correctly add hours`() {
        val result = testDateTime.plusHours(6, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(15, result.day)
        assertEquals(18, result.hour)
    }

    @Test
    fun `minusHours should correctly subtract hours`() {
        val result = testDateTime.minusHours(13, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(14, result.day)
        assertEquals(23, result.hour)
    }

    @Test
    fun `plusMinutes should correctly add minutes`() {
        val result = testDateTime.plusMinutes(45, testTimeZone)
        assertEquals(13, result.hour)
        assertEquals(15, result.minute)
    }

    @Test
    fun `minusMinutes should correctly subtract minutes`() {
        val result = testDateTime.minusMinutes(35, testTimeZone)
        assertEquals(11, result.hour)
        assertEquals(55, result.minute)
    }

    @Test
    fun `plusSeconds should correctly add seconds`() {
        val result = testDateTime.plusSeconds(20, testTimeZone)
        assertEquals(12, result.hour)
        assertEquals(31, result.minute)
        assertEquals(5, result.second)
    }

    @Test
    fun `minusSeconds should correctly subtract seconds`() {
        val result = testDateTime.minusSeconds(50, testTimeZone)
        assertEquals(12, result.hour)
        assertEquals(29, result.minute)
        assertEquals(55, result.second)
    }

    @Test
    fun `getLast should find previous day of week`() {
        // June 15, 2023 is a Thursday
        val previousMonday = testDateTime.getLast(DayOfWeek.MONDAY, false, testTimeZone)
        assertEquals(2023, previousMonday.year)
        assertEquals(6, previousMonday.month.number)
        assertEquals(12, previousMonday.day)
        assertEquals(DayOfWeek.MONDAY, previousMonday.dayOfWeek)
    }

    @Test
    fun `getLast should return same day when countingInThisDay is true`() {
        val sameDay = testDateTime.getLast(DayOfWeek.THURSDAY, true, testTimeZone)
        assertEquals(testDateTime.year, sameDay.year)
        assertEquals(testDateTime.month.number, sameDay.month.number)
        assertEquals(testDateTime.day, sameDay.day)
    }

    @Test
    fun `getNext should find next day of week`() {
        // June 15, 2023 is a Thursday
        val nextFriday = testDateTime.getNext(DayOfWeek.FRIDAY, false, testTimeZone)
        assertEquals(2023, nextFriday.year)
        assertEquals(6, nextFriday.month.number)
        assertEquals(16, nextFriday.day)
        assertEquals(DayOfWeek.FRIDAY, nextFriday.dayOfWeek)
    }

    @Test
    fun `getNext should return same day when countingInThisDay is true`() {
        val sameDay = testDateTime.getNext(DayOfWeek.THURSDAY, true, testTimeZone)
        assertEquals(testDateTime.year, sameDay.year)
        assertEquals(testDateTime.month.number, sameDay.month.number)
        assertEquals(testDateTime.day, sameDay.day)
    }

    @Test
    fun `fromZoneToZone converts time between different zones`() {
        val utcDateTime = LocalDateTime(2023, 6, 15, 12, 0, 0)
        val result = utcDateTime.fromZoneToZone(TimeZone.UTC, TimeZone.of("America/New_York"))
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(15, result.day)
        assertEquals(8, result.hour) // UTC-4 (EDT)
        assertEquals(0, result.minute)
    }

    @Test
    fun `fromZoneToZone returns same instance when zones are equal`() {
        val result = testDateTime.fromZoneToZone(TimeZone.UTC, TimeZone.UTC)
        assertEquals(testDateTime, result)
    }

    @Test
    fun `fromZoneToZone crosses date boundary correctly`() {
        val lateUtc = LocalDateTime(2023, 6, 15, 23, 0, 0)
        val result = lateUtc.fromZoneToZone(TimeZone.UTC, TimeZone.of("Asia/Tokyo")) // UTC+9
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(16, result.day)
        assertEquals(8, result.hour)
    }

    // fromUtcToZone tests

    @Test
    fun `fromUtcToZone converts UTC to target zone`() {
        val utcDateTime = LocalDateTime(2023, 6, 15, 12, 0, 0)
        val result = utcDateTime.fromUtcToZone(TimeZone.of("Europe/London")) // BST = UTC+1
        assertEquals(13, result.hour)
        assertEquals(0, result.minute)
    }

    @Test
    fun `fromUtcToZone returns same instance when toZone is UTC`() {
        val result = testDateTime.fromUtcToZone(TimeZone.UTC)
        assertEquals(testDateTime, result)
    }

    @Test
    fun `fromUtcToZone handles negative offset correctly`() {
        val utcDateTime = LocalDateTime(2023, 6, 15, 2, 0, 0)
        val result = utcDateTime.fromUtcToZone(TimeZone.of("America/Los_Angeles")) // PDT = UTC-7
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(14, result.day)
        assertEquals(19, result.hour)
    }

    // fromZoneToUtc tests

    @Test
    fun `fromZoneToUtc converts local zone to UTC`() {
        val nyDateTime = LocalDateTime(2023, 6, 15, 8, 0, 0)
        val result = nyDateTime.fromZoneToUtc(TimeZone.of("America/New_York")) // EDT = UTC-4
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(15, result.day)
        assertEquals(12, result.hour)
        assertEquals(0, result.minute)
    }

    @Test
    fun `fromZoneToUtc returns same instance when fromZone is UTC`() {
        val result = testDateTime.fromZoneToUtc(TimeZone.UTC)
        assertEquals(testDateTime, result)
    }

    @Test
    fun `fromZoneToUtc handles positive offset crossing date boundary`() {
        val tokyoDateTime = LocalDateTime(2023, 6, 16, 1, 0, 0)
        val result = tokyoDateTime.fromZoneToUtc(TimeZone.of("Asia/Tokyo")) // UTC+9
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(15, result.day)
        assertEquals(16, result.hour)
    }

    // withYear tests

    @Test
    fun `withYear should change year and preserve all other fields`() {
        val result = testDateTime.withYear(2025)
        assertEquals(2025, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(testDateTime.second, result.second)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withYear should handle leap year correctly`() {
        val leapDay = LocalDateTime(2024, 2, 29, 10, 0, 0)
        val result = leapDay.withYear(2020) // 2020 is also a leap year
        assertEquals(2020, result.year)
        assertEquals(2, result.month.number)
        assertEquals(29, result.day)
    }

    // withDay tests

    @Test
    fun `withDay should change day and preserve all other fields`() {
        val result = testDateTime.withDay(1)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(1, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(testDateTime.second, result.second)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withDay should change to last day of month`() {
        val result = testDateTime.withDay(30) // June has 30 days
        assertEquals(30, result.day)
        assertEquals(testDateTime.month.number, result.month.number)
    }

    // withHour tests

    @Test
    fun `withHour should change hour and preserve all other fields`() {
        val result = testDateTime.withHour(8)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(8, result.hour)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(testDateTime.second, result.second)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withHour should handle midnight boundary`() {
        val result = testDateTime.withHour(0)
        assertEquals(0, result.hour)
        assertEquals(testDateTime.minute, result.minute)
    }

    @Test
    fun `withHour should handle end of day boundary`() {
        val result = testDateTime.withHour(23)
        assertEquals(23, result.hour)
        assertEquals(testDateTime.minute, result.minute)
    }

    // withMinute tests

    @Test
    fun `withMinute should change minute and preserve all other fields`() {
        val result = testDateTime.withMinute(0)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(0, result.minute)
        assertEquals(testDateTime.second, result.second)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withMinute should handle end of hour boundary`() {
        val result = testDateTime.withMinute(59)
        assertEquals(59, result.minute)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.second, result.second)
    }

    // withSecond tests

    @Test
    fun `withSecond should change second and preserve all other fields`() {
        val result = testDateTime.withSecond(0)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(0, result.second)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    @Test
    fun `withSecond should handle end of minute boundary`() {
        val result = testDateTime.withSecond(59)
        assertEquals(59, result.second)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(testDateTime.nanosecond, result.nanosecond)
    }

    // withNanosecond tests

    @Test
    fun `withNanosecond should change nanosecond and preserve all other fields`() {
        val result = testDateTime.withNanosecond(0)
        assertEquals(testDateTime.year, result.year)
        assertEquals(testDateTime.month.number, result.month.number)
        assertEquals(testDateTime.day, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
        assertEquals(testDateTime.second, result.second)
        assertEquals(0, result.nanosecond)
    }

    @Test
    fun `withNanosecond should handle max nanosecond value`() {
        val result = testDateTime.withNanosecond(999_999_999)
        assertEquals(999_999_999, result.nanosecond)
        assertEquals(testDateTime.second, result.second)
    }

    // plusWeeks tests

    @Test
    fun `plusWeeks should correctly add weeks`() {
        val result = testDateTime.plusWeeks(2, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(29, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
    }

    @Test
    fun `plusWeeks should cross month boundary correctly`() {
        val result = testDateTime.plusWeeks(3, testTimeZone) // June 15 + 21 days = July 6
        assertEquals(2023, result.year)
        assertEquals(7, result.month.number)
        assertEquals(6, result.day)
    }

    @Test
    fun `plusWeeks with zero should return same datetime`() {
        val result = testDateTime.plusWeeks(0, testTimeZone)
        assertEquals(testDateTime, result)
    }

    // minusWeeks tests

    @Test
    fun `minusWeeks should correctly subtract weeks`() {
        val result = testDateTime.minusWeeks(2, testTimeZone)
        assertEquals(2023, result.year)
        assertEquals(6, result.month.number)
        assertEquals(1, result.day)
        assertEquals(testDateTime.hour, result.hour)
        assertEquals(testDateTime.minute, result.minute)
    }

    @Test
    fun `minusWeeks should cross month boundary correctly`() {
        val result = testDateTime.minusWeeks(3, testTimeZone) // June 15 - 21 days = May 25
        assertEquals(2023, result.year)
        assertEquals(5, result.month.number)
        assertEquals(25, result.day)
    }

    @Test
    fun `minusWeeks with zero should return same datetime`() {
        val result = testDateTime.minusWeeks(0, testTimeZone)
        assertEquals(testDateTime, result)
    }
}
