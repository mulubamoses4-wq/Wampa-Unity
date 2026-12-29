package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SavingsTransactionEntity
import com.example.data.local.TxStatus
import com.example.ui.theme.WampaBrightMint
import com.example.ui.theme.WampaDeepEmerald
import com.example.ui.theme.WampaGold
import com.example.ui.theme.WampaGoldDark
import com.example.ui.theme.WampaGoldSoft
import com.example.ui.theme.WampaInfoBlue
import com.example.ui.theme.WampaMintTint
import com.example.ui.theme.WampaTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class TrendPoint(
    val label: String,
    val fullDate: String,
    val value: Double,
    val delta: Double
)

data class DonutSlice(
    val label: String,
    val value: Double,
    val color: Color,
    val subtitle: String = ""
)

data class ComparisonBar(
    val label: String,
    val primaryValue: Double,
    val secondaryValue: Double,
    val primaryLabel: String,
    val secondaryLabel: String
)

/**
 * Interactive Savings Trend Area/Line Chart with timeframe filters & tap-to-inspect tooltip.
 */
@Composable
fun InteractiveSavingsTrendChart(
    transactions: List<SavingsTransactionEntity>,
    title: String = "Savings Growth Trend",
    modifier: Modifier = Modifier
) {
    val timeframes = listOf("7D", "30D", "ALL")
    var selectedRange by remember { mutableStateOf("ALL") }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var animateTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(selectedRange, transactions.size) {
        animateTrigger = false
        animateTrigger = true
    }

    val chartProgress by animateFloatAsState(
        targetValue = if (animateTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "line_chart_reveal"
    )

    val dayFmt = remember { SimpleDateFormat("MMM d", Locale.US) }
    val fullFmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }

    val points = remember(transactions, selectedRange) {
        val now = System.currentTimeMillis()
        val cutoff = when (selectedRange) {
            "7D" -> now - 7L * 86_400_000L
            "30D" -> now - 30L * 86_400_000L
            else -> 0L
        }
        val approved = transactions
            .filter { it.status == TxStatus.APPROVED }
            .sortedBy { it.createdAt }

        val priorSum = approved.filter { it.createdAt < cutoff }.sumOf { it.amount }
        val inRange = approved.filter { it.createdAt >= cutoff }

        if (inRange.isEmpty()) {
            listOf(
                TrendPoint("Start", "Baseline", priorSum, 0.0),
                TrendPoint("Today", dayFmt.format(Date(now)), priorSum, 0.0)
            )
        } else {
            val grouped = inRange.groupBy { dayFmt.format(Date(it.createdAt)) }
            val result = mutableListOf<TrendPoint>()
            if (priorSum > 0.0) {
                result.add(TrendPoint("Start", "Opening Balance", priorSum, 0.0))
            } else {
                result.add(TrendPoint("Day 1", "Opening", 0.0, 0.0))
            }
            var running = priorSum
            grouped.entries.forEach { (label, dayTxs) ->
                val dayDelta = dayTxs.sumOf { it.amount }
                running += dayDelta
                result.add(
                    TrendPoint(
                        label = label,
                        fullDate = fullFmt.format(Date(dayTxs.last().createdAt)),
                        value = running,
                        delta = dayDelta
                    )
                )
            }
            result
        }
    }

    val safeIndex = if (selectedIndex in points.indices) selectedIndex else points.lastIndex
    val activePoint = points.getOrNull(safeIndex)
    val maxVal = (points.maxOfOrNull { it.value } ?: 100.0).coerceAtLeast(1.0) * 1.15
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val lineColor = WampaTealPrimary
    val dotOutline = MaterialTheme.colorScheme.surface

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Tap any point to inspect balance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    timeframes.forEach { tf ->
                        FilterChip(
                            selected = selectedRange == tf,
                            onClick = {
                                selectedRange = tf
                                selectedIndex = -1
                            },
                            label = { Text(tf, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WampaMintTint,
                                selectedLabelColor = WampaDeepEmerald
                            )
                        )
                    }
                }
            }

            // Live Interactive Readout Pill
            AnimatedVisibility(visible = activePoint != null, enter = fadeIn(), exit = fadeOut()) {
                activePoint?.let { pt ->
                    Surface(
                        color = WampaMintTint.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    pt.fullDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WampaDeepEmerald.copy(alpha = 0.78f)
                                )
                                Text(
                                    formatMoney(pt.value),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WampaDeepEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (pt.delta > 0.0) {
                                Surface(
                                    color = WampaBrightMint.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        "+${formatMoney(pt.delta)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WampaDeepEmerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Line/Area Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val usableW = size.width - 28f
                            val step = if (points.size > 1) usableW / (points.size - 1) else usableW
                            val idx = ((offset.x - 14f) / step).roundToInt().coerceIn(0, points.lastIndex)
                            selectedIndex = idx
                        }
                    }
            ) {
                val padX = 14.dp.toPx()
                val padTop = 14.dp.toPx()
                val padBottom = 18.dp.toPx()
                val chartW = size.width - padX * 2
                val chartH = size.height - padTop - padBottom

                // Dashed horizontal grid lines
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                for (i in 0..3) {
                    val y = padTop + chartH * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (points.isEmpty()) return@Canvas
                val coords = points.mapIndexed { index, pt ->
                    val x = if (points.size == 1) padX + chartW / 2f
                    else padX + chartW * (index.toFloat() / (points.size - 1))
                    val yRatio = (pt.value / maxVal).toFloat().coerceIn(0f, 1f)
                    val y = padTop + chartH * (1f - yRatio * chartProgress)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, padTop + chartH)
                    lineTo(coords.first().x, padTop + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(WampaBrightMint.copy(alpha = 0.34f), Color.Transparent),
                        startY = padTop,
                        endY = padTop + chartH
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Active vertical crosshair
                if (safeIndex in coords.indices) {
                    val activeCoord = coords[safeIndex]
                    drawLine(
                        color = WampaGold.copy(alpha = 0.7f),
                        start = Offset(activeCoord.x, padTop),
                        end = Offset(activeCoord.x, padTop + chartH),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dash
                    )
                }

                // Data nodes
                coords.forEachIndexed { idx, offset ->
                    val isSelected = idx == safeIndex
                    drawCircle(
                        color = if (isSelected) WampaGold else dotOutline,
                        radius = if (isSelected) 7.dp.toPx() else 4.5.dp.toPx(),
                        center = offset
                    )
                    drawCircle(
                        color = if (isSelected) WampaDeepEmerald else lineColor,
                        radius = if (isSelected) 3.8.dp.toPx() else 2.5.dp.toPx(),
                        center = offset
                    )
                }
            }

            // Axis start/mid/end labels
            if (points.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (points.size > 2) {
                        Text(points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Interactive Donut Chart for Union Fund Distribution (Savings vs Birthday Pool vs Marketplace).
 */
@Composable
fun InteractiveFundDistributionDonut(
    slices: List<DonutSlice>,
    title: String = "Union Fund Distribution",
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }.coerceAtLeast(0.0)
    var selectedSliceIdx by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(total) {
        revealed = false
        revealed = true
    }

    val sweepFactor by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )

    val safeIdx = selectedSliceIdx.coerceIn(0, (slices.size - 1).coerceAtLeast(0))
    val activeSlice = slices.getOrNull(safeIdx)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Tap any slice or legend item to inspect allocation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(148.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(slices, total) {
                                detectTapGestures { offset ->
                                    if (total <= 0.0) return@detectTapGestures
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val dist = sqrt(dx * dx + dy * dy)
                                    if (dist < size.width * 0.22f) return@detectTapGestures
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                    if (angle < 0f) angle += 360f
                                    var cursor = 0f
                                    slices.forEachIndexed { idx, s ->
                                        val span = ((s.value / total) * 360f).toFloat()
                                        if (angle in cursor..(cursor + span)) {
                                            selectedSliceIdx = idx
                                        }
                                        cursor += span
                                    }
                                }
                            }
                    ) {
                        val strokeW = 24.dp.toPx()
                        val activeExtra = 6.dp.toPx()
                        val inset = strokeW / 2f + activeExtra
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        val topLeft = Offset(inset, inset)

                        if (total <= 0.0) {
                            drawArc(
                                color = Color(0xFFE0E6E4),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW)
                            )
                            return@Canvas
                        }

                        var startAngle = -90f
                        slices.forEachIndexed { idx, slice ->
                            val rawSweep = ((slice.value / total) * 360f).toFloat()
                            val sweep = (rawSweep - 3f).coerceAtLeast(1f) * sweepFactor
                            val isSelected = idx == safeIdx
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) strokeW + activeExtra else strokeW,
                                    cap = StrokeCap.Butt
                                )
                            )
                            startAngle += rawSweep
                        }
                    }

                    // Center readout
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val pct = if (total > 0 && activeSlice != null) {
                            ((activeSlice.value / total) * 100.0).roundToInt()
                        } else 0
                        Text(
                            "$pct%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = activeSlice?.color ?: WampaDeepEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            activeSlice?.label?.substringBefore(" ") ?: "Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Interactive Legend List
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slices.forEachIndexed { idx, slice ->
                        val isSelected = idx == safeIdx
                        val pct = if (total > 0) ((slice.value / total) * 100.0).roundToInt() else 0
                        Surface(
                            color = if (isSelected) slice.color.copy(alpha = 0.12f) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedSliceIdx = idx }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(slice.color)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        slice.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        "${formatMoney(slice.value)} ($pct%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Grouped Bar Chart comparing Approved Savings vs Pending/Payout activity.
 */
@Composable
fun InteractiveActivityBarChart(
    bars: List<ComparisonBar>,
    title: String = "Fund Flow Comparison",
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember { mutableIntStateOf(bars.lastIndex.coerceAtLeast(0)) }
    val safeIdx = selectedIdx.coerceIn(0, (bars.size - 1).coerceAtLeast(0))
    val maxVal = (bars.maxOfOrNull { maxOf(it.primaryValue, it.secondaryValue) } ?: 100.0).coerceAtLeast(1.0) * 1.15
    var reveal by remember { mutableStateOf(false) }

    LaunchedEffect(bars) {
        reveal = false
        reveal = true
    }

    val barProgress by animateFloatAsState(
        targetValue = if (reveal) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "bar_reveal"
    )

    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val selectedBar = bars.getOrNull(safeIdx)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot("Approved", WampaTealPrimary)
                    LegendDot("Pending", WampaGold)
                }
            }

            selectedBar?.let { bar ->
                Surface(
                    color = WampaGoldSoft.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(bar.label, style = MaterialTheme.typography.labelMedium, color = WampaGoldDark, fontWeight = FontWeight.Bold)
                        Text(
                            "${bar.primaryLabel}: ${formatMoney(bar.primaryValue)}  •  ${bar.secondaryLabel}: ${formatMoney(bar.secondaryValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WampaDeepEmerald
                        )
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .pointerInput(bars) {
                        detectTapGestures { offset ->
                            if (bars.isEmpty()) return@detectTapGestures
                            val slot = size.width.toFloat() / bars.size
                            selectedIdx = (offset.x / slot).toInt().coerceIn(0, bars.lastIndex)
                        }
                    }
            ) {
                val baseY = size.height - 8.dp.toPx()
                val usableH = size.height - 16.dp.toPx()
                drawLine(gridColor, Offset(0f, baseY), Offset(size.width, baseY), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(0f, baseY - usableH / 2f), Offset(size.width, baseY - usableH / 2f), strokeWidth = 1.dp.toPx())

                if (bars.isEmpty()) return@Canvas
                val slotW = size.width / bars.size
                val barW = (slotW * 0.28f).coerceAtMost(28.dp.toPx())
                val gap = 4.dp.toPx()

                bars.forEachIndexed { idx, bar ->
                    val cx = slotW * idx + slotW / 2f
                    val isSelected = idx == safeIdx
                    if (isSelected) {
                        drawRoundRect(
                            color = WampaMintTint.copy(alpha = 0.65f),
                            topLeft = Offset(slotW * idx + 4.dp.toPx(), 4.dp.toPx()),
                            size = Size(slotW - 8.dp.toPx(), usableH + 4.dp.toPx()),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }
                    val h1 = ((bar.primaryValue / maxVal).toFloat().coerceIn(0f, 1f) * usableH * barProgress).coerceAtLeast(if (bar.primaryValue > 0) 6.dp.toPx() else 0f)
                    val h2 = ((bar.secondaryValue / maxVal).toFloat().coerceIn(0f, 1f) * usableH * barProgress).coerceAtLeast(if (bar.secondaryValue > 0) 6.dp.toPx() else 0f)

                    drawRoundRect(
                        color = WampaTealPrimary,
                        topLeft = Offset(cx - barW - gap / 2f, baseY - h1),
                        size = Size(barW, h1),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = WampaGold,
                        topLeft = Offset(cx + gap / 2f, baseY - h2),
                        size = Size(barW, h2),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                bars.forEachIndexed { idx, bar ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedIdx = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            bar.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (idx == safeIdx) FontWeight.Bold else FontWeight.Normal,
                            color = if (idx == safeIdx) WampaDeepEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Helper to derive grouped pot/activity comparison bars from transactions.
 */
fun buildPotFlowBars(transactions: List<SavingsTransactionEntity>): List<ComparisonBar> {
    val pots = listOf("EMERGENCY" to "Emergency", "BUSINESS" to "Business", "PERSONAL" to "Personal")
    return pots.map { (key, label) ->
        val approved = transactions.filter { it.pot == key && it.status == TxStatus.APPROVED }.sumOf { it.amount }
        val pending = transactions.filter { it.pot == key && it.status == TxStatus.PENDING }.sumOf { it.amount }
        ComparisonBar(
            label = label,
            primaryValue = approved,
            secondaryValue = pending,
            primaryLabel = "Approved",
            secondaryLabel = "Pending"
        )
    }
}

fun buildUnionDonutSlices(
    totalSavings: Double,
    totalBirthday: Double,
    totalMarket: Double
): List<DonutSlice> = listOf(
    DonutSlice("Individual Savings", totalSavings, WampaTealPrimary, "Approved pot deposits"),
    DonutSlice("Birthday Pool", totalBirthday, WampaGold, "Rotational contributions"),
    DonutSlice("Market Sales", totalMarket, WampaInfoBlue, "Escrow order volume")
)
