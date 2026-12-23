package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.db.AnnotationCodec
import com.example.data.db.AnnotationTool
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.NormalizedPoint
import com.example.data.db.PhotoAnnotation
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OptimalEmerald
import com.example.ui.theme.PrecisionAmber
import com.example.ui.theme.RestrictedCoral
import com.example.ui.theme.SteelDeck
import java.io.File
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val AnnotationColors = listOf(
    0xFFF5A623L, // Amber
    0xFF22D3EEL, // Cyan
    0xFFF87171L, // Coral
    0xFF34D399L, // Emerald
    0xFFFFFFFFL  // White
)

private val QuickPinLabels = listOf(
    "Corrosion",
    "Torn Pad",
    "Bridge",
    "Missing IC",
    "Short"
)

@Composable
fun AnnotationStudioScreen(
    photo: InspectionPhotoEntity?,
    onBack: () -> Unit,
    onSave: (List<PhotoAnnotation>, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTool by remember { mutableStateOf(AnnotationTool.PIN) }
    var selectedColorHex by remember { mutableStateOf(AnnotationColors.first()) }
    var caption by remember(photo?.id) { mutableStateOf(photo?.caption.orEmpty()) }
    var pendingPinPoint by remember { mutableStateOf<NormalizedPoint?>(null) }
    var pinLabelInput by remember { mutableStateOf("Torn Pad") }

    val textMeasurer = rememberTextMeasurer()
    val annotations = remember { mutableStateListOf<PhotoAnnotation>() }
    val activeDragPoints = remember { mutableStateListOf<NormalizedPoint>() }

    LaunchedEffect(photo?.id) {
        annotations.clear()
        photo?.let {
            annotations.addAll(AnnotationCodec.decode(it.annotationsJson))
        }
    }

    if (photo == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BenchObsidian),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Photo not found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BenchObsidian)
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CarbonSlate)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Annotate Board",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (annotations.isNotEmpty()) annotations.removeAt(annotations.lastIndex) },
                    enabled = annotations.isNotEmpty(),
                    modifier = Modifier.testTag("annotator_undo_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo last mark",
                        tint = if (annotations.isNotEmpty()) DiagnosticCyan else MaterialTheme.colorScheme.outline
                    )
                }
                IconButton(
                    onClick = { annotations.clear() },
                    enabled = annotations.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = "Clear all marks",
                        tint = if (annotations.isNotEmpty()) RestrictedCoral else MaterialTheme.colorScheme.outline
                    )
                }
                Button(
                    onClick = { onSave(annotations.toList(), caption) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("annotator_save_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrecisionAmber,
                        contentColor = BenchObsidian
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }

        // Interactive Canvas Workspace
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = File(photo.originalPath),
                contentDescription = "Original inspection image for annotation",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedTool, selectedColorHex) {
                        detectTapGestures { offset ->
                            if (selectedTool == AnnotationTool.PIN) {
                                val nx = (offset.x / size.width).coerceIn(0.03f, 0.97f)
                                val ny = (offset.y / size.height).coerceIn(0.03f, 0.97f)
                                pendingPinPoint = NormalizedPoint(nx, ny)
                            }
                        }
                    }
                    .pointerInput(selectedTool, selectedColorHex) {
                        detectDragGestures(
                            onDragStart = { start ->
                                if (selectedTool != AnnotationTool.PIN) {
                                    activeDragPoints.clear()
                                    activeDragPoints.add(
                                        NormalizedPoint(
                                            (start.x / size.width).coerceIn(0f, 1f),
                                            (start.y / size.height).coerceIn(0f, 1f)
                                        )
                                    )
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                if (selectedTool != AnnotationTool.PIN) {
                                    val pt = NormalizedPoint(
                                        (change.position.x / size.width).coerceIn(0f, 1f),
                                        (change.position.y / size.height).coerceIn(0f, 1f)
                                    )
                                    if (selectedTool == AnnotationTool.STROKE) {
                                        activeDragPoints.add(pt)
                                    } else {
                                        if (activeDragPoints.size > 1) {
                                            activeDragPoints[activeDragPoints.lastIndex] = pt
                                        } else {
                                            activeDragPoints.add(pt)
                                        }
                                    }
                                }
                            },
                            onDragEnd = {
                                if (selectedTool != AnnotationTool.PIN && activeDragPoints.size >= 2) {
                                    annotations.add(
                                        PhotoAnnotation(
                                            id = UUID.randomUUID().toString(),
                                            tool = selectedTool,
                                            colorHex = selectedColorHex,
                                            points = activeDragPoints.toList()
                                        )
                                    )
                                }
                                activeDragPoints.clear()
                            },
                            onDragCancel = {
                                activeDragPoints.clear()
                            }
                        )
                    }
            ) {
                val allToDraw = if (activeDragPoints.size >= 2) {
                    annotations + PhotoAnnotation(
                        id = "preview",
                        tool = selectedTool,
                        colorHex = selectedColorHex,
                        points = activeDragPoints.toList()
                    )
                } else {
                    annotations
                }

                allToDraw.forEach { item ->
                    val color = Color(item.colorHex)
                    when (item.tool) {
                        AnnotationTool.PIN -> {
                            val pt = item.points.firstOrNull() ?: return@forEach
                            val center = Offset(pt.x * size.width, pt.y * size.height)
                            val radius = 14.dp.toPx()
                            drawCircle(color = color, radius = radius, center = center)
                            drawCircle(
                                color = BenchObsidian,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            val numStr = if (item.pinNumber > 0) item.pinNumber.toString() else "!"
                            val numLayout = textMeasurer.measure(
                                text = numStr,
                                style = TextStyle(
                                    color = BenchObsidian,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawText(
                                textLayoutResult = numLayout,
                                topLeft = Offset(
                                    center.x - numLayout.size.width / 2f,
                                    center.y - numLayout.size.height / 2f
                                )
                            )
                            if (item.label.isNotBlank()) {
                                val lblLayout = textMeasurer.measure(
                                    text = item.label,
                                    style = TextStyle(
                                        color = color,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                val padX = 6.dp.toPx()
                                val padY = 3.dp.toPx()
                                val pillW = lblLayout.size.width + padX * 2f
                                val pillH = lblLayout.size.height + padY * 2f
                                val left = (center.x - pillW / 2f).coerceIn(4f, (size.width - pillW - 4f).coerceAtLeast(4f))
                                val top = (center.y + radius + 4.dp.toPx()).coerceAtMost((size.height - pillH - 4f).coerceAtLeast(4f))
                                drawRoundRect(
                                    color = BenchObsidian.copy(alpha = 0.85f),
                                    topLeft = Offset(left, top),
                                    size = Size(pillW, pillH),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                                drawText(
                                    textLayoutResult = lblLayout,
                                    topLeft = Offset(left + padX, top + padY)
                                )
                            }
                        }

                        AnnotationTool.CIRCLE -> {
                            if (item.points.size < 2) return@forEach
                            val p0 = item.points.first()
                            val p1 = item.points.last()
                            val center = Offset(p0.x * size.width, p0.y * size.height)
                            val radius = hypot(
                                (p1.x - p0.x) * size.width,
                                (p1.y - p0.y) * size.height
                            ).coerceAtLeast(16.dp.toPx())
                            drawCircle(
                                color = color,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }

                        AnnotationTool.ARROW -> {
                            if (item.points.size < 2) return@forEach
                            val p0 = item.points.first()
                            val p1 = item.points.last()
                            val start = Offset(p0.x * size.width, p0.y * size.height)
                            val end = Offset(p1.x * size.width, p1.y * size.height)
                            val strokeW = 3.5.dp.toPx()
                            drawLine(color = color, start = start, end = end, strokeWidth = strokeW, cap = StrokeCap.Round)
                            val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                            val headLen = 16.dp.toPx()
                            val a = Offset(
                                end.x - headLen * cos(angle - Math.PI / 6.0).toFloat(),
                                end.y - headLen * sin(angle - Math.PI / 6.0).toFloat()
                            )
                            val b = Offset(
                                end.x - headLen * cos(angle + Math.PI / 6.0).toFloat(),
                                end.y - headLen * sin(angle + Math.PI / 6.0).toFloat()
                            )
                            drawLine(color = color, start = end, end = a, strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = color, start = end, end = b, strokeWidth = strokeW, cap = StrokeCap.Round)
                        }

                        AnnotationTool.STROKE -> {
                            if (item.points.size < 2) return@forEach
                            val path = Path().apply {
                                moveTo(item.points.first().x * size.width, item.points.first().y * size.height)
                                item.points.drop(1).forEach { p ->
                                    lineTo(p.x * size.width, p.y * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
            }

            // Hint Chip
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp),
                shape = RoundedCornerShape(8.dp),
                color = CarbonSlate.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text(
                    text = if (selectedTool == AnnotationTool.PIN) "Tap board to drop labeled pin" else "Drag on board to draw ${selectedTool.label.lowercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DiagnosticCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Tool Dock + Color Palette + Caption
        Surface(
            color = CarbonSlate,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val toolIcons = mapOf(
                        AnnotationTool.PIN to Icons.Outlined.PushPin,
                        AnnotationTool.CIRCLE to Icons.Outlined.Circle,
                        AnnotationTool.ARROW to Icons.Outlined.NorthEast,
                        AnnotationTool.STROKE to Icons.Outlined.Draw
                    )
                    AnnotationTool.entries.forEach { tool ->
                        val active = selectedTool == tool
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTool = tool }
                                .testTag("annotator_tool_${tool.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CyanContainer else SteelDeck,
                            border = BorderStroke(1.dp, if (active) DiagnosticCyan else HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = toolIcons.getValue(tool),
                                    contentDescription = tool.label,
                                    tint = if (active) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tool.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnnotationColors.forEach { hex ->
                        val color = Color(hex)
                        val selected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.2f))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) color else HairlineBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Photo Caption") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Label Dialog when Dropping a Pin
    pendingPinPoint?.let { pt ->
        AlertDialog(
            onDismissRequest = { pendingPinPoint = null },
            containerColor = CarbonSlate,
            title = { Text("Label Defect Pin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickPinLabels.forEach { quick ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { pinLabelInput = quick },
                                color = if (pinLabelInput == quick) AmberContainer else SteelDeck,
                                border = BorderStroke(1.dp, if (pinLabelInput == quick) PrecisionAmber else HairlineBorder)
                            ) {
                                Text(
                                    text = quick,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pinLabelInput == quick) PrecisionAmber else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = pinLabelInput,
                        onValueChange = { pinLabelInput = it },
                        label = { Text("Pin Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextNum = annotations.count { it.tool == AnnotationTool.PIN } + 1
                        annotations.add(
                            PhotoAnnotation(
                                id = UUID.randomUUID().toString(),
                                tool = AnnotationTool.PIN,
                                colorHex = selectedColorHex,
                                points = listOf(pt),
                                label = pinLabelInput.trim(),
                                pinNumber = nextNum
                            )
                        )
                        pendingPinPoint = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrecisionAmber,
                        contentColor = BenchObsidian
                    )
                ) {
                    Text("Add Pin")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPinPoint = null }) { Text("Cancel") }
            }
        )
    }
}
