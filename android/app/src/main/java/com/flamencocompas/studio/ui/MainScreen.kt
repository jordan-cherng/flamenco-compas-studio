package com.flamencocompas.studio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flamencocompas.studio.model.BeatStep
import com.flamencocompas.studio.model.Palo
import com.flamencocompas.studio.model.PaloFamily
import com.flamencocompas.studio.model.PaloRepository
import com.flamencocompas.studio.model.SoundKit
import com.flamencocompas.studio.ui.theme.LocalFlamencoPalette
import com.flamencocompas.studio.viewmodel.CompasUiState
import com.flamencocompas.studio.viewmodel.CompasViewModel
import kotlin.math.roundToInt

@Composable
fun MainScreen(
    state: CompasUiState,
    viewModel: CompasViewModel
) {
    val palette = LocalFlamencoPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.bgPage
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isWide = maxWidth >= 820.dp
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeaderSection(
                    state = state,
                    onToggleTheme = { viewModel.toggleTheme(palette.isDark) }
                )

                PaloSelectorSection(
                    state = state,
                    onSelectFamily = viewModel::selectFamily,
                    onSelectPalo = viewModel::selectPalo
                )

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(7f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RelojAndSequencerCard(
                                state = state,
                                onSelectVariation = viewModel::selectVariation,
                                onCycleStep = viewModel::cycleBeatLevel,
                                onResetPattern = viewModel::resetPattern
                            )
                        }
                        Column(
                            modifier = Modifier.weight(5f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TransportTempoCard(state = state, viewModel = viewModel)
                            SoundKitCard(state = state, viewModel = viewModel)
                            PracticeTrainersCard(state = state, viewModel = viewModel)
                        }
                    }
                } else {
                    // Mobile portrait order: Clock & Sequencer -> Immediate Play/BPM -> Sound -> Trainers
                    TransportTempoCard(state = state, viewModel = viewModel)
                    RelojAndSequencerCard(
                        state = state,
                        onSelectVariation = viewModel::selectVariation,
                        onCycleStep = viewModel::cycleBeatLevel,
                        onResetPattern = viewModel::resetPattern
                    )
                    SoundKitCard(state = state, viewModel = viewModel)
                    PracticeTrainersCard(state = state, viewModel = viewModel)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HeaderSection(
    state: CompasUiState,
    onToggleTheme: () -> Unit
) {
    val palette = LocalFlamencoPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Flamenco Compás",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.bgSubtle)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "節奏鐘面",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                }
                Text(
                    text = "選擇曲式（Palo）、點擊拍點切換強弱或留白",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.isBlindMutedCycle) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, palette.amber, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "靜音測驗中",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.amber
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.bgSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("循環", fontSize = 11.sp, color = palette.textSecondary)
                        Text(
                            text = state.cycleCount.toString(),
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.bgSurface)
                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleTheme)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (palette.isDark) "淺色" else "深色",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary
                    )
                }
            }
        }
        HorizontalDivider(color = palette.border)
    }
}

@Composable
private fun PaloSelectorSection(
    state: CompasUiState,
    onSelectFamily: (PaloFamily) -> Unit,
    onSelectPalo: (String) -> Unit
) {
    val palette = LocalFlamencoPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PaloFamily.entries.forEach { family ->
                val active = state.selectedFamily == family
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) palette.terracotta else palette.bgSurface)
                        .border(
                            width = 1.dp,
                            color = if (active) palette.terracotta else palette.border,
                            shape = CircleShape
                        )
                        .clickable { onSelectFamily(family) }
                        .padding(horizontal = 13.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = family.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) palette.terracottaFg else palette.textSecondary
                    )
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(state.filteredPalos, key = { it.id }) { palo ->
                PaloCardItem(
                    palo = palo,
                    isSelected = palo.id == state.currentPalo.id,
                    onClick = { onSelectPalo(palo.id) }
                )
            }
        }
    }
}

