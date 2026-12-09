package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.StudioDestination
import com.example.themeengine.ComponentShape
import com.example.themeengine.GlassMaterialConfig
import com.example.themeengine.GlassPreset
import com.example.themeengine.ThemePresets
import com.example.themeengine.WallpaperConfig
import com.example.themeengine.WallpaperKind
import com.example.themeengine.parseHexColorOrNull
import com.example.themeengine.toComposeColor
import com.example.themeengine.toHexString

@Composable
fun LiquidGlassSurface(
  glass: GlassMaterialConfig,
  shape: Shape,
  modifier: Modifier = Modifier,
  elevation: Dp = (glass.shadowIntensity * 18f).dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val tint = glass.surfaceTintHex.toComposeColor()
  val bgColor = tint.copy(alpha = glass.backgroundOpacity.coerceIn(0.08f, 0.96f))
  val borderTopColor = Color.White.copy(alpha = (glass.borderOpacity * 0.95f).coerceIn(0.05f, 0.85f))
  val borderBottomColor = Color.White.copy(alpha = (glass.borderOpacity * 0.28f).coerceIn(0.03f, 0.45f))
  val highlightAlpha = (glass.highlightIntensity * 0.34f).coerceIn(0f, 0.5f)
  val reflectionAlpha = (glass.reflectionIntensity * 0.24f).coerceIn(0f, 0.4f)

  Box(
    modifier =
      modifier
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .background(bgColor)
        .drawBehind {
          // Top specular caustic reflection band
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = highlightAlpha),
                    Color.White.copy(alpha = reflectionAlpha * 0.25f),
                    Color.Transparent,
                  ),
                startY = 0f,
                endY = size.height * 0.55f,
              ),
          )
          // Subtle diagonal glass sheen
          drawRect(
            brush =
              Brush.linearGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = reflectionAlpha),
                    Color.Transparent,
                    Color.White.copy(alpha = reflectionAlpha * 0.35f),
                  ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
              ),
          )
        }
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(listOf(borderTopColor, borderBottomColor)),
          shape = shape,
        ),
    content = content,
  )
}

