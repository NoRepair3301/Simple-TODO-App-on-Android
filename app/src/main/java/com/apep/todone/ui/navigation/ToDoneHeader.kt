package com.apep.todone.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors

/**
 * Header with the current destination's title centred and its neighbours muted on each side.
 * Tapping a neighbour navigates to it via [onDestinationSelected].
 */
@Composable
fun ToDoneHeader(
    current: TopLevelDestination,
    onDestinationSelected: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val all = TopLevelDestination.entries
    val previous = all.getOrNull(current.ordinal - 1)
    val next = all.getOrNull(current.ordinal + 1)
    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.ScreenPadding),
        ) {
            previous?.let { NeighbourLabel(it, Alignment.CenterStart, onDestinationSelected) }
            Text(
                text = stringResource(current.title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Center),
            )
            next?.let { NeighbourLabel(it, Alignment.CenterEnd, onDestinationSelected) }
        }
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            thickness = Dimens.Divider,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun BoxScope.NeighbourLabel(
    destination: TopLevelDestination,
    alignment: Alignment,
    onClick: (TopLevelDestination) -> Unit,
) {
    Text(
        text = stringResource(destination.shortTitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.todoneColors.subtleText,
        modifier = Modifier
            .align(alignment)
            .clickable { onClick(destination) },
    )
}

@Preview
@Composable
private fun ToDoneHeaderPreview() {
    ToDoneTheme(darkTheme = true) {
        ToDoneHeader(current = TopLevelDestination.Clock, onDestinationSelected = {})
    }
}