@Composable
private fun PaloCardItem(
    palo: Palo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFlamencoPalette.current
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .width(148.dp)
            .clip(shape)
            .background(if (isSelected) palette.bgSubtle else palette.bgSurface)
            .border(
                width = if (isSelected) 1.8.dp else 1.dp,
                color = if (isSelected) palette.terracotta else palette.border,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = palo.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = palo.defaultBpm.toString(),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = palette.textMuted
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = palo.zhName,
                fontSize = 11.sp,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.bgPage)
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = palo.badge,
                    fontSize = 10.sp,
                    color = palette.textMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelojAndSequencerCard(
    state: CompasUiState,
    onSelectVariation: (Int) -> Unit,
    onCycleStep: (Int) -> Unit,
    onResetPattern: () -> Unit
) {
    val palette = LocalFlamencoPalette.current
    val haptics = LocalHapticFeedback.current
    val palo = state.currentPalo

    StudioCard {
        // Palo Header & 1-Tap Variation Pills
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = palo.name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = "${palo.zhName} · ${palo.badge}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
            }
            Text(
                text = palo.desc,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = palette.textSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "節奏型態 (Variación)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMuted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    palo.variations.forEachIndexed { idx, variation ->
                        val active = idx == state.variationIdx
                        val pillShape = RoundedCornerShape(7.dp)
                        Box(
                            modifier = Modifier
                                .clip(pillShape)
                                .background(if (active) palette.bgSubtle else palette.bgPage)
                                .border(
                                    width = if (active) 1.6.dp else 1.dp,
                                    color = if (active) palette.terracotta else palette.border,
                                    shape = pillShape
                                )
                                .clickable { onSelectVariation(idx) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = variation.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) palette.textPrimary else palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.borderSubtle)

        // Reloj Flamenco Clock Canvas
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RelojFlamencoCanvas(
                steps = state.steps,
                isPlaying = state.isPlaying,
                currentStepIdx = state.currentStepIdx,
                stepProgress = state.stepProgress,
                isBlindMutedCycle = state.isBlindMutedCycle,
                allMuted = state.allMuted,
                onStepTap = onCycleStep
            )

            // Legend & Reset Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LegendDot(color = palette.crimson, filled = true, label = "核心強拍")
                    LegendDot(color = palette.amber, filled = true, label = "重音拍")
                    LegendDot(color = palette.textPrimary, filled = false, label = "基本拍")
                    LegendDot(color = palette.textMuted, filled = false, label = "靜音")
                }

                OutlinedButton(
                    onClick = onResetPattern,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(7.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("重置拍點", fontSize = 11.5.sp, color = palette.textPrimary)
                }
            }
        }

        HorizontalDivider(color = palette.borderSubtle)

        // Linear Beat Sequencer Grid (Playback Order)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "線性節拍序列（點擊切換強弱）",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Text(
                    text = palo.startLabel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = palette.textMuted
                )
            }

            val colsPerRow = if (state.steps.size == 12) 6 else state.steps.size.coerceAtLeast(1)
            val rows = state.steps.chunked(colsPerRow)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEachIndexed { rowIdx, rowSteps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowSteps.forEachIndexed { colIdx, step ->
                            val globalIdx = rowIdx * colsPerRow + colIdx
                            val isActive = globalIdx == state.currentStepIdx
                            LinearStepButton(
                                step = step,
                                isActive = isActive,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCycleStep(globalIdx)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, filled: Boolean, label: String) {
    val palette = LocalFlamencoPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .then(
                    if (filled) Modifier.background(color)
                    else Modifier.border(1.4.dp, color, CircleShape)
                )
        )
        Text(label, fontSize = 11.sp, color = palette.textSecondary)
    }
}

