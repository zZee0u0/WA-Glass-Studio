package com.example.themeengine

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

enum class AppearanceMode(val label: String) {
  LIGHT("Light"),
  DARK("Dark"),
  SYSTEM("System"),
}

enum class GlassPreset(val label: String) {
  CLEAR_GLASS("Clear Glass"),
  FROSTED_GLASS("Frosted Glass"),
  SOFT_GLASS("Soft Glass"),
  TINTED_GLASS("Tinted Glass"),
  DARK_GLASS("Dark Glass"),
}

enum class ComponentShape(val label: String) {
  ROUNDED("Rounded"),
  SOFT_ROUNDED("Soft Rounded"),
  SQUARE("Square"),
  PILL("Pill"),
  CIRCULAR("Circular");

  fun toComposeShape(customCornerDp: Float? = null): Shape =
    when (this) {
      ROUNDED -> RoundedCornerShape((customCornerDp ?: 18f).coerceIn(4f, 36f).dp)
      SOFT_ROUNDED -> RoundedCornerShape(10.dp)
      SQUARE -> RoundedCornerShape(2.dp)
      PILL -> RoundedCornerShape(percent = 50)
      CIRCULAR -> CircleShape
    }

  fun previewCornerDp(): Float =
    when (this) {
      ROUNDED -> 18f
      SOFT_ROUNDED -> 10f
      SQUARE -> 2f
      PILL -> 28f
      CIRCULAR -> 32f
    }
}

enum class WallpaperKind(val label: String) {
  SOLID("Solid Color"),
  GRADIENT("Gradient"),
  ABSTRACT("Abstract Art"),
  PATTERN("Minimal Pattern"),
  TEXTURE("Soft Texture"),
  GLASS("Liquid Glass"),
  UPLOADED_IMAGE("Uploaded Photo"),
}

data class GlassMaterialConfig(
  val preset: GlassPreset = GlassPreset.FROSTED_GLASS,
  val blurIntensity: Float = 0.65f,
  val backgroundOpacity: Float = 0.72f,
  val surfaceTintHex: Long = 0xFFFFFFFFL,
  val borderOpacity: Float = 0.35f,
  val highlightIntensity: Float = 0.45f,
  val shadowIntensity: Float = 0.22f,
  val reflectionIntensity: Float = 0.35f,
  val cornerRadiusDp: Float = 22f,
)

data class GlobalAppearanceConfig(
  val backgroundColor: Long,
  val surfaceColor: Long,
  val primaryTextColor: Long,
  val secondaryTextColor: Long,
  val accentColor: Long,
  val dividerColor: Long,
)

data class ChatListStyleConfig(
  val backgroundColor: Long,
  val contactNameColor: Long,
  val messagePreviewColor: Long,
  val timestampColor: Long,
  val unreadBadgeColor: Long,
  val unreadBadgeTextColor: Long,
  val avatarSizeDp: Float = 52f,
  val avatarShape: ComponentShape = ComponentShape.CIRCULAR,
  val rowSpacingDp: Float = 6f,
  val showDividers: Boolean = true,
  val selectedChatBackgroundColor: Long,
  val rowCardShape: ComponentShape = ComponentShape.ROUNDED,
  val unreadBadgeShape: ComponentShape = ComponentShape.PILL,
)

data class IncomingBubbleConfig(
  val backgroundColor: Long,
  val textColor: Long,
  val timestampColor: Long,
  val shape: ComponentShape = ComponentShape.ROUNDED,
  val borderColor: Long,
  val borderWidthDp: Float = 0.6f,
  val shadowIntensity: Float = 0.14f,
)

data class OutgoingBubbleConfig(
  val backgroundColor: Long,
  val textColor: Long,
  val timestampColor: Long,
  val readReceiptColor: Long,
  val shape: ComponentShape = ComponentShape.ROUNDED,
  val borderColor: Long,
  val borderWidthDp: Float = 0.6f,
  val shadowIntensity: Float = 0.16f,
)

data class ChatComposerConfig(
  val backgroundColor: Long,
  val inputTextColor: Long,
  val placeholderColor: Long,
  val attachmentIconColor: Long,
  val cameraIconColor: Long,
  val micIconColor: Long,
  val shape: ComponentShape = ComponentShape.PILL,
  val glass: GlassMaterialConfig,
  val borderColor: Long,
  val borderWidthDp: Float = 1.0f,
  val shadowIntensity: Float = 0.20f,
)

data class NavigationStyleConfig(
  val backgroundColor: Long,
  val glass: GlassMaterialConfig,
  val iconColor: Long,
  val activeIconColor: Long,
  val selectedIndicatorColor: Long,
  val barShape: ComponentShape = ComponentShape.PILL,
  val indicatorShape: ComponentShape = ComponentShape.PILL,
  val elevationDp: Float = 12f,
)

data class HeaderStyleConfig(
  val backgroundColor: Long,
  val textColor: Long,
  val backIconColor: Long,
  val actionIconColor: Long,
  val avatarShape: ComponentShape = ComponentShape.CIRCULAR,
  val glass: GlassMaterialConfig,
  val shape: ComponentShape = ComponentShape.SQUARE,
)

