package com.waterspirit.wear.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waterspirit.core.domain.model.SpiritStage
import kotlin.math.cos
import kotlin.math.sin

/**
 * 갤럭시 워치 메인 화면의 5단계 물방울/식물 정령(다마고치) 실시간 애니메이션 캔버스.
 * 수분 달성 단계(Lv.1 메마름 ~ Lv.5 만개)에 따라 정령의 색상, 잎사귀, 꽃봉오리, 표정이 변화합니다.
 */
@Composable
fun WaterSpiritCharacterCanvas(
    stage: SpiritStage,
    modifier: Modifier = Modifier,
    canvasSize: Dp = 76.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spirit_breathing")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    val leafSway by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    Canvas(modifier = modifier.size(canvasSize)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f + bounceOffset

        // 바닥 그림자
        drawOval(
            color = Color(0x44000000),
            topLeft = Offset(cx - w * 0.24f, h * 0.84f),
            size = Size(w * 0.48f, h * 0.08f)
        )

        when (stage) {
            SpiritStage.WITHERED -> {
                // Lv.1 메마른 씨앗 & 시든 줄기
                drawOval(
                    color = Color(0xFF78716C),
                    topLeft = Offset(cx - w * 0.22f, cy + h * 0.08f),
                    size = Size(w * 0.44f, h * 0.28f)
                )
                val stemPath = Path().apply {
                    moveTo(cx, cy + h * 0.08f)
                    quadraticTo(cx + w * 0.06f, cy - h * 0.16f, cx + w * 0.20f, cy - h * 0.05f)
                }
                drawPath(
                    path = stemPath,
                    color = Color(0xFFA8A29E),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                // 시든 눈 (X자 또는 처진 눈)
                drawLine(
                    color = Color(0xFFE7E5E4),
                    start = Offset(cx - w * 0.10f, cy + h * 0.20f),
                    end = Offset(cx - w * 0.03f, cy + h * 0.23f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFE7E5E4),
                    start = Offset(cx + w * 0.10f, cy + h * 0.20f),
                    end = Offset(cx + w * 0.03f, cy + h * 0.23f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }

            SpiritStage.DROOPY_SPROUT -> {
                // Lv.2 고개 숙인 물방울 새싹
                val bodyPath = createWaterDropPath(cx, cy - h * 0.15f, w * 0.25f, cy + h * 0.18f)
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7DD3FC), Color(0xFF0284C7))
                    )
                )
                // 작은 연두색 새싹 한 장
                val leafPath = Path().apply {
                    moveTo(cx, cy - h * 0.15f)
                    quadraticTo(
                        cx + w * 0.18f + leafSway,
                        cy - h * 0.30f,
                        cx + w * 0.22f + leafSway,
                        cy - h * 0.14f
                    )
                    quadraticTo(cx + w * 0.10f, cy - h * 0.10f, cx, cy - h * 0.15f)
                }
                drawPath(path = leafPath, color = Color(0xFFA3E635))
                drawSpiritEyes(cx, cy + h * 0.16f, w, happy = false)
            }

            SpiritStage.LIVELY_STEM -> {
                // Lv.3 파릇파릇 물방울 잎 정령
                drawSymmetricLeaves(cx, cy - h * 0.18f, w, h, leafSway, Color(0xFF22C55E))
                val bodyPath = createWaterDropPath(cx, cy - h * 0.18f, w * 0.28f, cy + h * 0.18f)
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF0369A1))
                    )
                )
                drawSpiritEyes(cx, cy + h * 0.16f, w, happy = false)
            }

            SpiritStage.DEWY_BUD -> {
                // Lv.4 꽃봉오리가 맺힌 수분 정령
                drawSymmetricLeaves(cx, cy - h * 0.18f, w, h, leafSway, Color(0xFF10B981))
                // 핑크빛 꽃봉오리
                drawCircle(
                    color = Color(0xFFF472B6),
                    radius = w * 0.10f,
                    center = Offset(cx + leafSway * 0.3f, cy - h * 0.27f)
                )
                val bodyPath = createWaterDropPath(cx, cy - h * 0.17f, w * 0.29f, cy + h * 0.18f)
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
                    )
                )
                drawSpiritEyes(cx, cy + h * 0.16f, w, happy = true)
            }

            SpiritStage.FULL_BLOOM -> {
                // Lv.5 만개한 물방울 꽃 정령 + 반짝이는 오라
                drawSymmetricLeaves(cx, cy - h * 0.16f, w, h, leafSway, Color(0xFF10B981))
                // 5장 꽃잎 만개
                val flowerCenter = Offset(cx + leafSway * 0.25f, cy - h * 0.26f)
                val petalRadius = w * 0.085f
                for (i in 0 until 5) {
                    val angleRad = Math.toRadians((i * 72.0) - 90.0)
                    val px = flowerCenter.x + (cos(angleRad) * w * 0.095f).toFloat()
                    val py = flowerCenter.y + (sin(angleRad) * w * 0.095f).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFF43F5E) else Color(0xFFFB7185),
                        radius = petalRadius,
                        center = Offset(px, py)
                    )
                }
                drawCircle(
                    color = Color(0xFFFACC15),
                    radius = w * 0.055f,
                    center = flowerCenter
                )

                val bodyPath = createWaterDropPath(cx, cy - h * 0.15f, w * 0.30f, cy + h * 0.19f)
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7DD3FC), Color(0xFF0284C7))
                    )
                )
                drawSpiritEyes(cx, cy + h * 0.17f, w, happy = true)
            }
        }
    }
}