@Composable
private fun LinearStepButton(
    step: BeatStep,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFlamencoPalette.current
    val shape = RoundedCornerShape(7.dp)

    val bg = when (step.level) {
        3 -> palette.crimson
        2 -> palette.amber
        1 -> if (isActive) palette.textPrimary else palette.bgPage
        else -> palette.bgPage
    }
    val fg = when (step.level) {
        3 -> Color.White
        2 -> palette.amberFg
        1 -> if (isActive) palette.bgPage else palette.textPrimary
        else -> palette.textMuted
    }
    val borderColor = when {
        isActive -> palette.terracotta
        step.level == 3 -> palette.crimson
        step.level == 2 -> palette.amber
        else -> palette.border
    }

    val symbol = when (step.level) {
        3 -> "●"
        2 -> "▲"
        1 -> "·"
        else -> "×"
    }

    Column(
        modifier = modifier
            .alpha(if (step.level == 0 && !isActive) 0.62f else 1f)
            .clip(shape)
            .background(bg)
            .border(if (isActive) 2.2.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        val textLabel = if (step.subLabel.isNotEmpty()) "${step.label}(${step.subLabel})" else step.label
        Text(
            text = textLabel,
            fontSize = 11.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1
        )
        Text(
            text = symbol,
            fontSize = 10.sp,
            color = fg.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun TransportTempoCard(
    state: CompasUiState,
    viewModel: CompasViewModel
) {
    val palette = LocalFlamencoPalette.current
    val haptics = LocalHapticFeedback.current
    val palo = state.currentPalo

    StudioCard {
        // Play / Stop + Tap Tempo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.togglePlay()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isPlaying) palette.crimson else palette.terracotta,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (state.isPlaying) "■  停止播放" else "▶  開始播放",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.tapTempo()
                },
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp)
            ) {
                Text(
                    text = "點擊測速",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
            }
        }

        // BPM Readout & Recommended Preset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text("速度 (Tempo)", fontSize = 11.sp, color = palette.textMuted)
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.bpm.toString(),
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "BPM",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Box(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(palette.bgSubtle)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = PaloRepository.tempoCharacter(state.bpm),
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("傳統建議範圍", fontSize = 11.sp, color = palette.textMuted)
                Text(
                    text = "${palo.minRecBpm}–${palo.maxRecBpm} (預設 ${palo.defaultBpm})",
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = palette.terracotta,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { viewModel.applyDefaultBpm() }
                        .padding(vertical = 3.dp)
                )
            }
        }

        // BPM Slider
        Slider(
            value = state.bpm.toFloat(),
            onValueChange = { viewModel.setBpm(it.roundToInt()) },
            valueRange = 40f..280f,
            colors = SliderDefaults.colors(
                thumbColor = palette.terracotta,
                activeTrackColor = palette.terracotta,
                inactiveTrackColor = palette.bgSubtle
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Fine BPM Delta Buttons (-10, -5, -1, +1, +5, +10)
        val deltas = listOf(-10, -5, -1, 1, 5, 10)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            deltas.forEach { d ->
                val label = if (d > 0) "+$d" else d.toString()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.bgPage)
                        .border(1.dp, palette.border, RoundedCornerShape(6.dp))
                        .clickable { viewModel.adjustBpm(d) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundKitCard(
    state: CompasUiState,
    viewModel: CompasViewModel
) {
    val palette = LocalFlamencoPalette.current

    StudioCard {
        Text(
            text = "音色與伴奏配置 (Sonido y Palmas)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SoundKit.entries.forEach { kit ->
                val active = state.kit == kit
                val shape = RoundedCornerShape(8.dp)
                Column(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (active) palette.bgSubtle else palette.bgPage)
                        .border(
                            width = if (active) 1.6.dp else 1.dp,
                            color = if (active) palette.terracotta else palette.border,
                            shape = shape
                        )
                        .clickable { viewModel.selectKit(kit) }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = kit.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) palette.textPrimary else palette.textSecondary
                    )
                    Text(
                        text = kit.subtitle,
                        fontSize = 10.5.sp,
                        color = palette.textMuted
                    )
                }
            }
        }

        HorizontalDivider(color = palette.borderSubtle)

        ToggleSettingRow(
            title = "反拍擊掌 (Palmas a Contratiempo)",
            subtitle = "於正拍之間加入佛朗明哥推進反拍",
            checked = state.contratiempo,
            onCheckedChange = viewModel::setContratiempo
        )

        HorizontalDivider(color = palette.borderSubtle)

        ToggleSettingRow(
            title = "核心強拍提示音 (Campana de Cierre)",
            subtitle = "在收尾／起拍強音疊加清脆木鈴提示",
            checked = state.bellCue,
            onCheckedChange = viewModel::setBellCue
        )

        HorizontalDivider(color = palette.borderSubtle)

        // Master Volume + Test Sound
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("總音量", fontSize = 12.sp, color = palette.textSecondary)
            Slider(
                value = state.volume,
                onValueChange = viewModel::setVolume,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.terracotta,
                    activeTrackColor = palette.terracotta,
                    inactiveTrackColor = palette.bgSubtle
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(state.volume * 100).roundToInt()}%",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = palette.textPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(38.dp)
            )
            OutlinedButton(
                onClick = viewModel::testSound,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("測試聲音", fontSize = 11.5.sp, color = palette.textPrimary)
            }
        }
    }
}

