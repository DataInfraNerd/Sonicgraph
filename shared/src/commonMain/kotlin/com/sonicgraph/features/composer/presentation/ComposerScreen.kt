package com.sonicgraph.features.composer.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Icon
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonicgraph.features.composer.domain.WaveType
import com.sonicgraph.features.composer.presentation.components.WaveformVisualizer
import org.koin.compose.viewmodel.koinViewModel

// --- Constants ---
private object LayoutConstants {
    val ScreenPadding = 24.dp
    val VisualizerHeight = 240.dp
    val VisualizerPadding = 20.dp
    val PlayButtonSize = 72.dp
    val IconSize = 32.dp
    val SpacerSmall = 12.dp
    val SpacerMedium = 20.dp
    val SpacerLarge = 32.dp
    val CornerRadius = 12.dp
    val CardCornerRadius = 24.dp
}

private object AppleColors {
    val Background = Color(0xFFF5F5F7)
    val Surface = Color.White
    val TextPrimary = Color(0xFF1D1D1F)
    val TextSecondary = Color(0xFF86868B)
    val Accent = Color(0xFF0071E3) // Apple Blue
    val Red = Color(0xFFFF3B30)
    val SliderTrackInactive = Color(0xFFE5E5EA)
}

// --- Custom Icon ---
public val Icons.Filled.Stop: ImageVector
    get() {
        if (_stop != null) return _stop!!
        _stop = materialIcon(name = "Filled.Stop") {
            materialPath {
                moveTo(6.0f, 6.0f)
                horizontalLineToRelative(12.0f)
                verticalLineToRelative(12.0f)
                horizontalLineTo(6.0f)
                close()
            }
        }
        return _stop!!
    }
private var _stop: ImageVector? = null

@Composable
fun ComposerScreen() {
    val viewModel = koinViewModel<ComposerViewModel>()
    val state by viewModel.state.collectAsState()

    // Animations
    val playButtonScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppleColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(LayoutConstants.ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(LayoutConstants.SpacerMedium))

            // Minimal Header
            Text(
                text = "SonicGraph",
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppleColors.TextPrimary,
                    letterSpacing = (-0.5).sp
                )
            )
            Text(
                text = "Algorithmic Synthesizer",
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppleColors.TextSecondary
                )
            )

            Spacer(modifier = Modifier.height(LayoutConstants.SpacerLarge))

            // Segmented Control (Mode Switcher)
            SegmentedControl(
                items = listOf("Simple", "Equation"),
                selectedIndex = state.generationMode.ordinal,
                onIndexChanged = { index ->
                    val newMode = GenerationMode.entries[index]
                    viewModel.onEvent(ComposerEvent.OnModeChange(newMode))
                }
            )

            Spacer(modifier = Modifier.height(LayoutConstants.SpacerLarge))

            // Visualizer Card
            AppleCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LayoutConstants.VisualizerHeight)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    WaveformVisualizer(
                        buffer = state.waveform,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(LayoutConstants.VisualizerPadding),
                        brush = Brush.horizontalGradient(
                            colors = listOf(AppleColors.Accent, Color(0xFF5E5CE6))
                        ),
                        strokeWidth = 3f
                    )
                    
                    // Minimal Grid
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = AppleColors.TextSecondary.copy(alpha = 0.1f),
                            start = Offset(0f, size.height / 2),
                            end = Offset(size.width, size.height / 2),
                            strokeWidth = 1f
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(LayoutConstants.SpacerLarge))

            // Content Switching with Animation
            AnimatedVisibility(
                visible = state.generationMode == GenerationMode.SIMPLE,
                enter = fadeIn() + slideInVertically { 20 },
                exit = fadeOut() + slideOutVertically { -20 }
            ) {
                SimpleControls(state, viewModel)
            }

            AnimatedVisibility(
                visible = state.generationMode == GenerationMode.MATH,
                enter = fadeIn() + slideInVertically { 20 },
                exit = fadeOut() + slideOutVertically { -20 }
            ) {
                MathControls(state, viewModel)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Floating Play Button
            Box(
                modifier = Modifier
                    .scale(playButtonScale)
                    .shadow(20.dp, CircleShape, spotColor = if (state.isPlaying) AppleColors.Red.copy(0.4f) else AppleColors.Accent.copy(0.4f))
                    .clip(CircleShape)
                    .clickable { viewModel.onEvent(ComposerEvent.TogglePlay) }
                    .background(if (state.isPlaying) AppleColors.Red else AppleColors.Accent)
                    .size(LayoutConstants.PlayButtonSize),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Filled.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(LayoutConstants.IconSize)
                )
            }
            
            Spacer(modifier = Modifier.height(LayoutConstants.ScreenPadding))
        }
    }
}

