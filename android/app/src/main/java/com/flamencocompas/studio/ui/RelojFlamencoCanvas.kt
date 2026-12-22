package com.flamencocompas.studio.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.flamencocompas.studio.model.BeatStep
import com.flamencocompas.studio.ui.theme.LocalFlamencoPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun RelojFlamencoCanvas(
    steps: List<BeatStep>,
    isPlaying: Boolean,
    currentStepIdx: Int,
    stepProgress: Float,
    isBlindMutedCycle: Boolean,
    allMuted: Boolean,
    onStepTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFlamencoPalette.current
    val haptics = LocalHapticFeedback.current

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val centerNumPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }
    val centerRolePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
    }

    Canvas(
        modifier = modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(steps.size) {
                detectTapGestures { tapOffset ->
                    if (steps.isEmpty()) return@detectTapGestures
                    val n = steps.size
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val scale = minOf(size.width, size.height).toFloat() / 360f
                    val ringRadius = 126f * scale
                    val hitRadius = 28f * scale

                    var bestIdx = -1
                    var bestDist = Float.MAX_VALUE
                    for (idx in steps.indices) {
                        val step = steps[idx]
                        val angleRad = (-90.0 + (360.0 / n) * step.clockSlot) * (PI / 180.0)
                        val nx = cx + (ringRadius * cos(angleRad)).toFloat()
                        val ny = cy + (ringRadius * sin(angleRad)).toFloat()
                        val d = hypot(tapOffset.x - nx, tapOffset.y - ny)
                        if (d <= hitRadius && d < bestDist) {
                            bestDist = d
                            bestIdx = idx
                        }
                    }
                    if (bestIdx >= 0) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStepTap(bestIdx)
                    }
                }
            }
    ) {
        if (steps.isEmpty()) return@Canvas
        val n = steps.size
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = size.minDimension / 360f
        val radius = 126f * scale

        data class NodePos(val idx: Int, val step: BeatStep, val angleRad: Double, val x: Float, val y: Float)

        val coords = steps.mapIndexed { idx, step ->
            val angleRad = (-90.0 + (360.0 / n) * step.clockSlot) * (PI / 180.0)
            NodePos(
                idx = idx,
                step = step,
                angleRad = angleRad,
                x = cx + (radius * cos(angleRad)).toFloat(),
                y = cy + (radius * sin(angleRad)).toFloat()
            )
        }

        // 1. Outer & Inner Guide Rings
        drawCircle(
            color = palette.border,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6f * scale)
        )
        drawCircle(
            color = palette.borderSubtle,
            radius = radius - 38f * scale,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.1f * scale,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f * scale, 4f * scale), 0f)
            )
        )

        // 2. Geometric Accent Polygon connecting accented beats (level >= 2)
        val accented = coords.filter { it.step.level >= 2 }.sortedBy { it.step.clockSlot }
        if (accented.size >= 2) {
            val poly = Path().apply {
                moveTo(accented[0].x, accented[0].y)
                for (i in 1 until accented.size) {
                    lineTo(accented[i].x, accented[i].y)
                }
                close()
            }
            drawPath(
                path = poly,
                color = palette.terracotta.copy(alpha = 0.10f)
            )
            drawPath(
                path = poly,
                color = palette.terracotta.copy(alpha = 0.50f),
                style = Stroke(width = 1.7f * scale, join = StrokeJoin.Round)
            )
        }

        // 3. Start Beat Marker ("起")
        val startNode = coords.first()
        val startMarkerR = radius + 27f * scale
        val startMx = cx + (startMarkerR * cos(startNode.angleRad)).toFloat()
        val startMy = cy + (startMarkerR * sin(startNode.angleRad)).toFloat()
        labelPaint.textSize = 12f * scale
        labelPaint.color = palette.terracotta.toArgb()
        val startTextOffset = (labelPaint.descent() + labelPaint.ascent()) / 2f
        drawContext.canvas.nativeCanvas.drawText("起", startMx, startMy - startTextOffset, labelPaint)

        // 4. Smooth Rotating Sweep Needle
        val activeStep = steps.getOrNull(currentStepIdx)
        val smoothSlot = if (isPlaying && activeStep != null) {
            activeStep.clockSlot + stepProgress
        } else {
            steps.first().clockSlot.toFloat()
        }
        val needleRad = (-90.0 + (360.0 / n) * smoothSlot) * (PI / 180.0)
        val needleLen = radius - 25f * scale
        val tipX = cx + (needleLen * cos(needleRad)).toFloat()
        val tipY = cy + (needleLen * sin(needleRad)).toFloat()
        val needleAlpha = if (isPlaying) 0.90f else 0.32f
        drawLine(
            color = palette.terracotta.copy(alpha = needleAlpha),
            start = Offset(cx, cy),
            end = Offset(tipX, tipY),
            strokeWidth = 2.6f * scale,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = palette.terracotta.copy(alpha = needleAlpha),
            radius = 3.6f * scale,
            center = Offset(tipX, tipY)
        )

        // 5. Center Readout Disc
        val centerR = 54f * scale
        drawCircle(
            color = palette.bgPage,
            radius = centerR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = palette.border,
            radius = centerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f * scale)
        )

        val centerBeatText = activeStep?.label ?: steps.first().label
        val centerRoleText = when {
            allMuted -> "全部拍點已靜音"
            isBlindMutedCycle -> "靜音測驗中"
            activeStep != null -> when {
                activeStep.subLabel.isNotEmpty() -> "第 ${activeStep.subLabel} 主拍"
                activeStep.level >= 2 -> "重音 ACENTO"
                activeStep.level == 1 -> "基本拍 PULSO"
                else -> "留白 SILENCIO"
            }
            else -> "準備起拍"
        }

        val centerNumColor = when {
            activeStep != null && activeStep.level == 3 -> palette.crimson
            activeStep != null && activeStep.level == 2 -> palette.amber
            else -> palette.textPrimary
        }

        centerNumPaint.textSize = 33f * scale
        centerNumPaint.color = centerNumColor.toArgb()
        val numMetricOffset = (centerNumPaint.descent() + centerNumPaint.ascent()) / 2f
        drawContext.canvas.nativeCanvas.drawText(
            centerBeatText,
            cx,
            cy - 7f * scale - numMetricOffset,
            centerNumPaint
        )

        centerRolePaint.textSize = 11.5f * scale
        centerRolePaint.color = palette.textSecondary.toArgb()
        val roleMetricOffset = (centerRolePaint.descent() + centerRolePaint.ascent()) / 2f
        drawContext.canvas.nativeCanvas.drawText(
            centerRoleText,
            cx,
            cy + 23f * scale - roleMetricOffset,
            centerRolePaint
        )

        // 6. Beat Nodes
        val muteDash = PathEffect.dashPathEffect(floatArrayOf(3.5f * scale, 3.5f * scale), 0f)
        for (node in coords) {
            val step = node.step
            val isActive = node.idx == currentStepIdx
            val baseR = (if (step.isSub) 15f else 20f) * scale
            val nodeR = if (isActive) baseR + 4f * scale else baseR

            val fill: Color
            val strokeColor: Color
            val textColor: Color
            var dashed = false

            when (step.level) {
                3 -> {
                    fill = palette.crimson
                    strokeColor = palette.crimson
                    textColor = Color.White
                }
                2 -> {
                    fill = palette.amber
                    strokeColor = palette.amber
                    textColor = palette.amberFg
                }
                1 -> {
                    fill = if (isActive) palette.textPrimary else palette.bgPage
                    strokeColor = palette.textPrimary
                    textColor = if (isActive) palette.bgPage else palette.textPrimary
                }
                else -> {
                    fill = palette.bgPage
                    strokeColor = palette.textMuted
                    textColor = palette.textMuted
                    dashed = true
                }
            }

            if (isActive) {
                val haloColor = if (step.level >= 2) fill else palette.terracotta
                drawCircle(
                    color = haloColor.copy(alpha = 0.52f),
                    radius = nodeR + 5.5f * scale,
                    center = Offset(node.x, node.y),
                    style = Stroke(width = 2.5f * scale)
                )
            }

            drawCircle(
                color = fill,
                radius = nodeR,
                center = Offset(node.x, node.y)
            )
            drawCircle(
                color = strokeColor,
                radius = nodeR,
                center = Offset(node.x, node.y),
                style = Stroke(
                    width = (if (isActive) 2.8f else 1.8f) * scale,
                    pathEffect = if (dashed) muteDash else null
                )
            )

            labelPaint.textSize = (if (step.isSub) 12f else 13f) * scale
            labelPaint.color = textColor.toArgb()
            val lblOffset = (labelPaint.descent() + labelPaint.ascent()) / 2f
            val labelY = if (step.subLabel.isNotEmpty()) node.y - 4.5f * scale else node.y

            drawContext.canvas.nativeCanvas.drawText(
                step.label,
                node.x,
                labelY - lblOffset,
                labelPaint
            )

            if (step.subLabel.isNotEmpty()) {
                subPaint.textSize = 10.5f * scale
                subPaint.color = textColor.copy(alpha = 0.92f).toArgb()
                val subOffset = (subPaint.descent() + subPaint.ascent()) / 2f
                drawContext.canvas.nativeCanvas.drawText(
                    step.subLabel,
                    node.x,
                    node.y + 9.5f * scale - subOffset,
                    subPaint
                )
            }
        }
    }
}