@Composable
private fun PracticeTrainersCard(
    state: CompasUiState,
    viewModel: CompasViewModel
) {
    val palette = LocalFlamencoPalette.current

    StudioCard {
        Text(
            text = "進階練習模式 (Entrenador)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )

        ToggleSettingRow(
            title = "漸進加速練習 (Subida Progresiva)",
            subtitle = "自動按循環數逐步提升 BPM",
            checked = state.subidaEnabled,
            onCheckedChange = viewModel::setSubidaEnabled
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (state.subidaEnabled) 1f else 0.45f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cycle interval options: 2 / 4 / 8
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("加速週期", fontSize = 12.sp, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(2, 4, 8).forEach { cyc ->
                        MiniChoiceChip(
                            label = "$cyc 循環",
                            selected = state.subidaEvery == cyc,
                            enabled = state.subidaEnabled,
                            onClick = { viewModel.setSubidaEvery(cyc) }
                        )
                    }
                }
            }

            // Step increment options: +2 / +5 / +10
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("每次加速", fontSize = 12.sp, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(2, 5, 10).forEach { st ->
                        MiniChoiceChip(
                            label = "+$st BPM",
                            selected = state.subidaStep == st,
                            enabled = state.subidaEnabled,
                            onClick = { viewModel.setSubidaStep(st) }
                        )
                    }
                }
            }

            // Target Max BPM Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("目標上限", fontSize = 12.sp, color = palette.textSecondary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniChoiceChip(
                        label = "-10",
                        selected = false,
                        enabled = state.subidaEnabled,
                        onClick = { viewModel.setSubidaMax(state.subidaMax - 10) }
                    )
                    Text(
                        text = "${state.subidaMax} BPM",
                        fontSize = 12.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    MiniChoiceChip(
                        label = "+10",
                        selected = false,
                        enabled = state.subidaEnabled,
                        onClick = { viewModel.setSubidaMax(state.subidaMax + 10) }
                    )
                }
            }
        }

        HorizontalDivider(color = palette.borderSubtle)

        ToggleSettingRow(
            title = "內心節拍測驗 (每 4 循環靜音 1 循環)",
            subtitle = "考驗在無伴奏留白時是否依然穩住 Compás",
            checked = state.blindEnabled,
            onCheckedChange = viewModel::setBlindEnabled
        )
    }
}

@Composable
private fun MiniChoiceChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFlamencoPalette.current
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) palette.terracotta else palette.bgPage)
            .border(1.dp, if (selected) palette.terracotta else palette.border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) palette.terracottaFg else palette.textPrimary
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalFlamencoPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = palette.textMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.terracotta,
                uncheckedThumbColor = palette.textMuted,
                uncheckedTrackColor = palette.bgSubtle
            )
        )
    }
}

@Composable
private fun StudioCard(
    content: @Composable () -> Unit
) {
    val palette = LocalFlamencoPalette.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.bgSurface)
            .border(1.dp, palette.border, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        content()
    }
}
