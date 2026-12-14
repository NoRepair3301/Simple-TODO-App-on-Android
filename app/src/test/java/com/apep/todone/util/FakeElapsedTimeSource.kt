package com.apep.todone.util

import com.apep.todone.focus.ElapsedTimeSource

/** An [ElapsedTimeSource] that only moves when a test says so. */
class FakeElapsedTimeSource(var nowMillis: Long = 0) : ElapsedTimeSource {
    override fun elapsedRealtimeMillis(): Long = nowMillis
}
