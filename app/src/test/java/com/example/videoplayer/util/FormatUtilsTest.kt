package com.example.videoplayer.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [FormatUtils].
 *
 * Expected values follow the implementation in
 * `app/src/main/java/com/example/videoplayer/util/FormatUtils.kt`:
 * - formatDuration: non-positive input is "00:00"; under one hour it is
 *   zero-padded "mm:ss", otherwise "h:mm:ss" (hours not padded).
 * - formatSize: non-positive input is "0 B"; otherwise one decimal place
 *   with binary (1024-based) units, capped at GB.
 * - formatResolution: "width×height", or "未知分辨率" when either side
 *   is not positive.
 */
class FormatUtilsTest {

    // ---- formatDuration ----

    @Test
    fun formatDuration_nonPositive_returnsZero() {
        assertEquals("00:00", FormatUtils.formatDuration(0L))
        assertEquals("00:00", FormatUtils.formatDuration(-1L))
        assertEquals("00:00", FormatUtils.formatDuration(-60_000L))
    }

    @Test
    fun formatDuration_underOneMinute() {
        assertEquals("00:00", FormatUtils.formatDuration(999L)) // sub-second truncated
        assertEquals("00:01", FormatUtils.formatDuration(1_000L))
        assertEquals("00:59", FormatUtils.formatDuration(59_000L))
    }

    @Test
    fun formatDuration_minutesAndSeconds() {
        assertEquals("01:00", FormatUtils.formatDuration(60_000L))
        assertEquals("01:01", FormatUtils.formatDuration(61_000L))
        assertEquals("59:59", FormatUtils.formatDuration(3_599_000L))
    }

    @Test
    fun formatDuration_oneHourOrMore() {
        assertEquals("1:00:00", FormatUtils.formatDuration(3_600_000L))
        assertEquals("1:01:01", FormatUtils.formatDuration(3_661_000L))
        assertEquals("10:00:00", FormatUtils.formatDuration(36_000_000L))
    }

    // ---- formatSize ----

    @Test
    fun formatSize_nonPositive_returnsZeroBytes() {
        assertEquals("0 B", FormatUtils.formatSize(0L))
        assertEquals("0 B", FormatUtils.formatSize(-1L))
    }

    @Test
    fun formatSize_bytes() {
        // Positive sizes always render with one decimal place.
        assertEquals("1.0 B", FormatUtils.formatSize(1L))
        assertEquals("512.0 B", FormatUtils.formatSize(512L))
        assertEquals("1023.0 B", FormatUtils.formatSize(1_023L))
    }

    @Test
    fun formatSize_kilobytesAndMegabytes() {
        assertEquals("1.0 KB", FormatUtils.formatSize(1_024L))
        assertEquals("1.5 KB", FormatUtils.formatSize(1_536L))
        assertEquals("1.0 MB", FormatUtils.formatSize(1_048_576L))
        assertEquals("2.5 MB", FormatUtils.formatSize(2_621_440L))
    }

    @Test
    fun formatSize_gigabytesAndCap() {
        assertEquals("1.0 GB", FormatUtils.formatSize(1_073_741_824L))
        // Units stop at GB, so 1 TB renders as 1024.0 GB.
        assertEquals("1024.0 GB", FormatUtils.formatSize(1_099_511_627_776L))
    }

    // ---- formatResolution ----

    @Test
    fun formatResolution_validDimensions() {
        assertEquals("1920×1080", FormatUtils.formatResolution(1920, 1080))
        assertEquals("1280×720", FormatUtils.formatResolution(1280, 720))
        assertEquals("1×1", FormatUtils.formatResolution(1, 1))
    }

    @Test
    fun formatResolution_unknownDimensions() {
        assertEquals("未知分辨率", FormatUtils.formatResolution(0, 1080))
        assertEquals("未知分辨率", FormatUtils.formatResolution(1920, 0))
        assertEquals("未知分辨率", FormatUtils.formatResolution(0, 0))
        assertEquals("未知分辨率", FormatUtils.formatResolution(-1920, -1080))
    }
}
