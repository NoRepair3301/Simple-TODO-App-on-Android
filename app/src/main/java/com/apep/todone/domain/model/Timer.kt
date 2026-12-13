package com.apep.todone.domain.model

/**
 * A countdown timer.
 *
 * @property time The countdown length, or `null` while the user has not picked one yet.
 * @property isPreset `true` when this timer is a saved preset rather than an ad-hoc one.
 * @property isFocusPreset `true` when the timer is a preset used by the focus screen.
 */
data class Timer(
    val time: Time? = null,
    val isPreset: Boolean = false,
    val isFocusPreset: Boolean = false,
) {
    init {
        require(!isFocusPreset || isPreset) { "A focus preset must also be a preset" }
    }

    /** `true` when a non-zero duration has been chosen. */
    val isConfigured: Boolean get() = time != null && !time.isZero
}
