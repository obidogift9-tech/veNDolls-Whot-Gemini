package com.example.ui.screens.ludo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.ClassicLudoRules
import com.example.model.LudoColor
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurpleDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ClassicLudoBoard(
  playerColor: LudoColor,
  computerColor: LudoColor,
  playerTokens: List<Int>,
  computerTokens: List<Int>,
  movableTokenIndices: List<Int>,
  pulsePhase: Float,
  onTokenTapped: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = CardIvory,
    border = BorderStroke(3.dp, NaijaGold),
    shadowElevation = 10.dp,
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(1f)
      .testTag("ludo_board"),
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp)
        .onSizeChanged { canvasPx = it }
        .pointerInput(playerColor, playerTokens.toList(), movableTokenIndices) {
          detectTapGestures { tapOffset ->
            if (movableTokenIndices.isEmpty() || canvasPx.width <= 0) return@detectTapGestures
            val cell = canvasPx.width / 15f
            val best = movableTokenIndices
              .map { idx ->
                val (gx, gy) = ClassicLudoRules.gridPosition(playerTokens[idx], idx, playerColor)
                val cx = gx * cell
                val cy = gy * cell
                idx to hypot(tapOffset.x - cx, tapOffset.y - cy)
              }
              .minByOrNull { it.second }
            if (best != null && best.second <= cell * 1.45f) {
              onTokenTapped(best.first)
            }
          }
        },
    ) {
      val cell = size.width / 15f
      val boardLineColor = Color(0xFF334155).copy(alpha = 0.55f)

      // 1. Clean ivory track background
      drawRect(color = Color(0xFFFAF8F2), size = size)

      // 2. Four full 6x6 Corner Base Yards (Red TL, Green TR, Yellow BR, Blue BL)
      drawHomeYard(0, 0, LudoColor.RED, cell)
      drawHomeYard(9, 0, LudoColor.GREEN, cell)
      drawHomeYard(9, 9, LudoColor.YELLOW, cell)
      drawHomeYard(0, 9, LudoColor.BLUE, cell)

      // 3. Draw 52 outer track squares with safe stars & start colors
      ClassicLudoRules.OUTER_COORDS_52.forEachIndexed { globalIdx, (gx, gy) ->
        val startColor = LudoColor.entries.firstOrNull { it.startGlobalIndex == globalIdx }
        val isSafe = globalIdx in ClassicLudoRules.SAFE_GLOBAL_INDICES
        val bg = when {
          startColor != null -> startColor.primary.copy(alpha = 0.72f)
          isSafe -> Color(0xFFFEF3C7)
          else -> Color.White
        }
        drawRect(bg, Offset(gx * cell, gy * cell), Size(cell, cell))
        drawRect(boardLineColor, Offset(gx * cell, gy * cell), Size(cell, cell), style = Stroke(width = 1.4f))
        if (isSafe) {
          drawStar(
            center = Offset((gx + 0.5f) * cell, (gy + 0.5f) * cell),
            outerR = cell * 0.30f,
            innerR = cell * 0.13f,
            color = if (startColor != null) CrispWhite else NaijaGold,
          )
        }
      }

      // 4. Draw all four 5-square colored Home Columns
      LudoColor.entries.forEach { color ->
        color.homeColumnCoords.forEach { (gx, gy) ->
          drawRect(color.primary.copy(alpha = 0.80f), Offset(gx * cell, gy * cell), Size(cell, cell))
          drawRect(boardLineColor, Offset(gx * cell, gy * cell), Size(cell, cell), style = Stroke(width = 1.4f))
        }
      }

      // 5. Center 3x3 Home Triangles (Left=Red, Top=Green, Right=Yellow, Bottom=Blue)
      val cLeft = 6f * cell
      val cRight = 9f * cell
      val cTop = 6f * cell
      val cBottom = 9f * cell
      val cx = 7.5f * cell
      val cy = 7.5f * cell

      fun drawTri(p1: Offset, p2: Offset, color: Color) {
        val path = Path().apply {
          moveTo(cx, cy)
          lineTo(p1.x, p1.y)
          lineTo(p2.x, p2.y)
          close()
        }
        drawPath(path, color = color)
        drawPath(path, color = CrispWhite, style = Stroke(width = 2f))
      }
      drawTri(Offset(cLeft, cTop), Offset(cLeft, cBottom), LudoColor.RED.primary)
      drawTri(Offset(cLeft, cTop), Offset(cRight, cTop), LudoColor.GREEN.primary)
      drawTri(Offset(cRight, cTop), Offset(cRight, cBottom), LudoColor.YELLOW.primary)
      drawTri(Offset(cLeft, cBottom), Offset(cRight, cBottom), LudoColor.BLUE.primary)
      drawCircle(NaijaGold, cell * 0.24f, Offset(cx, cy))

      // Subtle grouping offsets when multiple tokens share the same cell
      data class DrawnToken(
        val gx: Float,
        val gy: Float,
        val color: LudoColor,
        val number: Int,
        val isPlayer: Boolean,
        val isMovable: Boolean,
      )

      val allTokens = buildList {
        playerTokens.forEachIndexed { idx, prog ->
          val (gx, gy) = ClassicLudoRules.gridPosition(prog, idx, playerColor)
          add(DrawnToken(gx, gy, playerColor, idx + 1, isPlayer = true, isMovable = idx in movableTokenIndices))
        }
        computerTokens.forEachIndexed { idx, prog ->
          val (gx, gy) = ClassicLudoRules.gridPosition(prog, idx, computerColor)
          add(DrawnToken(gx, gy, computerColor, idx + 1, isPlayer = false, isMovable = false))
        }
      }

      val grouped = allTokens.groupBy { "${(it.gx * 10).toInt()}_${(it.gy * 10).toInt()}" }
      grouped.values.forEach { stack ->
        stack.forEachIndexed { stackIdx, token ->
          val spread = if (stack.size > 1) (stackIdx - (stack.size - 1) / 2f) * cell * 0.16f else 0f
          val center = Offset(token.gx * cell + spread, token.gy * cell - spread * 0.4f)
          val radius = if (stack.size > 1) cell * 0.28f else cell * 0.34f

          if (token.isMovable) {
            val glowR = radius + cell * (0.14f + sin(pulsePhase) * 0.06f)
            drawCircle(NaijaGold.copy(alpha = 0.52f), glowR, center)
            drawCircle(NaijaGold, radius + cell * 0.09f, center, style = Stroke(width = 3f))
          }

          // Drop shadow + glossy pin token
          drawCircle(Color.Black.copy(alpha = 0.30f), radius, Offset(center.x + 2f, center.y + 3f))
          drawCircle(token.color.darkBorder, radius, center)
          drawCircle(token.color.primary, radius * 0.86f, Offset(center.x, center.y - 1f))
          drawCircle(CrispWhite, radius, center, style = Stroke(width = 2.2f))
          drawCircle(CrispWhite.copy(alpha = 0.55f), radius * 0.28f, Offset(center.x - radius * 0.24f, center.y - radius * 0.28f))
        }
      }
    }
  }
}

