package com.apep.todone.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerTest {
    @Test
    fun `timer without time is not configured`() {
        assertFalse(Timer().isConfigured)
    }

    @Test
    fun `timer with zero time is not configured`() {
        assertFalse(Timer(time = Time.ZERO).isConfigured)
    }

    @Test
    fun `timer with a duration is configured`() {
        assertTrue(Timer(time = Time.ofMinutes(10)).isConfigured)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `focus preset must be a preset`() {
        Timer(time = Time.ofMinutes(1), isPreset = false, isFocusPreset = true)
    }
}
