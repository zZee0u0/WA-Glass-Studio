package com.example.themeengine

private object PureJson {
  fun parseObject(input: String): Map<String, Any?> {
    val parser = Parser(input)
    val value = parser.parseValue()
    parser.skipWhitespace()
    require(parser.isAtEnd()) { "Unexpected trailing characters at position ${parser.pos}." }
    @Suppress("UNCHECKED_CAST")
    return value as? Map<String, Any?> ?: throw IllegalArgumentException("Root JSON must be an object.")
  }

  fun stringifyObject(map: Map<String, Any?>, indent: Int = 2): String {
    val sb = StringBuilder()
    writeValue(sb, map, 0, indent)
    return sb.toString()
  }

  private fun writeValue(sb: StringBuilder, value: Any?, depth: Int, indent: Int) {
    when (value) {
      null -> sb.append("null")
      is Boolean -> sb.append(value.toString())
      is Number -> sb.append(value.toString())
      is String -> {
        sb.append('"')
        for (ch in value) {
          when (ch) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
          }
        }
        sb.append('"')
      }
      is Map<*, *> -> {
        if (value.isEmpty()) {
          sb.append("{}")
          return
        }
        sb.append("{\n")
        val entries = value.entries.toList()
        entries.forEachIndexed { idx, (k, v) ->
          repeat((depth + 1) * indent) { sb.append(' ') }
          writeValue(sb, k.toString(), depth + 1, indent)
          sb.append(": ")
          writeValue(sb, v, depth + 1, indent)
          if (idx < entries.lastIndex) sb.append(',')
          sb.append('\n')
        }
        repeat(depth * indent) { sb.append(' ') }
        sb.append('}')
      }
      is List<*> -> {
        if (value.isEmpty()) {
          sb.append("[]")
          return
        }
        sb.append("[\n")
        value.forEachIndexed { idx, item ->
          repeat((depth + 1) * indent) { sb.append(' ') }
          writeValue(sb, item, depth + 1, indent)
          if (idx < value.lastIndex) sb.append(',')
          sb.append('\n')
        }
        repeat(depth * indent) { sb.append(' ') }
        sb.append(']')
      }
      else -> writeValue(sb, value.toString(), depth, indent)
    }
  }

  private class Parser(private val s: String) {
    var pos = 0

    fun isAtEnd(): Boolean = pos >= s.length

    fun skipWhitespace() {
      while (pos < s.length && s[pos].isWhitespace()) pos++
    }

    fun parseValue(): Any? {
      skipWhitespace()
      require(pos < s.length) { "Unexpected end of JSON." }
      return when (s[pos]) {
        '{' -> parseObject()
        '[' -> parseArray()
        '"' -> parseString()
        't', 'f' -> parseBoolean()
        'n' -> parseNull()
        '-', in '0'..'9' -> parseNumber()
        else -> throw IllegalArgumentException("Unexpected token '${s[pos]}' at position $pos.")
      }
    }

    private fun parseObject(): Map<String, Any?> {
      pos++ // '{'
      skipWhitespace()
      val result = linkedMapOf<String, Any?>()
      if (pos < s.length && s[pos] == '}') {
        pos++
        return result
      }
      while (true) {
        skipWhitespace()
        require(pos < s.length && s[pos] == '"') { "Expected string key at position $pos." }
        val key = parseString()
        skipWhitespace()
        require(pos < s.length && s[pos] == ':') { "Expected ':' after key at position $pos." }
        pos++
        result[key] = parseValue()
        skipWhitespace()
        require(pos < s.length) { "Unterminated JSON object." }
        when (s[pos]) {
          ',' -> pos++
          '}' -> {
            pos++
            return result
          }
          else -> throw IllegalArgumentException("Expected ',' or '}' at position $pos.")
        }
      }
    }

    private fun parseArray(): List<Any?> {
      pos++ // '['
      skipWhitespace()
      val result = mutableListOf<Any?>()
      if (pos < s.length && s[pos] == ']') {
        pos++
        return result
      }
      while (true) {
        result.add(parseValue())
        skipWhitespace()
        require(pos < s.length) { "Unterminated JSON array." }
        when (s[pos]) {
          ',' -> pos++
          ']' -> {
            pos++
            return result
          }
          else -> throw IllegalArgumentException("Expected ',' or ']' at position $pos.")
        }
      }
    }

    private fun parseString(): String {
      pos++ // '"'
      val sb = StringBuilder()
      while (pos < s.length) {
        val ch = s[pos++]
        when (ch) {
          '"' -> return sb.toString()
          '\\' -> {
            require(pos < s.length) { "Unterminated escape sequence." }
            when (val esc = s[pos++]) {
              '"' -> sb.append('"')
              '\\' -> sb.append('\\')
              '/' -> sb.append('/')
              'b' -> sb.append('\b')
              'f' -> sb.append('\u000C')
              'n' -> sb.append('\n')
              'r' -> sb.append('\r')
              't' -> sb.append('\t')
              'u' -> {
                require(pos + 4 <= s.length) { "Invalid unicode escape." }
                val code = s.substring(pos, pos + 4).toInt(16)
                sb.append(code.toChar())
                pos += 4
              }
              else -> throw IllegalArgumentException("Invalid escape '\\$esc'.")
            }
          }
          else -> sb.append(ch)
        }
      }
      throw IllegalArgumentException("Unterminated string literal.")
    }

    private fun parseBoolean(): Boolean =
      if (s.startsWith("true", pos)) {
        pos += 4
        true
      } else if (s.startsWith("false", pos)) {
        pos += 5
        false
      } else {
        throw IllegalArgumentException("Invalid boolean at position $pos.")
      }

    private fun parseNull(): Any? {
      if (s.startsWith("null", pos)) {
        pos += 4
        return null
      }
      throw IllegalArgumentException("Invalid literal at position $pos.")
    }

    private fun parseNumber(): Number {
      val start = pos
      while (pos < s.length && s[pos] in "0123456789+-.eE") pos++
      val raw = s.substring(start, pos)
      return if ('.' in raw || 'e' in raw || 'E' in raw) {
        raw.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number '$raw'.")
      } else {
        raw.toLongOrNull() ?: throw IllegalArgumentException("Invalid integer '$raw'.")
      }
    }
  }
}