data class ControlsStyleConfig(
  val primaryButtonColor: Long,
  val primaryButtonTextColor: Long,
  val primaryButtonShape: ComponentShape = ComponentShape.PILL,
  val secondaryButtonColor: Long,
  val secondaryButtonTextColor: Long,
  val secondaryButtonShape: ComponentShape = ComponentShape.ROUNDED,
  val fabColor: Long,
  val fabIconColor: Long,
  val fabShape: ComponentShape = ComponentShape.CIRCULAR,
  val iconButtonColor: Long,
  val iconButtonShape: ComponentShape = ComponentShape.CIRCULAR,
  val toggleActiveColor: Long,
  val toggleTrackColor: Long,
  val toggleShape: ComponentShape = ComponentShape.PILL,
  val searchBackgroundColor: Long,
  val searchTextColor: Long,
  val searchBarShape: ComponentShape = ComponentShape.PILL,
  val selectionColor: Long,
  val selectionControlShape: ComponentShape = ComponentShape.SOFT_ROUNDED,
)

data class SettingsPageStyleConfig(
  val backgroundColor: Long,
  val sectionBackgroundColor: Long,
  val rowBackgroundColor: Long,
  val iconColor: Long,
  val titleColor: Long,
  val descriptionColor: Long,
  val dividerColor: Long,
  val profileCardBackgroundColor: Long,
  val sectionCornerRadiusDp: Float = 18f,
  val sectionShape: ComponentShape = ComponentShape.ROUNDED,
  val profileCardShape: ComponentShape = ComponentShape.ROUNDED,
)

data class StatusUpdatesStyleConfig(
  val ringColor: Long,
  val viewedRingColor: Long,
  val backgroundColor: Long,
  val channelCardBackgroundColor: Long,
  val textColor: Long,
  val iconColor: Long,
  val unreadIndicatorColor: Long,
  val ringShape: ComponentShape = ComponentShape.CIRCULAR,
  val channelCardShape: ComponentShape = ComponentShape.ROUNDED,
)

data class CallsStyleConfig(
  val backgroundColor: Long,
  val incomingIconColor: Long,
  val outgoingIconColor: Long,
  val missedIndicatorColor: Long,
  val callButtonColor: Long,
  val callButtonIconColor: Long,
  val contactTextColor: Long,
  val videoControlColor: Long,
  val callButtonShape: ComponentShape = ComponentShape.CIRCULAR,
  val rowShape: ComponentShape = ComponentShape.SOFT_ROUNDED,
)

data class WallpaperConfig(
  val kind: WallpaperKind = WallpaperKind.GLASS,
  val primaryColor: Long,
  val secondaryColor: Long,
  val tertiaryColor: Long,
  val drawableKey: String = "liquid_emerald",
  val uploadedImageUri: String? = null,
  val scale: Float = 1.0f,
  val offsetX: Float = 0f,
  val offsetY: Float = 0f,
  val blurIntensity: Float = 0.08f,
  val brightness: Float = 1.0f,
  val contrast: Float = 1.0f,
  val overlayOpacity: Float = 0.14f,
  val cropAspectLabel: String = "9:16 Chat",
)

data class ModeThemeConfig(
  val global: GlobalAppearanceConfig,
  val chatList: ChatListStyleConfig,
  val incomingBubble: IncomingBubbleConfig,
  val outgoingBubble: OutgoingBubbleConfig,
  val composer: ChatComposerConfig,
  val navigation: NavigationStyleConfig,
  val header: HeaderStyleConfig,
  val controls: ControlsStyleConfig,
  val settingsPage: SettingsPageStyleConfig,
  val statusUpdates: StatusUpdatesStyleConfig,
  val calls: CallsStyleConfig,
  val wallpaper: WallpaperConfig,
  val previewCardShape: ComponentShape = ComponentShape.ROUNDED,
)

data class EmojiStudioConfig(
  val previewStyleName: String = "Apple iOS 26 Visual Style",
  val showQuickReactions: Boolean = true,
  val recentEmojis: List<String> = listOf("💚", "✨", "🫧", "🤍", "🔥", "😂", "🥳", "🫶"),
)

data class WhatsAppThemeConfig(
  val id: String,
  val name: String,
  val description: String,
  val lightMode: ModeThemeConfig,
  val darkMode: ModeThemeConfig,
  val emojiStudio: EmojiStudioConfig = EmojiStudioConfig(),
  val sourcePresetId: String? = null,
  val updatedAt: Long = System.currentTimeMillis(),
) {
  fun modeConfig(isDark: Boolean): ModeThemeConfig = if (isDark) darkMode else lightMode

  fun updateMode(isDark: Boolean, transform: (ModeThemeConfig) -> ModeThemeConfig): WhatsAppThemeConfig =
    if (isDark) copy(darkMode = transform(darkMode), updatedAt = System.currentTimeMillis())
    else copy(lightMode = transform(lightMode), updatedAt = System.currentTimeMillis())
}

fun Long.toComposeColor(): Color = Color(this.toInt())

fun Long.toHexString(): String = String.format("#%08X", this.toInt())

fun String.parseHexColorOrNull(): Long? {
  val cleaned = trim().removePrefix("#")
  return when (cleaned.length) {
    6 -> cleaned.toLongOrNull(16)?.let { 0xFF000000L or it }
    8 -> cleaned.toLongOrNull(16)
    else -> null
  }
}
