package com.waterspirit.wear.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.wear.presentation.components.DrinkIconCanvas
import com.waterspirit.wear.presentation.components.WaterSpiritCharacterCanvas
import com.waterspirit.wear.presentation.theme.SpiritCardSurface
import com.waterspirit.wear.presentation.theme.SpiritLeafGreen
import com.waterspirit.wear.presentation.theme.SpiritWaterBlue
import com.waterspirit.wear.presentation.theme.WaterSpiritTheme

/**
 * 3페이지 좌우 스와이프(HorizontalPager) 기반 원형 워치 전용 화면.
 * 연속 스크롤 리스트를 제거하여 위·아래 시계나 원형 베젤에 카드가 반쯤 걸쳐 잘리는 현상을 원천 차단합니다.
 * - 1페이지: 물방울 정령 캐릭터 & 달성률
 * - 2페이지: 원형(Circle) 음료 아이콘 + 2글자 약어('물', '아아', '콜라', '단백', '번개') 클러스터
 * - 3페이지: 땀 보너스(+300) / 취소 / 카페인 모드 / 목표 조절
 */
@Composable
fun HydrationHomeScreen(
    summary: DailyHydrationSummary,
    feedbackBanner: String?,
    onDrinkClick: (DrinkPreset) -> Unit,
    onUndoClick: () -> Unit,
    onToggleStrictCaffeine: () -> Unit,
    onAdjustBaseGoal: (Int) -> Unit,
    onSimulateSweatActivity: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    Scaffold(
        timeText = { TimeText() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
        ) {
            // 원형 갤럭시 워치 베젤 프로그레스 링
            CircularProgressIndicator(
                progress = summary.progressRatio.coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp),
                startAngle = 295f,
                endAngle = 245f,
                indicatorColor = if (summary.progressPercent >= 100) SpiritLeafGreen else SpiritWaterBlue,
                trackColor = Color(0xFF1E293B),
                strokeWidth = 5.dp
            )

            // 3페이지 스와이프 뷰 (각 페이지는 원형 안전 영역 안에 100% 완결 배치)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> SpiritHeroPage(
                        summary = summary,
                        feedbackBanner = feedbackBanner
                    )
                    1 -> DrinkCircleClusterPage(
                        summary = summary,
                        feedbackBanner = feedbackBanner,
                        onDrinkClick = onDrinkClick
                    )
                    2 -> QuickSettingsPage(
                        summary = summary,
                        onSimulateSweatActivity = onSimulateSweatActivity,
                        onUndoClick = onUndoClick,
                        onToggleStrictCaffeine = onToggleStrictCaffeine,
                        onAdjustBaseGoal = onAdjustBaseGoal
                    )
                }
            }

            // 하단 3점 페이지 인디케이터 (y = 174dp 부근 안전 영역)
            PagerDotsIndicator(
                currentPage = pagerState.currentPage,
                pageCount = 3,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun SpiritHeroPage(
    summary: DailyHydrationSummary,
    feedbackBanner: String?
) {
    val stage = summary.spiritStage
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp, bottom = 22.dp, start = 20.dp, end = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. 레벨 · 달성률 알약 배지
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SpiritCardSurface)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Lv.${stage.level} ${stage.shortBadgeKo}",
                    color = SpiritWaterBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${summary.progressPercent}%",
                    color = if (summary.progressPercent >= 100) SpiritLeafGreen else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // 2. 중앙 물방울 정령 캐릭터
            WaterSpiritCharacterCanvas(
                stage = stage,
                canvasSize = 76.dp
            )

            // 3. 수분 충전량 (단 한 줄)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${summary.clampedEffectiveIntakeMl}/${summary.totalGoalMl}ml",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                if (summary.activityBonusMl > 0) {
                    Text(
                        text = "+${summary.activityBonusMl}",
                        color = SpiritLeafGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // 4. 초간결 한 줄 상태 메시지
            Text(
                text = feedbackBanner ?: stage.statusMessageKo,
                color = if (feedbackBanner != null) Color(0xFFFACC15) else Color(0xFF94A3B8),
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 2페이지: 원형(Circle) 음료 아이콘 + 2글자 약어('물', '아아', '콜라', '단백', '번개') 클러스터.
 * 상단 2개 + 중앙 3개 허니콤 배열로 원형 워치 테두리와 최소 12dp 이상 여유 공간을 확보합니다.
 */
@Composable
private fun DrinkCircleClusterPage(
    summary: DailyHydrationSummary,
    feedbackBanner: String?,
    onDrinkClick: (DrinkPreset) -> Unit
) {
    val presets = DrinkPreset.KOREAN_DEFAULT_PRESETS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp, bottom = 22.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // 상단 2개 원형 버튼: 물, 아아
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularDrinkButton(
                    preset = presets[0],
                    onClick = { onDrinkClick(presets[0]) }
                )
                CircularDrinkButton(
                    preset = presets[1],
                    onClick = { onDrinkClick(presets[1]) }
                )
            }

            // 중앙 적도 3개 원형 버튼: 콜라, 단백, 번개
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularDrinkButton(
                    preset = presets[2],
                    onClick = { onDrinkClick(presets[2]) }
                )
                CircularDrinkButton(
                    preset = presets[3],
                    onClick = { onDrinkClick(presets[3]) }
                )
                CircularDrinkButton(
                    preset = presets[4],
                    onClick = { onDrinkClick(presets[4]) }
                )
            }

            // 하단 미니 피드백 캡션
            Text(
                text = feedbackBanner ?: "${summary.clampedEffectiveIntakeMl}ml (${summary.progressPercent}%)",
                color = if (feedbackBanner != null) Color(0xFFFACC15) else Color(0xFF94A3B8),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CircularDrinkButton(
    preset: DrinkPreset,
    onClick: () -> Unit
) {
    val accentColor = Color(preset.accentColorHex)

    Column(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(SpiritCardSurface)
            .border(width = 1.dp, color = accentColor.copy(alpha = 0.45f), shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DrinkIconCanvas(
            category = preset.category,
            iconSize = 20.dp
        )
        Text(
            text = preset.shortLabelKo,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * 3페이지: 땀 보너스(+300) · 취소 · 카페인 모드 · 목표량 스테퍼.
 * 원형 안전 영역 안에 알약형 버튼 3줄만 간결하게 배치합니다.
 */
@Composable
private fun QuickSettingsPage(
    summary: DailyHydrationSummary,
    onSimulateSweatActivity: () -> Unit,
    onUndoClick: () -> Unit,
    onToggleStrictCaffeine: () -> Unit,
    onAdjustBaseGoal: (Int) -> Unit
) {
    val sweatActive = summary.activityBonusMl > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 26.dp, bottom = 24.dp, start = 22.dp, end = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // 1열: 땀 보너스 + 취소
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (sweatActive) Color(0xFF065F46) else SpiritCardSurface)
                        .clickable(onClick = onSimulateSweatActivity)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (sweatActive) "🏃 +${summary.activityBonusMl}" else "🏃 땀+300",
                        color = SpiritLeafGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF3F1D28))
                        .clickable(onClick = onUndoClick)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "↩ 취소",
                        color = Color(0xFFFDA4AF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // 2열: 카페인 모드 토글
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (summary.strictCaffeineMode) Color(0xFF7C2D12) else SpiritCardSurface)
                    .clickable(onClick = onToggleStrictCaffeine)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (summary.strictCaffeineMode) "☕ 차감 ON" else "☕ 80% 흡수",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // 3열: 기본 목표량 조절
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SpiritCardSurface)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "−",
                    color = SpiritWaterBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clickable { onAdjustBaseGoal(-200) }
                        .padding(horizontal = 4.dp)
                )
                Text(
                    text = "${summary.baseGoalMl}ml",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "+",
                    color = SpiritWaterBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clickable { onAdjustBaseGoal(+200) }
                        .padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PagerDotsIndicator(
    currentPage: Int,
    pageCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .size(if (selected) 6.dp else 4.dp)
                    .clip(CircleShape)
                    .background(if (selected) SpiritWaterBlue else Color(0xFF475569))
            )
        }
    }
}

@Preview(device = "id:wearos_small_round", showSystemUi = true)
@Composable
private fun HydrationHomeScreenPreview() {
    WaterSpiritTheme {
        HydrationHomeScreen(
            summary = DailyHydrationSummary(
                epochDay = 20758L,
                grossIntakeMl = 1_655,
                effectiveIntakeMl = 1_484,
                baseGoalMl = 2_000,
                activityBonusMl = 300,
                todaySteps = 8_640,
                todayActiveCaloriesKcal = 435,
                strictCaffeineMode = false,
                recentLogs = emptyList()
            ),
            feedbackBanner = null,
            onDrinkClick = {},
            onUndoClick = {},
            onToggleStrictCaffeine = {},
            onAdjustBaseGoal = {},
            onSimulateSweatActivity = {}
        )
    }
}