object ThemeJsonCodec {
  private const val SCHEMA_VERSION = 1

  fun encode(theme: WhatsAppThemeConfig): String {
    val root =
      linkedMapOf<String, Any?>(
        "schemaVersion" to SCHEMA_VERSION,
        "app" to "WA Glass Studio",
        "id" to theme.id,
        "name" to theme.name,
        "description" to theme.description,
      )
    theme.sourcePresetId?.let { root["sourcePresetId"] = it }
    root["updatedAt"] = theme.updatedAt
    root["lightMode"] = encodeMode(theme.lightMode)
    root["darkMode"] = encodeMode(theme.darkMode)
    root["emojiStudio"] =
      linkedMapOf(
        "previewStyleName" to theme.emojiStudio.previewStyleName,
        "showQuickReactions" to theme.emojiStudio.showQuickReactions,
        "recentEmojis" to theme.emojiStudio.recentEmojis,
      )
    return PureJson.stringifyObject(root, indent = 2)
  }

  fun decode(rawJson: String): Result<WhatsAppThemeConfig> {
    return runCatching {
      val trimmed = rawJson.trim()
      require(trimmed.isNotEmpty()) { "Theme JSON cannot be empty." }
      require(trimmed.length <= 250_000) { "Theme JSON exceeds safe import size limit." }
      val root = PureJson.parseObject(trimmed)
      val schemaVersion = (root["schemaVersion"] as? Number)?.toInt() ?: -1
      require(schemaVersion == SCHEMA_VERSION) {
        "Unsupported or missing schemaVersion (expected $SCHEMA_VERSION)."
      }
      val name = (root["name"] as? String)?.trim().orEmpty()
      require(name.isNotEmpty() && name.length <= 80) {
        "Theme name must be 1–80 characters."
      }
      val id = (root["id"] as? String)?.trim()?.ifEmpty { null } ?: "imported_${System.currentTimeMillis()}"
      val description = ((root["description"] as? String) ?: "Imported WhatsApp theme configuration").take(240)
      @Suppress("UNCHECKED_CAST")
      val lightObj = root["lightMode"] as? Map<String, Any?>
        ?: throw IllegalArgumentException("Missing required 'lightMode' object.")
      @Suppress("UNCHECKED_CAST")
      val darkObj = root["darkMode"] as? Map<String, Any?>
        ?: throw IllegalArgumentException("Missing required 'darkMode' object.")

      val fallback = ThemePresets.defaultTheme()
      val lightMode = decodeMode(lightObj, fallback.lightMode)
      val darkMode = decodeMode(darkObj, fallback.darkMode)
      @Suppress("UNCHECKED_CAST")
      val emojiObj = root["emojiStudio"] as? Map<String, Any?>
      val emojiStudio =
        if (emojiObj != null) {
          val recents =
            (emojiObj["recentEmojis"] as? List<*>)
              ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
              ?.take(24)
              .orEmpty()
          EmojiStudioConfig(
            previewStyleName =
              ((emojiObj["previewStyleName"] as? String) ?: fallback.emojiStudio.previewStyleName).take(60),
            showQuickReactions = (emojiObj["showQuickReactions"] as? Boolean) ?: true,
            recentEmojis = recents.ifEmpty { fallback.emojiStudio.recentEmojis },
          )
        } else {
          fallback.emojiStudio
        }

      WhatsAppThemeConfig(
        id = id,
        name = name,
        description = description,
        lightMode = lightMode,
        darkMode = darkMode,
        emojiStudio = emojiStudio,
        sourcePresetId = (root["sourcePresetId"] as? String)?.takeIf { it.isNotBlank() },
        updatedAt = (root["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
      )
    }
  }

  private fun encodeMode(m: ModeThemeConfig): Map<String, Any?> =
    linkedMapOf(
      "global" to
        linkedMapOf(
          "backgroundColor" to m.global.backgroundColor.toHexString(),
          "surfaceColor" to m.global.surfaceColor.toHexString(),
          "primaryTextColor" to m.global.primaryTextColor.toHexString(),
          "secondaryTextColor" to m.global.secondaryTextColor.toHexString(),
          "accentColor" to m.global.accentColor.toHexString(),
          "dividerColor" to m.global.dividerColor.toHexString(),
        ),
      "chatList" to
        linkedMapOf(
          "backgroundColor" to m.chatList.backgroundColor.toHexString(),
          "contactNameColor" to m.chatList.contactNameColor.toHexString(),
          "messagePreviewColor" to m.chatList.messagePreviewColor.toHexString(),
          "timestampColor" to m.chatList.timestampColor.toHexString(),
          "unreadBadgeColor" to m.chatList.unreadBadgeColor.toHexString(),
          "unreadBadgeTextColor" to m.chatList.unreadBadgeTextColor.toHexString(),
          "avatarSizeDp" to m.chatList.avatarSizeDp.toDouble(),
          "avatarShape" to m.chatList.avatarShape.name,
          "rowSpacingDp" to m.chatList.rowSpacingDp.toDouble(),
          "showDividers" to m.chatList.showDividers,
          "selectedChatBackgroundColor" to m.chatList.selectedChatBackgroundColor.toHexString(),
          "rowCardShape" to m.chatList.rowCardShape.name,
          "unreadBadgeShape" to m.chatList.unreadBadgeShape.name,
        ),
      "incomingBubble" to
        linkedMapOf(
          "backgroundColor" to m.incomingBubble.backgroundColor.toHexString(),
          "textColor" to m.incomingBubble.textColor.toHexString(),
          "timestampColor" to m.incomingBubble.timestampColor.toHexString(),
          "shape" to m.incomingBubble.shape.name,
          "borderColor" to m.incomingBubble.borderColor.toHexString(),
          "borderWidthDp" to m.incomingBubble.borderWidthDp.toDouble(),
          "shadowIntensity" to m.incomingBubble.shadowIntensity.toDouble(),
        ),
      "outgoingBubble" to
        linkedMapOf(
          "backgroundColor" to m.outgoingBubble.backgroundColor.toHexString(),
          "textColor" to m.outgoingBubble.textColor.toHexString(),
          "timestampColor" to m.outgoingBubble.timestampColor.toHexString(),
          "readReceiptColor" to m.outgoingBubble.readReceiptColor.toHexString(),
          "shape" to m.outgoingBubble.shape.name,
          "borderColor" to m.outgoingBubble.borderColor.toHexString(),
          "borderWidthDp" to m.outgoingBubble.borderWidthDp.toDouble(),
          "shadowIntensity" to m.outgoingBubble.shadowIntensity.toDouble(),
        ),
      "composer" to
        linkedMapOf(
          "backgroundColor" to m.composer.backgroundColor.toHexString(),
          "inputTextColor" to m.composer.inputTextColor.toHexString(),
          "placeholderColor" to m.composer.placeholderColor.toHexString(),
          "attachmentIconColor" to m.composer.attachmentIconColor.toHexString(),
          "cameraIconColor" to m.composer.cameraIconColor.toHexString(),
          "micIconColor" to m.composer.micIconColor.toHexString(),
          "shape" to m.composer.shape.name,
          "glass" to encodeGlass(m.composer.glass),
          "borderColor" to m.composer.borderColor.toHexString(),
          "borderWidthDp" to m.composer.borderWidthDp.toDouble(),
          "shadowIntensity" to m.composer.shadowIntensity.toDouble(),
        ),
      "navigation" to
        linkedMapOf(
          "backgroundColor" to m.navigation.backgroundColor.toHexString(),
          "glass" to encodeGlass(m.navigation.glass),
          "iconColor" to m.navigation.iconColor.toHexString(),
          "activeIconColor" to m.navigation.activeIconColor.toHexString(),
          "selectedIndicatorColor" to m.navigation.selectedIndicatorColor.toHexString(),
          "barShape" to m.navigation.barShape.name,
          "indicatorShape" to m.navigation.indicatorShape.name,
          "elevationDp" to m.navigation.elevationDp.toDouble(),
        ),
      "header" to
        linkedMapOf(
          "backgroundColor" to m.header.backgroundColor.toHexString(),
          "textColor" to m.header.textColor.toHexString(),
          "backIconColor" to m.header.backIconColor.toHexString(),
          "actionIconColor" to m.header.actionIconColor.toHexString(),
          "avatarShape" to m.header.avatarShape.name,
          "glass" to encodeGlass(m.header.glass),
          "shape" to m.header.shape.name,
        ),
      "controls" to
        linkedMapOf(
          "primaryButtonColor" to m.controls.primaryButtonColor.toHexString(),
          "primaryButtonTextColor" to m.controls.primaryButtonTextColor.toHexString(),
          "primaryButtonShape" to m.controls.primaryButtonShape.name,
          "secondaryButtonColor" to m.controls.secondaryButtonColor.toHexString(),
          "secondaryButtonTextColor" to m.controls.secondaryButtonTextColor.toHexString(),
          "secondaryButtonShape" to m.controls.secondaryButtonShape.name,
          "fabColor" to m.controls.fabColor.toHexString(),
          "fabIconColor" to m.controls.fabIconColor.toHexString(),
          "fabShape" to m.controls.fabShape.name,
          "iconButtonColor" to m.controls.iconButtonColor.toHexString(),
          "iconButtonShape" to m.controls.iconButtonShape.name,
          "toggleActiveColor" to m.controls.toggleActiveColor.toHexString(),
          "toggleTrackColor" to m.controls.toggleTrackColor.toHexString(),
          "toggleShape" to m.controls.toggleShape.name,
          "searchBackgroundColor" to m.controls.searchBackgroundColor.toHexString(),
          "searchTextColor" to m.controls.searchTextColor.toHexString(),
          "searchBarShape" to m.controls.searchBarShape.name,
          "selectionColor" to m.controls.selectionColor.toHexString(),
          "selectionControlShape" to m.controls.selectionControlShape.name,
        ),
      "settingsPage" to
        linkedMapOf(
          "backgroundColor" to m.settingsPage.backgroundColor.toHexString(),
          "sectionBackgroundColor" to m.settingsPage.sectionBackgroundColor.toHexString(),
          "rowBackgroundColor" to m.settingsPage.rowBackgroundColor.toHexString(),
          "iconColor" to m.settingsPage.iconColor.toHexString(),
          "titleColor" to m.settingsPage.titleColor.toHexString(),
          "descriptionColor" to m.settingsPage.descriptionColor.toHexString(),
          "dividerColor" to m.settingsPage.dividerColor.toHexString(),
          "profileCardBackgroundColor" to m.settingsPage.profileCardBackgroundColor.toHexString(),
          "sectionCornerRadiusDp" to m.settingsPage.sectionCornerRadiusDp.toDouble(),
          "sectionShape" to m.settingsPage.sectionShape.name,
          "profileCardShape" to m.settingsPage.profileCardShape.name,
        ),
      "statusUpdates" to
        linkedMapOf(
          "ringColor" to m.statusUpdates.ringColor.toHexString(),
          "viewedRingColor" to m.statusUpdates.viewedRingColor.toHexString(),
          "backgroundColor" to m.statusUpdates.backgroundColor.toHexString(),
          "channelCardBackgroundColor" to m.statusUpdates.channelCardBackgroundColor.toHexString(),
          "textColor" to m.statusUpdates.textColor.toHexString(),
          "iconColor" to m.statusUpdates.iconColor.toHexString(),
          "unreadIndicatorColor" to m.statusUpdates.unreadIndicatorColor.toHexString(),
          "ringShape" to m.statusUpdates.ringShape.name,
          "channelCardShape" to m.statusUpdates.channelCardShape.name,
        ),
      "calls" to
        linkedMapOf(
          "backgroundColor" to m.calls.backgroundColor.toHexString(),
          "incomingIconColor" to m.calls.incomingIconColor.toHexString(),
          "outgoingIconColor" to m.calls.outgoingIconColor.toHexString(),
          "missedIndicatorColor" to m.calls.missedIndicatorColor.toHexString(),
          "callButtonColor" to m.calls.callButtonColor.toHexString(),
          "callButtonIconColor" to m.calls.callButtonIconColor.toHexString(),
          "contactTextColor" to m.calls.contactTextColor.toHexString(),
          "videoControlColor" to m.calls.videoControlColor.toHexString(),
          "callButtonShape" to m.calls.callButtonShape.name,
          "rowShape" to m.calls.rowShape.name,
        ),
      "wallpaper" to
        linkedMapOf(
          "kind" to m.wallpaper.kind.name,
          "primaryColor" to m.wallpaper.primaryColor.toHexString(),
          "secondaryColor" to m.wallpaper.secondaryColor.toHexString(),
          "tertiaryColor" to m.wallpaper.tertiaryColor.toHexString(),
          "drawableKey" to m.wallpaper.drawableKey,
          "uploadedImageUri" to m.wallpaper.uploadedImageUri,
          "scale" to m.wallpaper.scale.toDouble(),
          "offsetX" to m.wallpaper.offsetX.toDouble(),
          "offsetY" to m.wallpaper.offsetY.toDouble(),
          "blurIntensity" to m.wallpaper.blurIntensity.toDouble(),
          "brightness" to m.wallpaper.brightness.toDouble(),
          "contrast" to m.wallpaper.contrast.toDouble(),
          "overlayOpacity" to m.wallpaper.overlayOpacity.toDouble(),
          "cropAspectLabel" to m.wallpaper.cropAspectLabel,
        ),
      "previewCardShape" to m.previewCardShape.name,
    )

  private fun encodeGlass(g: GlassMaterialConfig): Map<String, Any?> =
    linkedMapOf(
      "preset" to g.preset.name,
      "blurIntensity" to g.blurIntensity.toDouble(),
      "backgroundOpacity" to g.backgroundOpacity.toDouble(),
      "surfaceTintHex" to g.surfaceTintHex.toHexString(),
      "borderOpacity" to g.borderOpacity.toDouble(),
      "highlightIntensity" to g.highlightIntensity.toDouble(),
      "shadowIntensity" to g.shadowIntensity.toDouble(),
      "reflectionIntensity" to g.reflectionIntensity.toDouble(),
      "cornerRadiusDp" to g.cornerRadiusDp.toDouble(),
    )

  @Suppress("UNCHECKED_CAST")
  private fun Map<String, Any?>.obj(key: String): Map<String, Any?> =
    (this[key] as? Map<String, Any?>) ?: emptyMap()

  private fun Map<String, Any?>.optColor(key: String, fallback: Long): Long =
    (this[key] as? String)?.parseHexColorOrNull() ?: fallback

  private fun Map<String, Any?>.optFloat(key: String, fallback: Float, min: Float, max: Float): Float {
    val v = (this[key] as? Number)?.toFloat() ?: return fallback
    return if (v.isNaN() || v.isInfinite()) fallback else v.coerceIn(min, max)
  }

  private fun Map<String, Any?>.optBoolean(key: String, fallback: Boolean): Boolean =
    (this[key] as? Boolean) ?: fallback

  private fun Map<String, Any?>.optString(key: String, fallback: String): String =
    (this[key] as? String) ?: fallback

  private inline fun <reified T : Enum<T>> Map<String, Any?>.optEnum(key: String, fallback: T): T {
    val raw = this[key] as? String ?: return fallback
    return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
  }

  private fun decodeMode(obj: Map<String, Any?>, fb: ModeThemeConfig): ModeThemeConfig {
    val gObj = obj.obj("global")
    val clObj = obj.obj("chatList")
    val inObj = obj.obj("incomingBubble")
    val outObj = obj.obj("outgoingBubble")
    val compObj = obj.obj("composer")
    val navObj = obj.obj("navigation")
    val hdrObj = obj.obj("header")
    val ctrlObj = obj.obj("controls")
    val setObj = obj.obj("settingsPage")
    val stObj = obj.obj("statusUpdates")
    val callObj = obj.obj("calls")
    val wpObj = obj.obj("wallpaper")

    return ModeThemeConfig(
      global =
        GlobalAppearanceConfig(
          backgroundColor = gObj.optColor("backgroundColor", fb.global.backgroundColor),
          surfaceColor = gObj.optColor("surfaceColor", fb.global.surfaceColor),
          primaryTextColor = gObj.optColor("primaryTextColor", fb.global.primaryTextColor),
          secondaryTextColor = gObj.optColor("secondaryTextColor", fb.global.secondaryTextColor),
          accentColor = gObj.optColor("accentColor", fb.global.accentColor),
          dividerColor = gObj.optColor("dividerColor", fb.global.dividerColor),
        ),
      chatList =
        ChatListStyleConfig(
          backgroundColor = clObj.optColor("backgroundColor", fb.chatList.backgroundColor),
          contactNameColor = clObj.optColor("contactNameColor", fb.chatList.contactNameColor),
          messagePreviewColor = clObj.optColor("messagePreviewColor", fb.chatList.messagePreviewColor),
          timestampColor = clObj.optColor("timestampColor", fb.chatList.timestampColor),
          unreadBadgeColor = clObj.optColor("unreadBadgeColor", fb.chatList.unreadBadgeColor),
          unreadBadgeTextColor = clObj.optColor("unreadBadgeTextColor", fb.chatList.unreadBadgeTextColor),
          avatarSizeDp = clObj.optFloat("avatarSizeDp", fb.chatList.avatarSizeDp, 36f, 72f),
          avatarShape = clObj.optEnum("avatarShape", fb.chatList.avatarShape),
          rowSpacingDp = clObj.optFloat("rowSpacingDp", fb.chatList.rowSpacingDp, 0f, 24f),
          showDividers = clObj.optBoolean("showDividers", fb.chatList.showDividers),
          selectedChatBackgroundColor =
            clObj.optColor("selectedChatBackgroundColor", fb.chatList.selectedChatBackgroundColor),
          rowCardShape = clObj.optEnum("rowCardShape", fb.chatList.rowCardShape),
          unreadBadgeShape = clObj.optEnum("unreadBadgeShape", fb.chatList.unreadBadgeShape),
        ),
      incomingBubble =
        IncomingBubbleConfig(
          backgroundColor = inObj.optColor("backgroundColor", fb.incomingBubble.backgroundColor),
          textColor = inObj.optColor("textColor", fb.incomingBubble.textColor),
          timestampColor = inObj.optColor("timestampColor", fb.incomingBubble.timestampColor),
          shape = inObj.optEnum("shape", fb.incomingBubble.shape),
          borderColor = inObj.optColor("borderColor", fb.incomingBubble.borderColor),
          borderWidthDp = inObj.optFloat("borderWidthDp", fb.incomingBubble.borderWidthDp, 0f, 4f),
          shadowIntensity = inObj.optFloat("shadowIntensity", fb.incomingBubble.shadowIntensity, 0f, 1f),
        ),
      outgoingBubble =
        OutgoingBubbleConfig(
          backgroundColor = outObj.optColor("backgroundColor", fb.outgoingBubble.backgroundColor),
          textColor = outObj.optColor("textColor", fb.outgoingBubble.textColor),
          timestampColor = outObj.optColor("timestampColor", fb.outgoingBubble.timestampColor),
          readReceiptColor = outObj.optColor("readReceiptColor", fb.outgoingBubble.readReceiptColor),
          shape = outObj.optEnum("shape", fb.outgoingBubble.shape),
          borderColor = outObj.optColor("borderColor", fb.outgoingBubble.borderColor),
          borderWidthDp = outObj.optFloat("borderWidthDp", fb.outgoingBubble.borderWidthDp, 0f, 4f),
          shadowIntensity = outObj.optFloat("shadowIntensity", fb.outgoingBubble.shadowIntensity, 0f, 1f),
        ),
      composer =
        ChatComposerConfig(
          backgroundColor = compObj.optColor("backgroundColor", fb.composer.backgroundColor),
          inputTextColor = compObj.optColor("inputTextColor", fb.composer.inputTextColor),
          placeholderColor = compObj.optColor("placeholderColor", fb.composer.placeholderColor),
          attachmentIconColor = compObj.optColor("attachmentIconColor", fb.composer.attachmentIconColor),
          cameraIconColor = compObj.optColor("cameraIconColor", fb.composer.cameraIconColor),
          micIconColor = compObj.optColor("micIconColor", fb.composer.micIconColor),
          shape = compObj.optEnum("shape", fb.composer.shape),
          glass = decodeGlass(compObj.obj("glass"), fb.composer.glass),
          borderColor = compObj.optColor("borderColor", fb.composer.borderColor),
          borderWidthDp = compObj.optFloat("borderWidthDp", fb.composer.borderWidthDp, 0f, 4f),
          shadowIntensity = compObj.optFloat("shadowIntensity", fb.composer.shadowIntensity, 0f, 1f),
        ),
      navigation =
        NavigationStyleConfig(
          backgroundColor = navObj.optColor("backgroundColor", fb.navigation.backgroundColor),
          glass = decodeGlass(navObj.obj("glass"), fb.navigation.glass),
          iconColor = navObj.optColor("iconColor", fb.navigation.iconColor),
          activeIconColor = navObj.optColor("activeIconColor", fb.navigation.activeIconColor),
          selectedIndicatorColor =
            navObj.optColor("selectedIndicatorColor", fb.navigation.selectedIndicatorColor),
          barShape = navObj.optEnum("barShape", fb.navigation.barShape),
          indicatorShape = navObj.optEnum("indicatorShape", fb.navigation.indicatorShape),
          elevationDp = navObj.optFloat("elevationDp", fb.navigation.elevationDp, 0f, 32f),
        ),
      header =
        HeaderStyleConfig(
          backgroundColor = hdrObj.optColor("backgroundColor", fb.header.backgroundColor),
          textColor = hdrObj.optColor("textColor", fb.header.textColor),
          backIconColor = hdrObj.optColor("backIconColor", fb.header.backIconColor),
          actionIconColor = hdrObj.optColor("actionIconColor", fb.header.actionIconColor),
          avatarShape = hdrObj.optEnum("avatarShape", fb.header.avatarShape),
          glass = decodeGlass(hdrObj.obj("glass"), fb.header.glass),
          shape = hdrObj.optEnum("shape", fb.header.shape),
        ),
      controls =
        ControlsStyleConfig(
          primaryButtonColor = ctrlObj.optColor("primaryButtonColor", fb.controls.primaryButtonColor),
          primaryButtonTextColor =
            ctrlObj.optColor("primaryButtonTextColor", fb.controls.primaryButtonTextColor),
          primaryButtonShape = ctrlObj.optEnum("primaryButtonShape", fb.controls.primaryButtonShape),
          secondaryButtonColor = ctrlObj.optColor("secondaryButtonColor", fb.controls.secondaryButtonColor),
          secondaryButtonTextColor =
            ctrlObj.optColor("secondaryButtonTextColor", fb.controls.secondaryButtonTextColor),
          secondaryButtonShape = ctrlObj.optEnum("secondaryButtonShape", fb.controls.secondaryButtonShape),
          fabColor = ctrlObj.optColor("fabColor", fb.controls.fabColor),
          fabIconColor = ctrlObj.optColor("fabIconColor", fb.controls.fabIconColor),
          fabShape = ctrlObj.optEnum("fabShape", fb.controls.fabShape),
          iconButtonColor = ctrlObj.optColor("iconButtonColor", fb.controls.iconButtonColor),
          iconButtonShape = ctrlObj.optEnum("iconButtonShape", fb.controls.iconButtonShape),
          toggleActiveColor = ctrlObj.optColor("toggleActiveColor", fb.controls.toggleActiveColor),
          toggleTrackColor = ctrlObj.optColor("toggleTrackColor", fb.controls.toggleTrackColor),
          toggleShape = ctrlObj.optEnum("toggleShape", fb.controls.toggleShape),
          searchBackgroundColor = ctrlObj.optColor("searchBackgroundColor", fb.controls.searchBackgroundColor),
          searchTextColor = ctrlObj.optColor("searchTextColor", fb.controls.searchTextColor),
          searchBarShape = ctrlObj.optEnum("searchBarShape", fb.controls.searchBarShape),
          selectionColor = ctrlObj.optColor("selectionColor", fb.controls.selectionColor),
          selectionControlShape =
            ctrlObj.optEnum("selectionControlShape", fb.controls.selectionControlShape),
        ),
      settingsPage =
        SettingsPageStyleConfig(
          backgroundColor = setObj.optColor("backgroundColor", fb.settingsPage.backgroundColor),
          sectionBackgroundColor =
            setObj.optColor("sectionBackgroundColor", fb.settingsPage.sectionBackgroundColor),
          rowBackgroundColor = setObj.optColor("rowBackgroundColor", fb.settingsPage.rowBackgroundColor),
          iconColor = setObj.optColor("iconColor", fb.settingsPage.iconColor),
          titleColor = setObj.optColor("titleColor", fb.settingsPage.titleColor),
          descriptionColor = setObj.optColor("descriptionColor", fb.settingsPage.descriptionColor),
          dividerColor = setObj.optColor("dividerColor", fb.settingsPage.dividerColor),
          profileCardBackgroundColor =
            setObj.optColor("profileCardBackgroundColor", fb.settingsPage.profileCardBackgroundColor),
          sectionCornerRadiusDp =
            setObj.optFloat("sectionCornerRadiusDp", fb.settingsPage.sectionCornerRadiusDp, 0f, 36f),
          sectionShape = setObj.optEnum("sectionShape", fb.settingsPage.sectionShape),
          profileCardShape = setObj.optEnum("profileCardShape", fb.settingsPage.profileCardShape),
        ),
      statusUpdates =
        StatusUpdatesStyleConfig(
          ringColor = stObj.optColor("ringColor", fb.statusUpdates.ringColor),
          viewedRingColor = stObj.optColor("viewedRingColor", fb.statusUpdates.viewedRingColor),
          backgroundColor = stObj.optColor("backgroundColor", fb.statusUpdates.backgroundColor),
          channelCardBackgroundColor =
            stObj.optColor("channelCardBackgroundColor", fb.statusUpdates.channelCardBackgroundColor),
          textColor = stObj.optColor("textColor", fb.statusUpdates.textColor),
          iconColor = stObj.optColor("iconColor", fb.statusUpdates.iconColor),
          unreadIndicatorColor =
            stObj.optColor("unreadIndicatorColor", fb.statusUpdates.unreadIndicatorColor),
          ringShape = stObj.optEnum("ringShape", fb.statusUpdates.ringShape),
          channelCardShape = stObj.optEnum("channelCardShape", fb.statusUpdates.channelCardShape),
        ),
      calls =
        CallsStyleConfig(
          backgroundColor = callObj.optColor("backgroundColor", fb.calls.backgroundColor),
          incomingIconColor = callObj.optColor("incomingIconColor", fb.calls.incomingIconColor),
          outgoingIconColor = callObj.optColor("outgoingIconColor", fb.calls.outgoingIconColor),
          missedIndicatorColor = callObj.optColor("missedIndicatorColor", fb.calls.missedIndicatorColor),
          callButtonColor = callObj.optColor("callButtonColor", fb.calls.callButtonColor),
          callButtonIconColor = callObj.optColor("callButtonIconColor", fb.calls.callButtonIconColor),
          contactTextColor = callObj.optColor("contactTextColor", fb.calls.contactTextColor),
          videoControlColor = callObj.optColor("videoControlColor", fb.calls.videoControlColor),
          callButtonShape = callObj.optEnum("callButtonShape", fb.calls.callButtonShape),
          rowShape = callObj.optEnum("rowShape", fb.calls.rowShape),
        ),
      wallpaper =
        WallpaperConfig(
          kind = wpObj.optEnum("kind", fb.wallpaper.kind),
          primaryColor = wpObj.optColor("primaryColor", fb.wallpaper.primaryColor),
          secondaryColor = wpObj.optColor("secondaryColor", fb.wallpaper.secondaryColor),
          tertiaryColor = wpObj.optColor("tertiaryColor", fb.wallpaper.tertiaryColor),
          drawableKey = wpObj.optString("drawableKey", fb.wallpaper.drawableKey).take(40),
          uploadedImageUri =
            (wpObj["uploadedImageUri"] as? String)?.takeIf { it.isNotBlank() && it.length < 512 },
          scale = wpObj.optFloat("scale", fb.wallpaper.scale, 0.5f, 3.0f),
          offsetX = wpObj.optFloat("offsetX", fb.wallpaper.offsetX, -1f, 1f),
          offsetY = wpObj.optFloat("offsetY", fb.wallpaper.offsetY, -1f, 1f),
          blurIntensity = wpObj.optFloat("blurIntensity", fb.wallpaper.blurIntensity, 0f, 1f),
          brightness = wpObj.optFloat("brightness", fb.wallpaper.brightness, 0.4f, 1.6f),
          contrast = wpObj.optFloat("contrast", fb.wallpaper.contrast, 0.5f, 1.6f),
          overlayOpacity = wpObj.optFloat("overlayOpacity", fb.wallpaper.overlayOpacity, 0f, 0.85f),
          cropAspectLabel = wpObj.optString("cropAspectLabel", fb.wallpaper.cropAspectLabel).take(32),
        ),
      previewCardShape = obj.optEnum("previewCardShape", fb.previewCardShape),
    )
  }

  private fun decodeGlass(obj: Map<String, Any?>, fb: GlassMaterialConfig): GlassMaterialConfig {
    if (obj.isEmpty()) return fb
    return GlassMaterialConfig(
      preset = obj.optEnum("preset", fb.preset),
      blurIntensity = obj.optFloat("blurIntensity", fb.blurIntensity, 0f, 1f),
      backgroundOpacity = obj.optFloat("backgroundOpacity", fb.backgroundOpacity, 0.05f, 0.96f),
      surfaceTintHex = obj.optColor("surfaceTintHex", fb.surfaceTintHex),
      borderOpacity = obj.optFloat("borderOpacity", fb.borderOpacity, 0f, 1f),
      highlightIntensity = obj.optFloat("highlightIntensity", fb.highlightIntensity, 0f, 1f),
      shadowIntensity = obj.optFloat("shadowIntensity", fb.shadowIntensity, 0f, 1f),
      reflectionIntensity = obj.optFloat("reflectionIntensity", fb.reflectionIntensity, 0f, 1f),
      cornerRadiusDp = obj.optFloat("cornerRadiusDp", fb.cornerRadiusDp, 0f, 36f),
    )
  }
}
