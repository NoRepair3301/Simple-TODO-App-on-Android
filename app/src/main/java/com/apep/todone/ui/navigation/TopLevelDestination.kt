package com.apep.todone.ui.navigation

import androidx.annotation.StringRes
import com.apep.todone.R

/**
 * The three top-level screens, in pager order. [title] is shown centred in the header when the
 * screen is active, [shortTitle] when it is the neighbour of the active one.
 */
enum class TopLevelDestination(@param:StringRes val title: Int, @param:StringRes val shortTitle: Int) {
    Tasks(R.string.nav_tasks_title, R.string.nav_tasks_short),
    Clock(R.string.nav_clock_title, R.string.nav_clock_short),
    Focus(R.string.nav_focus_title, R.string.nav_focus_short),
}