private fun createWaterDropPath(
    cx: Float,
    topY: Float,
    radius: Float,
    circleCenterY: Float
): Path {
    return Path().apply {
        moveTo(cx, topY)
        cubicTo(
            cx - radius * 1.1f, circleCenterY - radius * 0.3f,
            cx - radius * 1.1f, circleCenterY + radius,
            cx, circleCenterY + radius
        )
        cubicTo(
            cx + radius * 1.1f, circleCenterY + radius,
            cx + radius * 1.1f, circleCenterY - radius * 0.3f,
            cx, topY
        )
        close()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSymmetricLeaves(
    cx: Float,
    topY: Float,
    w: Float,
    h: Float,
    sway: Float,
    leafColor: Color
) {
    val leftLeaf = Path().apply {
        moveTo(cx, topY)
        quadraticTo(cx - w * 0.24f + sway, topY - h * 0.16f, cx - w * 0.28f + sway, topY + h * 0.02f)
        quadraticTo(cx - w * 0.12f, topY + h * 0.08f, cx, topY)
    }
    val rightLeaf = Path().apply {
        moveTo(cx, topY)
        quadraticTo(cx + w * 0.24f + sway, topY - h * 0.16f, cx + w * 0.28f + sway, topY + h * 0.02f)
        quadraticTo(cx + w * 0.12f, topY + h * 0.08f, cx, topY)
    }
    drawPath(leftLeaf, color = leafColor)
    drawPath(rightLeaf, color = leafColor)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpiritEyes(
    cx: Float,
    eyeY: Float,
    w: Float,
    happy: Boolean
) {
    val eyeOffset = w * 0.09f
    if (happy) {
        // 웃는 눈매 + 발그레한 볼터치
        drawCircle(
            color = Color(0x88FB7185),
            radius = w * 0.04f,
            center = Offset(cx - eyeOffset * 1.4f, eyeY + w * 0.05f)
        )
        drawCircle(
            color = Color(0x88FB7185),
            radius = w * 0.04f,
            center = Offset(cx + eyeOffset * 1.4f, eyeY + w * 0.05f)
        )
    }
    drawCircle(
        color = Color.White,
        radius = w * 0.032f,
        center = Offset(cx - eyeOffset, eyeY)
    )
    drawCircle(
        color = Color.White,
        radius = w * 0.032f,
        center = Offset(cx + eyeOffset, eyeY)
    )
}