@Composable
fun LiquidGlassFloatingNavBar(
  currentTab: StudioDestination,
  onSelectTab: (StudioDestination) -> Unit,
  glass: GlassMaterialConfig,
  barShape: ComponentShape,
  indicatorShape: ComponentShape,
  iconColor: Color,
  activeIconColor: Color,
  selectedIndicatorColor: Color,
  reducedMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  val composeBarShape = barShape.toComposeShape(glass.cornerRadiusDp)
  val composeIndicatorShape = indicatorShape.toComposeShape(16f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      glass = glass,
      shape = composeBarShape,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StudioDestination.entries.forEach { dest ->
          val selected = dest == currentTab
          val tint by
            animateColorAsState(
              targetValue = if (selected) activeIconColor else iconColor,
              animationSpec =
                if (reducedMotion) spring(stiffness = Spring.StiffnessHigh)
                else spring(stiffness = Spring.StiffnessMediumLow),
              label = "navTint",
            )
          val pillColor by
            animateColorAsState(
              targetValue = if (selected) selectedIndicatorColor else Color.Transparent,
              animationSpec =
                if (reducedMotion) spring(stiffness = Spring.StiffnessHigh)
                else spring(stiffness = Spring.StiffnessMediumLow),
              label = "navIndicator",
            )
          val icon =
            when (dest) {
              StudioDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
              StudioDestination.EDITOR -> if (selected) Icons.Filled.Palette else Icons.Outlined.Palette
              StudioDestination.PREVIEW ->
                if (selected) Icons.Filled.PhoneIphone else Icons.Outlined.PhoneIphone
              StudioDestination.WALLPAPER ->
                if (selected) Icons.Filled.Wallpaper else Icons.Outlined.Wallpaper
              StudioDestination.SAVED ->
                if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
              StudioDestination.SETTINGS ->
                if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
            }
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(composeIndicatorShape)
                .background(pillColor)
                .clickable { onSelectTab(dest) }
                .padding(vertical = 6.dp, horizontal = 2.dp)
                .testTag("nav_${dest.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = dest.label,
              tint = tint,
              modifier = Modifier.size(21.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = dest.label,
              color = tint,
              fontSize = 10.sp,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun WallpaperSurfaceLayer(
  wallpaper: WallpaperConfig,
  modifier: Modifier = Modifier,
) {
  val c1 = wallpaper.primaryColor.toComposeColor()
  val c2 = wallpaper.secondaryColor.toComposeColor()
  val c3 = wallpaper.tertiaryColor.toComposeColor()
  val blurMod =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && wallpaper.blurIntensity > 0.03f) {
      Modifier.blur((wallpaper.blurIntensity * 22f).dp)
    } else {
      Modifier
    }
  val colorFilter =
    remember(wallpaper.brightness, wallpaper.contrast) {
      val c = wallpaper.contrast
      val b = (wallpaper.brightness - 1f) * 128f
      val t = (1f - c) * 128f + b
      ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f,
          ),
        ),
      )
    }

  Box(modifier = modifier.clip(RoundedCornerShape(0.dp))) {
    when (wallpaper.kind) {
      WallpaperKind.SOLID -> {
        Box(modifier = Modifier.fillMaxSize().then(blurMod).background(c1))
      }
      WallpaperKind.GRADIENT -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .then(blurMod)
              .background(Brush.linearGradient(listOf(c1, c2, c3))),
        )
      }
      WallpaperKind.ABSTRACT -> {
        Canvas(modifier = Modifier.fillMaxSize().then(blurMod)) {
          drawRect(Brush.verticalGradient(listOf(c1, c3)))
          drawCircle(
            color = c2.copy(alpha = 0.72f),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.25f, size.height * 0.28f),
          )
          drawCircle(
            color = c1.copy(alpha = 0.65f),
            radius = size.minDimension * 0.50f,
            center = Offset(size.width * 0.80f, size.height * 0.72f),
          )
        }
      }
      WallpaperKind.PATTERN -> {
        Canvas(modifier = Modifier.fillMaxSize().then(blurMod).background(c1)) {
          val step = 46.dp.toPx()
          var y = 0f
          while (y < size.height + step) {
            var x = 0f
            while (x < size.width + step) {
              drawCircle(
                color = c2.copy(alpha = 0.45f),
                radius = 10.dp.toPx(),
                center = Offset(x, y),
                style = Stroke(width = 1.5.dp.toPx()),
              )
              x += step
            }
            y += step
          }
        }
      }
      WallpaperKind.TEXTURE -> {
        Canvas(modifier = Modifier.fillMaxSize().then(blurMod)) {
          drawRect(Brush.linearGradient(listOf(c1, c2)))
          for (i in 0..10) {
            val baseY = size.height * (i / 10f)
            val path =
              Path().apply {
                moveTo(0f, baseY)
                cubicTo(
                  size.width * 0.35f,
                  baseY - 30f,
                  size.width * 0.65f,
                  baseY + 30f,
                  size.width,
                  baseY,
                )
              }
            drawPath(path, color = c3.copy(alpha = 0.32f), style = Stroke(width = 3.dp.toPx()))
          }
        }
      }
      WallpaperKind.GLASS -> {
        val drawableRes =
          if (wallpaper.drawableKey == "obsidian_prism") {
            R.drawable.img_wallpaper_obsidian_prism_1796805251801
          } else {
            R.drawable.img_wallpaper_liquid_emerald_1796805251799
          }
        Image(
          painter = painterResource(id = drawableRes),
          contentDescription = "Liquid glass wallpaper",
          contentScale = ContentScale.Crop,
          colorFilter = colorFilter,
          modifier =
            Modifier
              .fillMaxSize()
              .then(blurMod)
              .graphicsLayer {
                scaleX = wallpaper.scale
                scaleY = wallpaper.scale
                translationX = wallpaper.offsetX * 140f
                translationY = wallpaper.offsetY * 180f
              },
        )
      }
      WallpaperKind.UPLOADED_IMAGE -> {
        if (!wallpaper.uploadedImageUri.isNullOrBlank()) {
          AsyncImage(
            model = wallpaper.uploadedImageUri,
            contentDescription = "Uploaded chat wallpaper",
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier =
              Modifier
                .fillMaxSize()
                .then(blurMod)
                .graphicsLayer {
                  scaleX = wallpaper.scale
                  scaleY = wallpaper.scale
                  translationX = wallpaper.offsetX * 140f
                  translationY = wallpaper.offsetY * 180f
                },
          )
        } else {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(c1, c2))),
          )
        }
      }
    }

    if (wallpaper.overlayOpacity > 0.01f) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(c3.copy(alpha = wallpaper.overlayOpacity.coerceIn(0f, 0.85f))),
      )
    }
  }
}

@Composable
fun ComponentShapeSelector(
  title: String,
  selected: ComponentShape,
  onSelect: (ComponentShape) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ComponentShape.entries.forEach { shapeOption ->
        val isSelected = shapeOption == selected
        FilterChip(
          selected = isSelected,
          onClick = { onSelect(shapeOption) },
          modifier = Modifier.testTag("${tagPrefix}_shape_${shapeOption.name.lowercase()}"),
          leadingIcon = {
            Box(
              modifier =
                Modifier
                  .size(16.dp)
                  .clip(shapeOption.toComposeShape(5f))
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                  ),
            )
          },
          label = { Text(shapeOption.label, fontSize = 12.sp) },
        )
      }
    }
  }
}

