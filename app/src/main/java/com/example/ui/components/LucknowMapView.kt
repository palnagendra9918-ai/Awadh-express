package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LucknowGeo
import com.example.data.LucknowNode
import com.example.ui.OrderStatus
import com.example.ui.OrderType
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun LucknowMapView(
    modifier: Modifier = Modifier,
    riderX: Float,
    riderY: Float,
    orderStatus: OrderStatus,
    activeOrderType: OrderType,
    pickupNode: LucknowNode?,
    dropNode: LucknowNode?
) {
    // Pan & Zoom gestures state
    var scale by remember { mutableStateOf(1.1f) }
    var offset by remember { mutableStateOf(Offset(-50f, -50f)) }

    // Pulsing animation for markers
    var pulseAnim by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            for (i in 0..100) {
                pulseAnim = sin(i.toFloat() * 0.0628f) * 0.5f + 0.5f
                delay(16)
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    // Colors adjusted for the "High Density" Indigo style
    val mapBackground = if (isDark) Color(0xFF0F172A) else Color(0xFFE5E9F0)
    val gridColor = if (isDark) Color(0x15FFFFFF) else Color(0x1A4F46E5)
    val riverColor = if (isDark) Color(0xFF1E293B) else Color(0xFFBACCE6)
    val riverGlow = if (isDark) Color(0x2038BDF8) else Color(0x254F46E5)
    val roadColor = if (isDark) Color(0xFF334155) else Color(0xFFFFFFFF)
    val roadInnerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val activeRouteColor = Color(0xFF4F46E5) // High Density Indigo route
    val landmarkNodeColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

    val pickupColor = Color(0xFF10B981) // Vibrant emerald green for pickup
    val dropColor = Color(0xFFEF4444)   // Vibrant red for drop
    val riderColor = Color(0xFF4F46E5)  // Beautiful Indigo rider icon

    val labelBgColor = if (isDark) Color(0xE01E293B) else Color(0xE0FFFFFF)
    val labelTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF4B5563)
    val innerNodeColor = if (isDark) Color(0xFF0F172A) else Color(0xFFFFFFFF)

    BoxWithConstraints(
        modifier = modifier
            .background(mapBackground)
    ) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.6f, 3.0f)
                        offset = Offset(
                            x = (offset.x + pan.x).coerceIn(-500f, 500f),
                            y = (offset.y + pan.y).coerceIn(-500f, 500f)
                        )
                    }
                }
                .graphicsLayer()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw within virtual canvas coordinates (1000 x 1000 map coordinates)
                // Center map onto the view size and apply zoom/pan
                val virtualSize = 1000f
                val scaleFactorX = size.width / virtualSize
                val scaleFactorY = size.height / virtualSize
                val defaultScale = scaleFactorX.coerceAtMost(scaleFactorY)

                withTransform({
                    // Translate to screen center, apply zoom & pan, translate back
                    translate(size.width / 2 + offset.x, size.height / 2 + offset.y)
                    scale(scale, scale, Offset(0f, 0f))
                    scale(defaultScale, defaultScale, Offset(0f, 0f))
                    translate(-virtualSize / 2, -virtualSize / 2)
                }) {

                    // 1. Draw Grid Lines
                    val gridSpacing = 100f
                    for (x in 0..10) {
                        drawLine(
                            color = gridColor,
                            start = Offset(x * gridSpacing, 0f),
                            end = Offset(x * gridSpacing, virtualSize),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..10) {
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y * gridSpacing),
                            end = Offset(virtualSize, y * gridSpacing),
                            strokeWidth = 1f
                        )
                    }

                    // 2. Draw Gomti River (Beautifies the Lucknow Map!)
                    val riverPath = Path().apply {
                        moveTo(-50f, 150f)
                        cubicTo(
                            150f, 180f,
                            250f, 350f,
                            450f, 380f
                        )
                        cubicTo(
                            650f, 410f,
                            700f, 580f,
                            850f, 620f
                        )
                        cubicTo(
                            950f, 640f,
                            1000f, 750f,
                            1100f, 800f
                        )
                    }
                    drawPath(
                        path = riverPath,
                        color = riverColor,
                        style = Stroke(width = 32f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = riverPath,
                        color = riverGlow,
                        style = Stroke(width = 40f, cap = StrokeCap.Round)
                    )

                    // 3. Draw Road Networks
                    for (road in LucknowGeo.roads) {
                        val node1 = LucknowGeo.locations.find { it.id == road.first }
                        val node2 = LucknowGeo.locations.find { it.id == road.second }
                        if (node1 != null && node2 != null) {
                            drawLine(
                                color = roadColor,
                                start = Offset(node1.x, node1.y),
                                end = Offset(node2.x, node2.y),
                                strokeWidth = 8f,
                                cap = StrokeCap.Round
                            )
                            // Road inner paint
                            drawLine(
                                color = roadInnerColor,
                                start = Offset(node1.x, node1.y),
                                end = Offset(node2.x, node2.y),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // 4. Draw Active Order Route Path (Dotted Glowing Route Line)
                    if (orderStatus != OrderStatus.IDLE && pickupNode != null && dropNode != null) {
                        // Find active path route
                        val pathNodes = LucknowGeo.findPath(pickupNode.id, dropNode.id)
                        if (pathNodes.isNotEmpty()) {
                            val activePath = Path().apply {
                                moveTo(pathNodes[0].x, pathNodes[0].y)
                                for (i in 1 until pathNodes.size) {
                                    lineTo(pathNodes[i].x, pathNodes[i].y)
                                }
                            }
                            // Glow back path
                            drawPath(
                                path = activePath,
                                color = activeRouteColor.copy(alpha = 0.3f),
                                style = Stroke(width = 10f, cap = StrokeCap.Round)
                            )
                            // Dash pattern path
                            drawPath(
                                path = activePath,
                                color = activeRouteColor,
                                style = Stroke(
                                    width = 4f,
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(
                                        intervals = floatArrayOf(20f, 15f),
                                        phase = pulseAnim * 35f
                                    )
                                )
                            )
                        }
                    }

                     // 5. Draw Landmark Nodes
                    for (loc in LucknowGeo.locations) {
                        // Don't draw regular dots for selected pickup/drop to avoid overlapping graphics
                        val isPickup = loc.id == pickupNode?.id && orderStatus != OrderStatus.IDLE
                        val isDrop = loc.id == dropNode?.id && orderStatus != OrderStatus.IDLE

                        if (!isPickup && !isDrop) {
                            drawCircle(
                                color = landmarkNodeColor.copy(alpha = 0.6f),
                                radius = 6f,
                                center = Offset(loc.x, loc.y)
                            )
                            drawCircle(
                                color = innerNodeColor,
                                radius = 3f,
                                center = Offset(loc.x, loc.y)
                            )

                            // Render text label
                            val labelText = "${loc.nameEn}\n${loc.nameHi}"
                            val textResult = textMeasurer.measure(
                                text = labelText,
                                style = TextStyle(
                                    color = labelTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            // Draw background container for labels to make them readable
                            drawRect(
                                color = labelBgColor,
                                topLeft = Offset(loc.x - textResult.size.width / 2 - 4f, loc.y + 10f),
                                size = Size(textResult.size.width.toFloat() + 8f, textResult.size.height.toFloat() + 4f)
                            )
                            drawText(
                                textMeasurer = textMeasurer,
                                text = labelText,
                                topLeft = Offset(loc.x - textResult.size.width / 2, loc.y + 12f),
                                style = TextStyle(
                                    color = labelTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                size = Size(textResult.size.width.toFloat(), textResult.size.height.toFloat())
                            )
                        }
                    }

                    // 6. Draw Pickup and Drop points (with beautiful pulses)
                    if (orderStatus != OrderStatus.IDLE) {
                        // Pickup
                        pickupNode?.let { node ->
                            val pulseRadius = 14f + (pulseAnim * 16f)
                            drawCircle(
                                color = pickupColor.copy(alpha = 0.3f * (1f - pulseAnim)),
                                radius = pulseRadius,
                                center = Offset(node.x, node.y)
                            )
                            drawCircle(
                                color = pickupColor,
                                radius = 9f,
                                center = Offset(node.x, node.y)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4f,
                                center = Offset(node.x, node.y)
                            )

                            // Label
                            val isFood = activeOrderType == OrderType.FOOD
                            val pickupText = if (isFood) "🍔 ${node.nameEn} (Pickup)" else "📦 ${node.nameEn} (Pickup)"
                            val textResult = textMeasurer.measure(
                                text = pickupText,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawRect(
                                color = pickupColor,
                                topLeft = Offset(node.x - textResult.size.width / 2 - 6f, node.y - 42f),
                                size = Size(textResult.size.width.toFloat() + 12f, textResult.size.height.toFloat() + 4f)
                            )
                            drawText(
                                textMeasurer = textMeasurer,
                                text = pickupText,
                                topLeft = Offset(node.x - textResult.size.width / 2, node.y - 40f),
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Drop
                        dropNode?.let { node ->
                            val pulseRadius = 14f + (pulseAnim * 16f)
                            drawCircle(
                                color = dropColor.copy(alpha = 0.3f * (1f - pulseAnim)),
                                radius = pulseRadius,
                                center = Offset(node.x, node.y)
                            )
                            drawCircle(
                                color = dropColor,
                                radius = 9f,
                                center = Offset(node.x, node.y)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4f,
                                center = Offset(node.x, node.y)
                            )

                            // Label
                            val dropText = "📍 ${node.nameEn} (Drop)"
                            val textResult = textMeasurer.measure(
                                text = dropText,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawRect(
                                color = dropColor,
                                topLeft = Offset(node.x - textResult.size.width / 2 - 6f, node.y - 42f),
                                size = Size(textResult.size.width.toFloat() + 12f, textResult.size.height.toFloat() + 4f)
                            )
                            drawText(
                                textMeasurer = textMeasurer,
                                text = dropText,
                                topLeft = Offset(node.x - textResult.size.width / 2, node.y - 40f),
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    // 7. Draw Rider (Pulsing vehicle on active delivery)
                    if (orderStatus == OrderStatus.PICKUP || orderStatus == OrderStatus.DELIVERING || orderStatus == OrderStatus.ACCEPTED) {
                        val riderOffset = Offset(riderX, riderY)

                        // Outer glowing pulse
                        drawCircle(
                            color = riderColor.copy(alpha = 0.4f * (1f - pulseAnim)),
                            radius = 24f + (pulseAnim * 14f),
                            center = riderOffset
                        )

                        // Inner rider badge
                        drawCircle(
                            color = riderColor,
                            radius = 12f,
                            center = riderOffset
                        )

                        drawCircle(
                            color = Color(0xFF312E81),
                            radius = 7f,
                            center = riderOffset
                        )

                        // Draw small direct arrow or indicator
                        drawCircle(
                            color = Color.White,
                            radius = 3f,
                            center = riderOffset
                        )

                        // Rider tag label
                        val labelText = "⚡ Awadh Rider"
                        val textResult = textMeasurer.measure(
                            text = labelText,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        )
                        drawRect(
                            color = riderColor,
                            topLeft = Offset(riderOffset.x - textResult.size.width / 2 - 4f, riderOffset.y + 18f),
                            size = Size(textResult.size.width.toFloat() + 8f, textResult.size.height.toFloat() + 2f)
                        )
                        drawText(
                            textMeasurer = textMeasurer,
                            text = labelText,
                            topLeft = Offset(riderOffset.x - textResult.size.width / 2, riderOffset.y + 18f),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            ),
                            size = Size(textResult.size.width.toFloat(), textResult.size.height.toFloat())
                        )
                    }
                }
            }
        }
    }
}
