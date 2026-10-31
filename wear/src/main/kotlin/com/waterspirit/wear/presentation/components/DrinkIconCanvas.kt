package com.waterspirit.wear.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waterspirit.core.domain.model.DrinkCategory

/**
 * 각 한국형 음료 카테고리별 직관적인 미니 일러스트 아이콘 Canvas.
 * 텍스트 없이도 음료를 한눈에 구분할 수 있도록 시각적인 컵/캔/쉐이커 아이콘을 그립니다.
 */
@Composable
fun DrinkIconCanvas(
    category: DrinkCategory,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        when (category) {
            DrinkCategory.PURE_WATER -> {
                // 맑은 물방울 + 유리컵
                val drop = Path().apply {
                    moveTo(cx, h * 0.14f)
                    cubicTo(w * 0.16f, h * 0.50f, w * 0.20f, h * 0.86f, cx, h * 0.86f)
                    cubicTo(w * 0.80f, h * 0.86f, w * 0.84f, h * 0.50f, cx, h * 0.14f)
                    close()
                }
                drawPath(drop, color = Color(0xFF38BDF8))
                // 하이라이트 물방울 빛
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f),
                    radius = w * 0.07f,
                    center = Offset(cx - w * 0.10f, h * 0.56f)
                )
            }

            DrinkCategory.COFFEE_CAFFEINE -> {
                // 아이스 아메리카노: 빨대 + 얼음 동동 테이크아웃 컵
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = Offset(cx + w * 0.04f, h * 0.34f),
                    end = Offset(cx + w * 0.20f, h * 0.10f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(w * 0.24f, h * 0.30f),
                    size = Size(w * 0.52f, h * 0.58f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // 컵 뚜껑
                drawRoundRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(w * 0.20f, h * 0.24f),
                    size = Size(w * 0.60f, h * 0.09f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // 얼음 2개
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.31f, h * 0.40f),
                    size = Size(w * 0.15f, h * 0.15f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.52f, h * 0.44f),
                    size = Size(w * 0.15f, h * 0.15f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            DrinkCategory.ZERO_SODA -> {
                // 제로 콜라: 레드 포인트 블랙 캔 + 탄산 기포
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.26f, h * 0.20f),
                    size = Size(w * 0.48f, h * 0.68f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                // 레드 스트라이프 밴드
                drawRect(
                    color = Color(0xFFF43F5E),
                    topLeft = Offset(w * 0.26f, h * 0.42f),
                    size = Size(w * 0.48f, h * 0.22f)
                )
                // 캔 상단 은색 림
                drawRoundRect(
                    color = Color(0xFFCBD5E1),
                    topLeft = Offset(w * 0.28f, h * 0.16f),
                    size = Size(w * 0.44f, h * 0.07f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // 탄산 기포
                drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(cx, h * 0.53f))
            }

            DrinkCategory.PROTEIN_FITNESS -> {
                // 단백질 쉐이커 보틀
                drawRoundRect(
                    color = Color(0xFF10B981),
                    topLeft = Offset(w * 0.25f, h * 0.28f),
                    size = Size(w * 0.50f, h * 0.60f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                // 쉐이커 캡 & 플립 탑
                drawRoundRect(
                    color = Color(0xFF047857),
                    topLeft = Offset(w * 0.22f, h * 0.20f),
                    size = Size(w * 0.56f, h * 0.10f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFF6EE7B7),
                    topLeft = Offset(w * 0.38f, h * 0.12f),
                    size = Size(w * 0.24f, h * 0.09f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // 눈금선
                drawLine(
                    color = Color.White.copy(alpha = 0.8f),
                    start = Offset(w * 0.56f, h * 0.44f),
                    end = Offset(w * 0.68f, h * 0.44f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.8f),
                    start = Offset(w * 0.56f, h * 0.60f),
                    end = Offset(w * 0.68f, h * 0.60f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }

            DrinkCategory.ENERGY_DRINK, DrinkCategory.TEA_BEVERAGE -> {
                // 에너지 드링크 슬림 캔 + 번개 심볼
                drawRoundRect(
                    color = Color(0xFF7E22CE),
                    topLeft = Offset(w * 0.28f, h * 0.18f),
                    size = Size(w * 0.44f, h * 0.70f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                val bolt = Path().apply {
                    moveTo(cx + w * 0.05f, h * 0.30f)
                    lineTo(cx - w * 0.10f, h * 0.54f)
                    lineTo(cx + w * 0.02f, h * 0.54f)
                    lineTo(cx - w * 0.05f, h * 0.76f)
                    lineTo(cx + w * 0.12f, h * 0.50f)
                    lineTo(cx, h * 0.50f)
                    close()
                }
                drawPath(bolt, color = Color(0xFFFACC15))
            }
        }
    }
}

