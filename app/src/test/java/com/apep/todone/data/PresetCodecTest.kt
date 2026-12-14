package com.apep.todone.data

import com.apep.todone.data.preferences.PresetCodec
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetCodecTest {
    @Test
    fun `timers round trip as focus presets`() {
        val timers = listOf(Timer(Time(0, 45, 0)), Timer(Time(1, 55, 29)))
        val decoded = PresetCodec.decodeTimers(PresetCodec.encodeTimers(timers))
        assertEquals(timers.map { it.time }, decoded.map { it.time })
        assertTrue(decoded.all { it.isPreset && it.isFocusPreset })
    }

    @Test
    fun `empty and malformed timer text decodes to nothing`() {
        assertTrue(PresetCodec.decodeTimers("").isEmpty())
        assertTrue(PresetCodec.decodeTimers("abc,0,-5").isEmpty())
    }

    @Test
    fun `one bad timer entry does not drop the others`() {
        assertEquals(listOf(60, 120), PresetCodec.decodeTimers("60,x,120").map { it.time!!.totalSeconds })
    }

    @Test
    fun `pomodoros round trip`() {
        val pomodoros = listOf(
            Pomodoro.Classic,
            Pomodoro(Time.ofMinutes(50), Time.ofMinutes(10), Time.ofMinutes(30), workSessionPerSet = 3, sets = 2, isPreset = true),
        )
        assertEquals(pomodoros, PresetCodec.decodePomodoros(PresetCodec.encodePomodoros(pomodoros)))
    }

    @Test
    fun `invalid pomodoro entries are skipped`() {
        val text = "1500/300/900/4/1,0/300/900/4/1,1500/300/900/0/1,1500/300,x/y/z/1/1"
        assertEquals(1, PresetCodec.decodePomodoros(text).size)
    }

    @Test
    fun `empty pomodoro text decodes to nothing`() {
        assertTrue(PresetCodec.decodePomodoros("").isEmpty())
    }
}
