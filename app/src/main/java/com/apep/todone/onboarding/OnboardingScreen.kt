package com.apep.todone.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apep.todone.R
import com.apep.todone.ui.components.CarouselIndicator
import com.apep.todone.ui.components.ToDoneButton
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.theme.DigitalFontFamily
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardingPage(
    @param:StringRes val title: Int,
    @param:StringRes val body: Int,
    val illustration: @Composable () -> Unit,
)

private val pages = listOf(
    OnboardingPage(R.string.onboarding_1_title, R.string.onboarding_1_body) { ChecklistIllustration() },
    OnboardingPage(R.string.onboarding_2_title, R.string.onboarding_2_body) { DigitalClockIllustration() },
    OnboardingPage(R.string.onboarding_3_title, R.string.onboarding_3_body) { PomodoroIllustration() },
)

/** The three-page intro carousel; [onGetStarted] is called by the button on any page. */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            OnboardingPageContent(pages[index])
        }
        ToDoneButton(
            text = stringResource(R.string.onboarding_get_started),
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenPadding * 2),
        )
        CarouselIndicator(
            count = pages.size,
            selectedIndex = pagerState.currentPage,
            modifier = Modifier.padding(vertical = Dimens.SpaceLg),
        )
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) { page.illustration() }
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(page.body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.todoneColors.subtleText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = Dimens.SpaceSm)
                .width(255.dp),
        )
        Box(Modifier.size(Dimens.SpaceXl))
    }
}

@Composable
private fun SampleTask(text: String, done: Boolean, textSize: Int = 22) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ToDoneCheckbox(checked = done, onCheckedChange = null)
        Text(
            text = text,
            fontSize = textSize.sp,
            color = if (done) MaterialTheme.todoneColors.doneText else MaterialTheme.colorScheme.onBackground,
            textDecoration = if (done) TextDecoration.LineThrough else null,
            modifier = Modifier.padding(start = Dimens.SpaceLg),
        )
    }
}

@Composable
private fun ChecklistIllustration() {
    Column(
        modifier = Modifier.padding(horizontal = Dimens.SpaceLg),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.todoneColors.translucentCard, MaterialTheme.shapes.medium)
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToDoneCheckbox(checked = true, onCheckedChange = null, size = 14.dp)
                Text(
                    text = stringResource(R.string.onboarding_reminder_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = Dimens.SpaceSm),
                )
            }
            Text(
                text = stringResource(R.string.onboarding_reminder_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.todoneColors.subtleText,
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
        ) {
            SampleTask(stringResource(R.string.onboarding_task_dog), done = false)
            SampleTask(stringResource(R.string.onboarding_task_laundry), done = false)
            SampleTask(stringResource(R.string.onboarding_task_physics), done = true)
            SampleTask(stringResource(R.string.onboarding_task_plants), done = true)
        }
    }
}

@Composable
private fun DigitalClockIllustration() {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = "00:00",
            fontFamily = DigitalFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Bold,
            fontSize = 88.sp,
            color = MaterialTheme.todoneColors.clockDigits,
        )
        Text(
            text = ".00",
            fontFamily = DigitalFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = MaterialTheme.todoneColors.clockDigits,
            modifier = Modifier.padding(start = Dimens.SpaceXs, bottom = 10.dp),
        )
    }
}

@Composable
private fun PomodoroIllustration() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val tick = MaterialTheme.colorScheme.onBackground
        val wedge = MaterialTheme.colorScheme.primaryContainer
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(276.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f
                // Elapsed-time wedge, from 12 o'clock clockwise.
                drawArc(
                    color = wedge,
                    startAngle = -90f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                )
                // 60 ticks, longer on the quarter marks.
                for (i in 0 until 60) {
                    val angle = Math.toRadians(i * 6.0 - 90.0)
                    val length = if (i % 15 == 0) 14.dp.toPx() else if (i % 5 == 0) 10.dp.toPx() else 6.dp.toPx()
                    val outer = radius + 18.dp.toPx()
                    val start = Offset(
                        center.x + (outer - length).toFloat() * cos(angle).toFloat(),
                        center.y + (outer - length).toFloat() * sin(angle).toFloat(),
                    )
                    val end = Offset(
                        center.x + outer * cos(angle).toFloat(),
                        center.y + outer * sin(angle).toFloat(),
                    )
                    drawLine(tick, start, end, strokeWidth = 1.5.dp.toPx())
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "25",
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = stringResource(R.string.onboarding_min),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Column(
            modifier = Modifier.padding(top = 56.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
        ) {
            SampleTask(stringResource(R.string.onboarding_task_physics), done = false, textSize = 18)
            SampleTask(stringResource(R.string.onboarding_task_chemistry), done = true, textSize = 18)
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun OnboardingScreenPreview() {
    ToDoneTheme(darkTheme = true) { OnboardingScreen(onGetStarted = {}) }
}