@Composable
fun ColorPickerRow(
  label: String,
  colorHex: Long,
  onColorSelected: (Long) -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
) {
  var showDialog by remember { mutableStateOf(false) }
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable { showDialog = true }
        .padding(horizontal = 8.dp, vertical = 8.dp)
        .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(label, style = MaterialTheme.typography.bodyLarge)
      Text(
        text = colorHex.toHexString(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Box(
      modifier =
        Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(colorHex.toComposeColor())
          .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
    )
  }

  if (showDialog) {
    ColorEditorDialog(
      title = label,
      initialColor = colorHex,
      onDismiss = { showDialog = false },
      onConfirm = {
        onColorSelected(it)
        showDialog = false
      },
    )
  }
}

@Composable
fun ColorEditorDialog(
  title: String,
  initialColor: Long,
  onDismiss: () -> Unit,
  onConfirm: (Long) -> Unit,
) {
  val initColor = initialColor.toComposeColor()
  var red by remember { mutableFloatStateOf(initColor.red) }
  var green by remember { mutableFloatStateOf(initColor.green) }
  var blue by remember { mutableFloatStateOf(initColor.blue) }
  var alpha by remember { mutableFloatStateOf(initColor.alpha) }
  var hexInput by remember { mutableStateOf(initialColor.toHexString()) }

  fun currentPacked(): Long {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()) and 0xFFFFFFFFL
  }

  val quickSwatches =
    listOf(
      0xFF1FAF62L, 0xFF25D366L, 0xFF0A4D38L, 0xFFD9FDD3L,
      0xFFFFFFFFL, 0xFFFBF9F5L, 0xFFEFEFF2L, 0xFF1F2724L,
      0xFF0E1311L, 0xFF2D7FF9L, 0xFF53BDEBL, 0xFFE53935L,
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(red, green, blue, alpha))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
          )
          OutlinedTextField(
            value = hexInput,
            onValueChange = { raw ->
              hexInput = raw
              raw.parseHexColorOrNull()?.let { parsed ->
                val c = parsed.toComposeColor()
                red = c.red
                green = c.green
                blue = c.blue
                alpha = c.alpha
              }
            },
            label = { Text("Hex (#AARRGGBB)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          quickSwatches.forEach { sw ->
            Box(
              modifier =
                Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(sw.toComposeColor())
                  .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                  .clickable {
                    val c = sw.toComposeColor()
                    red = c.red
                    green = c.green
                    blue = c.blue
                    alpha = c.alpha
                    hexInput = sw.toHexString()
                  },
            )
          }
        }
        LabeledSlider("Red", red, { red = it; hexInput = currentPacked().toHexString() }, Color(0xFFE53935))
        LabeledSlider("Green", green, { green = it; hexInput = currentPacked().toHexString() }, Color(0xFF1FAF62))
        LabeledSlider("Blue", blue, { blue = it; hexInput = currentPacked().toHexString() }, Color(0xFF2D7FF9))
        LabeledSlider("Opacity", alpha, { alpha = it; hexInput = currentPacked().toHexString() }, MaterialTheme.colorScheme.primary)
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(currentPacked()) }) { Text("Apply Color") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun LabeledSlider(
  label: String,
  value: Float,
  onValueChange: (Float) -> Unit,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  valueLabel: String = "${(value * 100).toInt()}%",
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(label, style = MaterialTheme.typography.labelMedium)
      Text(valueLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
    )
  }
}

@Composable
fun GlassMaterialInspector(
  title: String,
  glass: GlassMaterialConfig,
  isDark: Boolean,
  onUpdate: (GlassMaterialConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GlassPreset.entries.forEach { preset ->
          FilterChip(
            selected = glass.preset == preset,
            onClick = { onUpdate(ThemePresets.applyGlassPreset(glass, preset, isDark)) },
            label = { Text(preset.label, fontSize = 12.sp) },
          )
        }
      }
      LabeledSlider("Blur Intensity", glass.blurIntensity, { onUpdate(glass.copy(blurIntensity = it)) })
      LabeledSlider("Background Opacity", glass.backgroundOpacity, { onUpdate(glass.copy(backgroundOpacity = it)) }, valueRange = 0.1f..0.95f)
      LabeledSlider("Border Opacity", glass.borderOpacity, { onUpdate(glass.copy(borderOpacity = it)) })
      LabeledSlider("Highlight Intensity", glass.highlightIntensity, { onUpdate(glass.copy(highlightIntensity = it)) })
      LabeledSlider("Reflection Intensity", glass.reflectionIntensity, { onUpdate(glass.copy(reflectionIntensity = it)) })
      LabeledSlider("Shadow Intensity", glass.shadowIntensity, { onUpdate(glass.copy(shadowIntensity = it)) })
      LabeledSlider(
        label = "Glass Corner Radius",
        value = glass.cornerRadiusDp,
        onValueChange = { onUpdate(glass.copy(cornerRadiusDp = it)) },
        valueRange = 0f..34f,
        valueLabel = "${glass.cornerRadiusDp.toInt()} dp",
      )
      ColorPickerRow(
        label = "Surface Tint",
        colorHex = glass.surfaceTintHex,
        onColorSelected = { onUpdate(glass.copy(surfaceTintHex = it)) },
        tag = "glass_tint_${title.lowercase().replace(" ", "_")}",
      )
    }
  }
}
