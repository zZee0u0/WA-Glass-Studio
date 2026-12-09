package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.example.R
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.ThemeJsonCodec
import com.example.themeengine.WallpaperConfig
import com.example.themeengine.WallpaperKind
import com.example.themeengine.WhatsAppThemeConfig
import com.example.themeengine.toHexString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object ExportManager {

  suspend fun renderWallpaperBitmap(
    context: Context,
    wallpaper: WallpaperConfig,
    width: Int = 1080,
    height: Int = 1920,
  ): Bitmap =
    withContext(Dispatchers.IO) {
      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      val c1 = wallpaper.primaryColor.toInt()
      val c2 = wallpaper.secondaryColor.toInt()
      val c3 = wallpaper.tertiaryColor.toInt()

      when (wallpaper.kind) {
        WallpaperKind.SOLID -> {
          canvas.drawColor(c1)
        }
        WallpaperKind.GRADIENT -> {
          val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              shader =
                LinearGradient(
                  0f,
                  0f,
                  width.toFloat(),
                  height.toFloat(),
                  intArrayOf(c1, c2, c3),
                  floatArrayOf(0f, 0.55f, 1f),
                  Shader.TileMode.CLAMP,
                )
            }
          canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        }
        WallpaperKind.ABSTRACT -> {
          val bgPaint =
            Paint().apply {
              shader =
                LinearGradient(0f, 0f, 0f, height.toFloat(), c1, c3, Shader.TileMode.CLAMP)
            }
          canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
          val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c2
            alpha = 180
          }
          canvas.drawCircle(width * 0.25f, height * 0.30f, width * 0.48f, orb1)
          val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c1
            alpha = 150
          }
          canvas.drawCircle(width * 0.80f, height * 0.68f, width * 0.52f, orb2)
        }
        WallpaperKind.PATTERN -> {
          canvas.drawColor(c1)
          val p =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = c2
              alpha = 120
              strokeWidth = 3f
              style = Paint.Style.STROKE
            }
          val step = 110f
          var y = 0f
          while (y < height + step) {
            var x = 0f
            while (x < width + step) {
              canvas.drawCircle(x, y, 26f, p)
              canvas.drawLine(x - 16f, y, x + 16f, y, p)
              x += step
            }
            y += step
          }
        }
        WallpaperKind.TEXTURE -> {
          val bg =
            Paint().apply {
              shader =
                LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), c1, c2, Shader.TileMode.CLAMP)
            }
          canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
          val wavePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = c3
              alpha = 70
              style = Paint.Style.STROKE
              strokeWidth = 6f
            }
          for (i in 0..14) {
            val path = Path()
            val baseY = i * (height / 14f)
            path.moveTo(0f, baseY)
            path.cubicTo(
              width * 0.33f,
              baseY - 60f,
              width * 0.66f,
              baseY + 60f,
              width.toFloat(),
              baseY,
            )
            canvas.drawPath(path, wavePaint)
          }
        }
        WallpaperKind.GLASS -> {
          val resId =
            when (wallpaper.drawableKey) {
              "obsidian_prism" -> R.drawable.img_wallpaper_obsidian_prism_1796805251801
              else -> R.drawable.img_wallpaper_liquid_emerald_1796805251799
            }
          val decoded = BitmapFactory.decodeResource(context.resources, resId)
          if (decoded != null) {
            drawScaledTransformedBitmap(canvas, decoded, wallpaper, width, height)
            decoded.recycle()
          } else {
            canvas.drawColor(c1)
          }
        }
        WallpaperKind.UPLOADED_IMAGE -> {
          val uriStr = wallpaper.uploadedImageUri
          val decoded =
            if (!uriStr.isNullOrBlank()) {
              runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                  BitmapFactory.decodeStream(it)
                }
              }.getOrNull()
            } else null
          if (decoded != null) {
            drawScaledTransformedBitmap(canvas, decoded, wallpaper, width, height)
            decoded.recycle()
          } else {
            val bg =
              Paint().apply {
                shader =
                  LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), c1, c2, Shader.TileMode.CLAMP)
              }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
          }
        }
      }

      // Apply overlay opacity
      if (wallpaper.overlayOpacity > 0.01f) {
        val overlayPaint =
          Paint().apply {
            color = c3
            alpha = (wallpaper.overlayOpacity.coerceIn(0f, 0.85f) * 255).toInt()
          }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
      }

      // Optional mild software box blur approximation if blurIntensity > 0.1f and below API 31
      if (wallpaper.blurIntensity > 0.15f) {
        val downW = (width / (4 + (wallpaper.blurIntensity * 12).toInt())).coerceAtLeast(32)
        val downH = (height / (4 + (wallpaper.blurIntensity * 12).toInt())).coerceAtLeast(32)
        val small = Bitmap.createScaledBitmap(bitmap, downW, downH, true)
        val blurred = Bitmap.createScaledBitmap(small, width, height, true)
        canvas.drawBitmap(blurred, 0f, 0f, null)
        small.recycle()
        blurred.recycle()
      }

      bitmap
    }

  private fun drawScaledTransformedBitmap(
    canvas: Canvas,
    src: Bitmap,
    wallpaper: WallpaperConfig,
    targetW: Int,
    targetH: Int,
  ) {
    val cm = ColorMatrix()
    val c = wallpaper.contrast
    val b = (wallpaper.brightness - 1f) * 128f
    val translate = (1f - c) * 128f + b
    cm.set(
      floatArrayOf(
        c, 0f, 0f, 0f, translate,
        0f, c, 0f, 0f, translate,
        0f, 0f, c, 0f, translate,
        0f, 0f, 0f, 1f, 0f,
      ),
    )
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter = ColorMatrixColorFilter(cm)
    }

    val baseScale = maxOf(targetW.toFloat() / src.width, targetH.toFloat() / src.height)
    val finalScale = baseScale * wallpaper.scale.coerceIn(0.5f, 3.0f)
    val drawW = src.width * finalScale
    val drawH = src.height * finalScale
    val left = (targetW - drawW) / 2f + (wallpaper.offsetX * targetW * 0.35f)
    val top = (targetH - drawH) / 2f + (wallpaper.offsetY * targetH * 0.35f)
    canvas.drawBitmap(src, null, RectF(left, top, left + drawW, top + drawH), paint)
  }

  suspend fun renderThemePreviewBitmap(
    context: Context,
    theme: WhatsAppThemeConfig,
    isDark: Boolean,
  ): Bitmap =
    withContext(Dispatchers.IO) {
      val width = 1080
      val height = 1920
      val mode: ModeThemeConfig = theme.modeConfig(isDark)
      val bitmap = renderWallpaperBitmap(context, mode.wallpaper, width, height)
      val canvas = Canvas(bitmap)

      // Top showcase banner
      val headerPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.header.backgroundColor.toInt()
          alpha = (mode.header.glass.backgroundOpacity * 255).toInt().coerceIn(140, 245)
        }
      canvas.drawRect(0f, 0f, width.toFloat(), 240f, headerPaint)

      val titlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.header.textColor.toInt()
          textSize = 54f
          isFakeBoldText = true
        }
      canvas.drawText(theme.name, 64f, 128f, titlePaint)

      val subPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.global.secondaryTextColor.toInt()
          textSize = 34f
        }
      val modeLabel = if (isDark) "Dark Mode" else "Light Mode"
      canvas.drawText("WhatsApp iOS 26 • $modeLabel Preview", 64f, 186f, subPaint)

      // Sample incoming bubble
      val inRect = RectF(64f, 360f, 760f, 540f)
      val inPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mode.incomingBubble.backgroundColor.toInt() }
      val inRadius = mode.incomingBubble.shape.previewCornerDp() * 2.2f
      canvas.drawRoundRect(inRect, inRadius, inRadius, inPaint)

      val inTextPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.incomingBubble.textColor.toInt()
          textSize = 40f
        }
      canvas.drawText("Liquid Glass looks super clean! 🫧", 104f, 445f, inTextPaint)
      val inTimePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.incomingBubble.timestampColor.toInt()
          textSize = 28f
        }
      canvas.drawText("09:41", 640f, 505f, inTimePaint)

      // Sample outgoing bubble
      val outRect = RectF(280f, 600f, 1016f, 790f)
      val outPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mode.outgoingBubble.backgroundColor.toInt() }
      val outRadius = mode.outgoingBubble.shape.previewCornerDp() * 2.2f
      canvas.drawRoundRect(outRect, outRadius, outRadius, outPaint)

      val outTextPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.outgoingBubble.textColor.toInt()
          textSize = 40f
        }
      canvas.drawText("Built in WA Glass Studio ✨", 324f, 690f, outTextPaint)
      val outTimePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.outgoingBubble.timestampColor.toInt()
          textSize = 28f
        }
      canvas.drawText("09:42 ✓✓", 840f, 755f, outTimePaint)

      // Palette swatch card
      val cardRect = RectF(64f, 1180f, 1016f, 1560f)
      val cardPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.navigation.glass.surfaceTintHex.toInt()
          alpha = (mode.navigation.glass.backgroundOpacity * 255).toInt().coerceIn(170, 245)
        }
      canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

      val swatches =
        listOf(
          mode.global.accentColor,
          mode.incomingBubble.backgroundColor,
          mode.outgoingBubble.backgroundColor,
          mode.global.backgroundColor,
          mode.composer.backgroundColor,
        )
      swatches.forEachIndexed { idx, colorLong ->
        val cx = 175f + idx * 182f
        val cy = 1320f
        val swPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorLong.toInt() }
        canvas.drawCircle(cx, cy, 58f, swPaint)
        val hexPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mode.global.primaryTextColor.toInt()
            textSize = 22f
            textAlign = Paint.Align.CENTER
          }
        canvas.drawText(colorLong.toHexString().takeLast(6), cx, 1425f, hexPaint)
      }

      // Floating composer bar preview
      val compRect = RectF(64f, 1660f, 1016f, 1790f)
      val compRadius = mode.composer.shape.previewCornerDp() * 2.2f
      val compPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.composer.backgroundColor.toInt()
          alpha = (mode.composer.glass.backgroundOpacity * 255).toInt().coerceIn(170, 245)
        }
      canvas.drawRoundRect(compRect, compRadius, compRadius, compPaint)
      val phPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = mode.composer.placeholderColor.toInt()
          textSize = 36f
        }
      canvas.drawText("Message • Simulated Studio Preview", 120f, 1738f, phPaint)

      bitmap
    }

  suspend fun writeBitmapToCache(context: Context, bitmap: Bitmap, filename: String): File =
    withContext(Dispatchers.IO) {
      val dir = File(context.cacheDir, "exports").apply { mkdirs() }
      val file = File(dir, filename)
      FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      file
    }

  suspend fun writeTextToCache(context: Context, content: String, filename: String): File =
    withContext(Dispatchers.IO) {
      val dir = File(context.cacheDir, "exports").apply { mkdirs() }
      val file = File(dir, filename)
      file.writeText(content)
      file
    }

  fun createPresetBackupBundleJson(themes: List<WhatsAppThemeConfig>, activeTheme: WhatsAppThemeConfig): String {
    val root = JSONObject()
    root.put("backupFormat", "wa_glass_studio_backup_v1")
    root.put("exportedAt", System.currentTimeMillis())
    root.put("note", "Backup for WA Glass Studio only. Not an official WhatsApp import file.")
    root.put("activeThemeId", activeTheme.id)
    val arr = JSONArray()
    themes.forEach { t -> arr.put(JSONObject(ThemeJsonCodec.encode(t))) }
    root.put("themes", arr)
    return root.toString(2)
  }

  fun shareExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
    val authority = "${context.packageName}.fileprovider"
    val uri = FileProvider.getUriForFile(context, authority, file)
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }
}