private fun DrawScope.drawHomeYard(
  startCol: Int,
  startRow: Int,
  color: LudoColor,
  cell: Float,
) {
  val left = startCol * cell
  val top = startRow * cell
  val yardSize = 6f * cell
  drawRect(color.primary, Offset(left, top), Size(yardSize, yardSize))
  drawRoundRect(
    color = CrispWhite,
    topLeft = Offset(left + cell * 0.7f, top + cell * 0.7f),
    size = Size(cell * 4.6f, cell * 4.6f),
    cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f),
  )
  // Draw 4 token slots inside yard
  color.homeBaseCoords.forEach { (gx, gy) ->
    val center = Offset((gx + 0.5f) * cell, (gy + 0.5f) * cell)
    drawCircle(color.lightTint, cell * 0.56f, center)
    drawCircle(color.primary.copy(alpha = 0.45f), cell * 0.56f, center, style = Stroke(width = 2.5f))
  }
}

private fun DrawScope.drawStar(
  center: Offset,
  outerR: Float,
  innerR: Float,
  color: Color,
) {
  val path = Path()
  for (i in 0 until 10) {
    val r = if (i % 2 == 0) outerR else innerR
    val angle = -PI / 2.0 + i * PI / 5.0
    val px = center.x + (cos(angle) * r).toFloat()
    val py = center.y + (sin(angle) * r).toFloat()
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
  drawPath(path, color = color)
}

@Composable
fun AnimatedDiceFace(
  value: Int,
  rotationDeg: Float,
  scale: Float,
  borderColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = CrispWhite,
    border = BorderStroke(2.5.dp, borderColor),
    shadowElevation = 6.dp,
    modifier = modifier
      .size(62.dp)
      .graphicsLayer {
        rotationZ = rotationDeg
        scaleX = scale
        scaleY = scale
      },
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
      val w = size.width
      val h = size.height
      val r = w * 0.13f
      val tl = Offset(w * 0.2f, h * 0.2f)
      val tc = Offset(w * 0.5f, h * 0.2f)
      val tr = Offset(w * 0.8f, h * 0.2f)
      val ml = Offset(w * 0.2f, h * 0.5f)
      val mc = Offset(w * 0.5f, h * 0.5f)
      val mr = Offset(w * 0.8f, h * 0.5f)
      val bl = Offset(w * 0.2f, h * 0.8f)
      val bc = Offset(w * 0.5f, h * 0.8f)
      val br = Offset(w * 0.8f, h * 0.8f)

      val pips = when (value) {
        1 -> listOf(mc)
        2 -> listOf(tl, br)
        3 -> listOf(tl, mc, br)
        4 -> listOf(tl, tr, bl, br)
        5 -> listOf(tl, tr, mc, bl, br)
        else -> listOf(tl, tr, ml, mr, bl, br)
      }
      val pipColor = if (value == 6) Color(0xFFDC2626) else RoyalPurpleDeep
      pips.forEach { pt ->
        drawCircle(pipColor, r, pt)
      }
    }
  }
}