@Composable
fun SimpleControls(state: ComposerState, viewModel: ComposerViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Frequency Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Frequency", style = TextStyle(fontWeight = FontWeight.Medium, color = AppleColors.TextPrimary))
            Text(
                "${state.frequency.toInt()} Hz",
                style = TextStyle(fontWeight = FontWeight.Bold, color = AppleColors.Accent)
            )
        }
        Spacer(modifier = Modifier.height(LayoutConstants.SpacerSmall))
        
        AppleSlider(
            value = state.frequency,
            onValueChange = { viewModel.onEvent(ComposerEvent.OnFrequencyChange(it)) },
            valueRange = 20f..2000f
        )

        Spacer(modifier = Modifier.height(LayoutConstants.SpacerLarge))

        // Waveform Selector
        Text("Waveform", style = TextStyle(fontWeight = FontWeight.Medium, color = AppleColors.TextPrimary))
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WaveType.entries.forEach { type ->
                AppleWaveButton(
                    type = type,
                    isSelected = state.waveType == type,
                    onClick = { viewModel.onEvent(ComposerEvent.OnWaveTypeChange(type)) }
                )
            }
        }
    }
}

@Composable
fun MathControls(state: ComposerState, viewModel: ComposerViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Function f(t)", style = TextStyle(fontWeight = FontWeight.Medium, color = AppleColors.TextPrimary))
        Spacer(modifier = Modifier.height(LayoutConstants.SpacerSmall))
        
        BasicTextField(
            value = state.equation,
            onValueChange = { viewModel.onEvent(ComposerEvent.OnEquationChange(it)) },
            textStyle = TextStyle(
                fontSize = 18.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = AppleColors.TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(LayoutConstants.CornerRadius), spotColor = Color.Black.copy(alpha = 0.05f))
                .background(AppleColors.Surface, RoundedCornerShape(LayoutConstants.CornerRadius))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            cursorBrush = SolidColor(AppleColors.Accent)
        )
        
        Spacer(modifier = Modifier.height(LayoutConstants.SpacerSmall))
        Text(
            text = "Try: sin(440*t*PI) * t",
            style = TextStyle(fontSize = 12.sp, color = AppleColors.TextSecondary)
        )
    }
}

@Composable
fun AppleCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.shadow(12.dp, RoundedCornerShape(LayoutConstants.CardCornerRadius), spotColor = Color.Black.copy(alpha = 0.05f)),
        color = AppleColors.Surface,
        shape = RoundedCornerShape(LayoutConstants.CardCornerRadius),
        content = content
    )
}

@Composable
fun AppleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = AppleColors.Surface,
            activeTrackColor = AppleColors.Accent,
            inactiveTrackColor = AppleColors.SliderTrackInactive
        ),
        modifier = Modifier.height(20.dp) // Slightly thicker touch target, visual minimal
    )
}

@Composable
fun AppleWaveButton(
    type: WaveType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val animatedColor by animateColorAsState(if (isSelected) AppleColors.Accent else Color.Transparent)
    val contentColor by animateColorAsState(if (isSelected) Color.White else AppleColors.TextSecondary)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(70.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(animatedColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(vertical = 12.dp)
    ) {
        // Minimal Icon Drawing
        Canvas(modifier = Modifier.size(24.dp)) {
            val path = Path()
            val w = size.width
            val h = size.height
            
            when(type) {
                WaveType.SINE -> {
                    path.moveTo(0f, h/2)
                    path.quadraticBezierTo(w/4, 0f, w/2, h/2)
                    path.quadraticBezierTo(3*w/4, h, w, h/2)
                }
                WaveType.SQUARE -> {
                    path.moveTo(0f, h)
                    path.lineTo(0f, 0f)
                    path.lineTo(w/2, 0f)
                    path.lineTo(w/2, h)
                    path.lineTo(w, h)
                }
                WaveType.SAWTOOTH -> {
                    path.moveTo(0f, h)
                    path.lineTo(w, 0f)
                    path.lineTo(w, h)
                }
                WaveType.TRIANGLE -> {
                    path.moveTo(0f, h)
                    path.lineTo(w/2, 0f)
                    path.lineTo(w, h)
                }
            }
            drawPath(path, contentColor, style = Stroke(width = 2.dp.toPx()))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = type.name.lowercase().replaceFirstChar { it.uppercase() },
            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = contentColor)
        )
    }
}

@Composable
fun SegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onIndexChanged: (Int) -> Unit
) {
    val cornerRadius = 8.dp
    val density = LocalDensity.current
    
    var width by remember { mutableStateOf(0.dp) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(AppleColors.SliderTrackInactive, RoundedCornerShape(cornerRadius))
            .padding(2.dp)
            .onGloballyPositioned { 
                with(density) { width = it.size.width.toDp() }
            }
    ) {
        val tabWidth = (width - 4.dp) / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)
        )

        // Moving Indicator
        Box(
            modifier = Modifier
                .width(tabWidth)
                .fillMaxSize()
                .offset(x = indicatorOffset)
                .shadow(2.dp, RoundedCornerShape(cornerRadius - 2.dp))
                .background(Color.White, RoundedCornerShape(cornerRadius - 2.dp))
        )

        // Text Labels
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, text ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onIndexChanged(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selectedIndex == index) Color.Black else Color.Gray
                        )
                    )
                }
            }
        }
    }
}
