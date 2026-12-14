package com.apep.todone.ui.components

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors
import kotlin.math.abs

/**
 * Vertical scroll wheel for picking a whole number, like the pickers in the design: the centred
 * value is big and bright, its neighbours fade away. Flinging snaps to a value.
 *
 * @param value The selected number; changing it from outside scrolls the wheel there.
 * @param range The numbers on the wheel.
 * @param onValueChange Called with the centred number once the wheel settles on it.
 * @param description Spoken label, e.g. "Minutes".
 */
@Composable
fun NumberWheel(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    description: String = "",
    itemHeight: Dp = 40.dp,
) {
    val numbers = remember(range) { range.toList() }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (value - range.first).coerceIn(numbers.indices))
    val centeredIndex by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - viewportCenter) }?.index ?: 0
        }
    }

    LaunchedEffect(value) {
        val target = (value - range.first).coerceIn(numbers.indices)
        if (!listState.isScrollInProgress && target != centeredIndex) listState.scrollToItem(target)
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress to centeredIndex }
            .collect { (scrolling, index) -> if (!scrolling) onValueChange(numbers[index.coerceIn(numbers.indices)]) }
    }

    Box(
        modifier = modifier
            .height(itemHeight * VISIBLE_ITEMS)
            .semantics { contentDescription = "$description ${numbers[centeredIndex.coerceIn(numbers.indices)]}" },
        contentAlignment = Alignment.Center,
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center),
            contentPadding = PaddingValues(vertical = itemHeight * (VISIBLE_ITEMS / 2)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(numbers) { index, number ->
                val distance = abs(index - centeredIndex)
                Box(Modifier.height(itemHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "%02d".format(number),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (distance == 0) 30.sp else 20.sp,
                        ),
                        color = if (distance == 0) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.todoneColors.subtleText.copy(alpha = if (distance == 1) 0.9f else 0.5f)
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private const val VISIBLE_ITEMS = 3

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun NumberWheelPreview() {
    ToDoneTheme(darkTheme = true) { NumberWheel(value = 5, range = 0..59, onValueChange = {}, description = "Minutes") }
}
