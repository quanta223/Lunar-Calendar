package com.example.lunar.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

val LocalCardContainerAlpha = compositionLocalOf { 1f }

@Immutable
data class AdaptiveLayoutInfo(
  val windowWidthDp: Dp,
  val windowHeightDp: Dp,
  val isUltraCompact: Boolean,
  val isCompactHeight: Boolean,
  val useNavigationRail: Boolean,
  val isTwoPane: Boolean,
  val isTabletopPosture: Boolean,
  val isBookPosture: Boolean,
  val hingeHorizontalGapDp: Dp = 16.dp,
  val hingeVerticalGapDp: Dp = 12.dp,
  val topPaneMaxHeightDp: Dp? = null,
  val leftPaneWidthFraction: Float = 0.5f,
) {
  val horizontalPadding: Dp
    get() = when {
      isUltraCompact -> 10.dp
      isTwoPane -> 18.dp
      else -> 14.dp
    }
}

@Composable
fun rememberFoldingFeatureState(): State<FoldingFeature?> {
  val context = LocalContext.current
  return produceState<FoldingFeature?>(initialValue = null, context) {
    val activity = context.findComponentActivity() ?: return@produceState
    runCatching {
      WindowInfoTracker.getOrCreate(activity)
        .windowLayoutInfo(activity)
        .collect { layoutInfo ->
          value = layoutInfo.displayFeatures
            .filterIsInstance<FoldingFeature>()
            .firstOrNull()
        }
    }
  }
}

@Composable
fun rememberAdaptiveLayoutInfo(
  windowWidthDp: Dp,
  windowHeightDp: Dp,
  foldingFeature: FoldingFeature?,
): AdaptiveLayoutInfo {
  val density = LocalDensity.current
  val isBook = foldingFeature != null &&
    foldingFeature.orientation == FoldingFeature.Orientation.VERTICAL &&
    (foldingFeature.state == FoldingFeature.State.HALF_OPENED || foldingFeature.isSeparating)

  val isTabletop = foldingFeature != null &&
    foldingFeature.orientation == FoldingFeature.Orientation.HORIZONTAL &&
    (foldingFeature.state == FoldingFeature.State.HALF_OPENED || foldingFeature.isSeparating)

  val isUltraCompact = windowWidthDp < 360.dp
  val isCompactHeight = windowHeightDp < 520.dp
  val useRail = (windowWidthDp >= 600.dp || isBook) && !isCompactHeight
  val isTwoPane = windowWidthDp >= 780.dp || isBook || (windowWidthDp >= 600.dp && windowHeightDp < 560.dp)

  var hingeHorizGap = 18.dp
  var leftFraction = 0.5f
  if (isBook) {
    val bounds = foldingFeature.bounds
    val hingeWidthDp = with(density) { bounds.width().toDp() }
    val hingeCenterDp = with(density) { ((bounds.left + bounds.right) / 2f).toDp() }
    hingeHorizGap = hingeWidthDp.coerceAtLeast(16.dp)
    leftFraction = (hingeCenterDp / windowWidthDp).coerceIn(0.35f, 0.65f)
  }

  var hingeVertGap = 12.dp
  var topPaneHeight: Dp? = null
  if (isTabletop) {
    val bounds = foldingFeature.bounds
    val hingeHeightDp = with(density) { bounds.height().toDp() }
    val topDp = with(density) { bounds.top.toDp() }
    hingeVertGap = hingeHeightDp.coerceAtLeast(16.dp)
    if (topDp >= 140.dp) {
      topPaneHeight = topDp
    }
  }

  return AdaptiveLayoutInfo(
    windowWidthDp = windowWidthDp,
    windowHeightDp = windowHeightDp,
    isUltraCompact = isUltraCompact,
    isCompactHeight = isCompactHeight,
    useNavigationRail = useRail,
    isTwoPane = isTwoPane,
    isTabletopPosture = isTabletop,
    isBookPosture = isBook,
    hingeHorizontalGapDp = hingeHorizGap,
    hingeVerticalGapDp = hingeVertGap,
    topPaneMaxHeightDp = topPaneHeight,
    leftPaneWidthFraction = leftFraction
  )
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
  is ComponentActivity -> this
  is ContextWrapper -> baseContext.findComponentActivity()
  else -> null
}
