package com.example.videoplayer.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [PlayerConstants], matching the values declared in
 * `app/src/main/java/com/example/videoplayer/util/PlayerConstants.kt`
 * and the options documented in the README (speeds 0.5–2, seek 5s / 10s).
 */
class PlayerConstantsTest {

    @Test
    fun speeds_matchDocumentedOptions() {
        assertEquals(
            listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f),
            PlayerConstants.SPEEDS
        )
    }

    @Test
    fun speeds_areStrictlyIncreasing() {
        val speeds = PlayerConstants.SPEEDS
        for (i in 1 until speeds.size) {
            assertTrue(
                "SPEEDS[$i]=${speeds[i]} should exceed SPEEDS[${i - 1}]=${speeds[i - 1]}",
                speeds[i] > speeds[i - 1]
            )
        }
    }

    @Test
    fun defaultSpeed_isNormalSpeedAndSelectable() {
        assertEquals(1f, PlayerConstants.DEFAULT_SPEED, 0f)
        assertTrue(PlayerConstants.DEFAULT_SPEED in PlayerConstants.SPEEDS)
    }

    @Test
    fun seekSecondsOptions_areFiveAndTen() {
        assertEquals(listOf(5, 10), PlayerConstants.SEEK_SECONDS_OPTIONS)
    }

    @Test
    fun defaultSeekSeconds_isFiveAndSelectable() {
        assertEquals(5, PlayerConstants.DEFAULT_SEEK_SECONDS)
        assertTrue(PlayerConstants.DEFAULT_SEEK_SECONDS in PlayerConstants.SEEK_SECONDS_OPTIONS)
    }
}
