package com.example.themeengine

object ThemePresets {

  val allPresets: List<WhatsAppThemeConfig> by lazy {
    listOf(
      ios26ClassicGlass(),
      softFrostedGlass(),
      clearLiquidGlass(),
      minimalWhiteIos(),
      deepDarkGlass(),
      emeraldGlass(),
      silverMist(),
    )
  }

  fun defaultTheme(): WhatsAppThemeConfig = ios26ClassicGlass()

  fun findById(id: String): WhatsAppThemeConfig? = allPresets.find { it.id == id }

  fun applyGlassPreset(current: GlassMaterialConfig, preset: GlassPreset, isDark: Boolean): GlassMaterialConfig =
    when (preset) {
      GlassPreset.CLEAR_GLASS ->
        current.copy(
          preset = preset,
          blurIntensity = 0.25f,
          backgroundOpacity = if (isDark) 0.38f else 0.45f,
          surfaceTintHex = if (isDark) 0xFF1A2421L else 0xFFFFFFFFL,
          borderOpacity = 0.55f,
          highlightIntensity = 0.72f,
          shadowIntensity = 0.16f,
          reflectionIntensity = 0.65f,
        )
      GlassPreset.FROSTED_GLASS ->
        current.copy(
          preset = preset,
          blurIntensity = 0.80f,
          backgroundOpacity = if (isDark) 0.68f else 0.78f,
          surfaceTintHex = if (isDark) 0xFF1F2724L else 0xFFF7FBF8L,
          borderOpacity = 0.36f,
          highlightIntensity = 0.48f,
          shadowIntensity = 0.22f,
          reflectionIntensity = 0.38f,
        )
      GlassPreset.SOFT_GLASS ->
        current.copy(
          preset = preset,
          blurIntensity = 0.58f,
          backgroundOpacity = if (isDark) 0.58f else 0.66f,
          surfaceTintHex = if (isDark) 0xFF202A26L else 0xFFF2F7F4L,
          borderOpacity = 0.25f,
          highlightIntensity = 0.35f,
          shadowIntensity = 0.14f,
          reflectionIntensity = 0.26f,
        )
      GlassPreset.TINTED_GLASS ->
        current.copy(
          preset = preset,
          blurIntensity = 0.65f,
          backgroundOpacity = if (isDark) 0.64f else 0.70f,
          surfaceTintHex = if (isDark) 0xFF0E3A2CL else 0xFFDFF7EAL,
          borderOpacity = 0.42f,
          highlightIntensity = 0.52f,
          shadowIntensity = 0.24f,
          reflectionIntensity = 0.42f,
        )
      GlassPreset.DARK_GLASS ->
        current.copy(
          preset = preset,
          blurIntensity = 0.74f,
          backgroundOpacity = 0.82f,
          surfaceTintHex = 0xFF111816L,
          borderOpacity = 0.28f,
          highlightIntensity = 0.32f,
          shadowIntensity = 0.36f,
          reflectionIntensity = 0.30f,
        )
    }

  private fun baseLightMode(
    accent: Long = 0xFF1FAF62L,
    bg: Long = 0xFFFBF9F5L,
    surface: Long = 0xFFF2F3F5L,
    inBubble: Long = 0xFFEFEFF2L,
    outBubble: Long = 0xFFD9FDD3L,
    glassPreset: GlassPreset = GlassPreset.FROSTED_GLASS,
    glassOpacity: Float = 0.78f,
    blur: Float = 0.72f,
    wallpaperKind: WallpaperKind = WallpaperKind.GLASS,
    wp1: Long = 0xFFEBF5EFL,
    wp2: Long = 0xFFD4EFE0L,
    wp3: Long = 0xFFF9FBF9L,
    drawableKey: String = "liquid_emerald",
  ): ModeThemeConfig {
    val navGlass =
      GlassMaterialConfig(
        preset = glassPreset,
        blurIntensity = blur,
        backgroundOpacity = glassOpacity,
        surfaceTintHex = 0xFFFFFFFFL,
        borderOpacity = 0.42f,
        highlightIntensity = 0.54f,
        shadowIntensity = 0.20f,
        reflectionIntensity = 0.40f,
        cornerRadiusDp = 28f,
      )
    val headerGlass =
      navGlass.copy(
        backgroundOpacity = (glassOpacity + 0.08f).coerceAtMost(0.92f),
        cornerRadiusDp = 0f,
        shadowIntensity = 0.12f,
      )
    val composerGlass = navGlass.copy(cornerRadiusDp = 26f, backgroundOpacity = glassOpacity)

    return ModeThemeConfig(
      global =
        GlobalAppearanceConfig(
          backgroundColor = bg,
          surfaceColor = surface,
          primaryTextColor = 0xFF111814L,
          secondaryTextColor = 0xFF68736CL,
          accentColor = accent,
          dividerColor = 0x1A111814L,
        ),
      chatList =
        ChatListStyleConfig(
          backgroundColor = bg,
          contactNameColor = 0xFF111814L,
          messagePreviewColor = 0xFF636E68L,
          timestampColor = 0xFF7B857FL,
          unreadBadgeColor = accent,
          unreadBadgeTextColor = 0xFFFFFFFFL,
          avatarSizeDp = 52f,
          avatarShape = ComponentShape.CIRCULAR,
          rowSpacingDp = 6f,
          showDividers = true,
          selectedChatBackgroundColor = 0x1F1FAF62L,
          rowCardShape = ComponentShape.ROUNDED,
          unreadBadgeShape = ComponentShape.PILL,
        ),
      incomingBubble =
        IncomingBubbleConfig(
          backgroundColor = inBubble,
          textColor = 0xFF141B17L,
          timestampColor = 0xFF6E7872L,
          shape = ComponentShape.ROUNDED,
          borderColor = 0x26FFFFFFL,
          borderWidthDp = 0.8f,
          shadowIntensity = 0.12f,
        ),
      outgoingBubble =
        OutgoingBubbleConfig(
          backgroundColor = outBubble,
          textColor = 0xFF0E1D13L,
          timestampColor = 0xFF4F6957L,
          readReceiptColor = 0xFF2896F3L,
          shape = ComponentShape.ROUNDED,
          borderColor = 0x33FFFFFFL,
          borderWidthDp = 0.8f,
          shadowIntensity = 0.15f,
        ),
      composer =
        ChatComposerConfig(
          backgroundColor = 0xFFFFFFFFL,
          inputTextColor = 0xFF111814L,
          placeholderColor = 0xFF7B8780L,
          attachmentIconColor = accent,
          cameraIconColor = 0xFF3A453EL,
          micIconColor = accent,
          shape = ComponentShape.PILL,
          glass = composerGlass,
          borderColor = 0x45FFFFFFL,
          borderWidthDp = 1.0f,
          shadowIntensity = 0.18f,
        ),
      navigation =
        NavigationStyleConfig(
          backgroundColor = 0xFFFFFFFFL,
          glass = navGlass,
          iconColor = 0xFF5D6962L,
          activeIconColor = accent,
          selectedIndicatorColor = 0x221FAF62L,
          barShape = ComponentShape.PILL,
          indicatorShape = ComponentShape.PILL,
          elevationDp = 14f,
        ),
      header =
        HeaderStyleConfig(
          backgroundColor = 0xFFFDFCF9L,
          textColor = 0xFF111814L,
          backIconColor = accent,
          actionIconColor = 0xFF243129L,
          avatarShape = ComponentShape.CIRCULAR,
          glass = headerGlass,
          shape = ComponentShape.SQUARE,
        ),
      controls =
        ControlsStyleConfig(
          primaryButtonColor = accent,
          primaryButtonTextColor = 0xFFFFFFFFL,
          primaryButtonShape = ComponentShape.PILL,
          secondaryButtonColor = 0xFFE6EFE9L,
          secondaryButtonTextColor = 0xFF134D30L,
          secondaryButtonShape = ComponentShape.ROUNDED,
          fabColor = accent,
          fabIconColor = 0xFFFFFFFFL,
          fabShape = ComponentShape.CIRCULAR,
          iconButtonColor = 0xFFE9EEEBL,
          iconButtonShape = ComponentShape.CIRCULAR,
          toggleActiveColor = accent,
          toggleTrackColor = 0xFFD0D8D3L,
          toggleShape = ComponentShape.PILL,
          searchBackgroundColor = 0xFFEAECEFL,
          searchTextColor = 0xFF5C6660L,
          searchBarShape = ComponentShape.PILL,
          selectionColor = accent,
          selectionControlShape = ComponentShape.SOFT_ROUNDED,
        ),
      settingsPage =
        SettingsPageStyleConfig(
          backgroundColor = surface,
          sectionBackgroundColor = 0xFFFFFFFFL,
          rowBackgroundColor = 0xFFFFFFFFL,
          iconColor = accent,
          titleColor = 0xFF111814L,
          descriptionColor = 0xFF6B756FL,
          dividerColor = 0x14000000L,
          profileCardBackgroundColor = 0xFFFFFFFFL,
          sectionCornerRadiusDp = 18f,
          sectionShape = ComponentShape.ROUNDED,
          profileCardShape = ComponentShape.ROUNDED,
        ),
      statusUpdates =
        StatusUpdatesStyleConfig(
          ringColor = accent,
          viewedRingColor = 0xFFB8C2BCL,
          backgroundColor = bg,
          channelCardBackgroundColor = 0xFFFFFFFFL,
          textColor = 0xFF111814L,
          iconColor = accent,
          unreadIndicatorColor = accent,
          ringShape = ComponentShape.CIRCULAR,
          channelCardShape = ComponentShape.ROUNDED,
        ),
      calls =
        CallsStyleConfig(
          backgroundColor = bg,
          incomingIconColor = accent,
          outgoingIconColor = 0xFF337EF5L,
          missedIndicatorColor = 0xFFE53935L,
          callButtonColor = 0xFFE5F6ECL,
          callButtonIconColor = accent,
          contactTextColor = 0xFF111814L,
          videoControlColor = accent,
          callButtonShape = ComponentShape.CIRCULAR,
          rowShape = ComponentShape.SOFT_ROUNDED,
        ),
      wallpaper =
        WallpaperConfig(
          kind = wallpaperKind,
          primaryColor = wp1,
          secondaryColor = wp2,
          tertiaryColor = wp3,
          drawableKey = drawableKey,
          overlayOpacity = 0.14f,
        ),
      previewCardShape = ComponentShape.ROUNDED,
    )
  }

  private fun baseDarkMode(
    accent: Long = 0xFF25D366L,
    bg: Long = 0xFF0E1311L,
    surface: Long = 0xFF171E1BL,
    inBubble: Long = 0xFF1F2724L,
    outBubble: Long = 0xFF0A4D38L,
    glassPreset: GlassPreset = GlassPreset.DARK_GLASS,
    glassOpacity: Float = 0.72f,
    blur: Float = 0.74f,
    wallpaperKind: WallpaperKind = WallpaperKind.GLASS,
    wp1: Long = 0xFF0A1411L,
    wp2: Long = 0xFF102A22L,
    wp3: Long = 0xFF0E1821L,
    drawableKey: String = "obsidian_prism",
  ): ModeThemeConfig {
    val navGlass =
      GlassMaterialConfig(
        preset = glassPreset,
        blurIntensity = blur,
        backgroundOpacity = glassOpacity,
        surfaceTintHex = 0xFF151C19L,
        borderOpacity = 0.24f,
        highlightIntensity = 0.34f,
        shadowIntensity = 0.36f,
        reflectionIntensity = 0.28f,
        cornerRadiusDp = 28f,
      )
    val headerGlass =
      navGlass.copy(
        backgroundOpacity = (glassOpacity + 0.08f).coerceAtMost(0.92f),
        cornerRadiusDp = 0f,
        shadowIntensity = 0.22f,
      )
    val composerGlass = navGlass.copy(cornerRadiusDp = 26f)

    return ModeThemeConfig(
      global =
        GlobalAppearanceConfig(
          backgroundColor = bg,
          surfaceColor = surface,
          primaryTextColor = 0xFFF3F7F4L,
          secondaryTextColor = 0xFF98A69EL,
          accentColor = accent,
          dividerColor = 0x1FFFFFFFL,
        ),
      chatList =
        ChatListStyleConfig(
          backgroundColor = bg,
          contactNameColor = 0xFFF3F7F4L,
          messagePreviewColor = 0xFFA2AFA8L,
          timestampColor = 0xFF83918AL,
          unreadBadgeColor = accent,
          unreadBadgeTextColor = 0xFF052214L,
          avatarSizeDp = 52f,
          avatarShape = ComponentShape.CIRCULAR,
          rowSpacingDp = 6f,
          showDividers = true,
          selectedChatBackgroundColor = 0x2625D366L,
          rowCardShape = ComponentShape.ROUNDED,
          unreadBadgeShape = ComponentShape.PILL,
        ),
      incomingBubble =
        IncomingBubbleConfig(
          backgroundColor = inBubble,
          textColor = 0xFFF1F5F2L,
          timestampColor = 0xFF96A39CL,
          shape = ComponentShape.ROUNDED,
          borderColor = 0x1FFFFFFFL,
          borderWidthDp = 0.8f,
          shadowIntensity = 0.24f,
        ),
      outgoingBubble =
        OutgoingBubbleConfig(
          backgroundColor = outBubble,
          textColor = 0xFFF3FBF6L,
          timestampColor = 0xFFA7CBBAL,
          readReceiptColor = 0xFF53BDEBL,
          shape = ComponentShape.ROUNDED,
          borderColor = 0x26FFFFFFL,
          borderWidthDp = 0.8f,
          shadowIntensity = 0.26f,
        ),
      composer =
        ChatComposerConfig(
          backgroundColor = 0xFF1A221FL,
          inputTextColor = 0xFFF3F7F4L,
          placeholderColor = 0xFF88968EL,
          attachmentIconColor = accent,
          cameraIconColor = 0xFFC5D0CAL,
          micIconColor = accent,
          shape = ComponentShape.PILL,
          glass = composerGlass,
          borderColor = 0x29FFFFFFL,
          borderWidthDp = 1.0f,
          shadowIntensity = 0.30f,
        ),
      navigation =
        NavigationStyleConfig(
          backgroundColor = 0xFF141B18L,
          glass = navGlass,
          iconColor = 0xFF96A49CL,
          activeIconColor = accent,
          selectedIndicatorColor = 0x2825D366L,
          barShape = ComponentShape.PILL,
          indicatorShape = ComponentShape.PILL,
          elevationDp = 16f,
        ),
      header =
        HeaderStyleConfig(
          backgroundColor = 0xFF111815L,
          textColor = 0xFFF3F7F4L,
          backIconColor = accent,
          actionIconColor = 0xFFD9E3DDL,
          avatarShape = ComponentShape.CIRCULAR,
          glass = headerGlass,
          shape = ComponentShape.SQUARE,
        ),
      controls =
        ControlsStyleConfig(
          primaryButtonColor = accent,
          primaryButtonTextColor = 0xFF052214L,
          primaryButtonShape = ComponentShape.PILL,
          secondaryButtonColor = 0xFF1E2B25L,
          secondaryButtonTextColor = 0xFFA6EBC2L,
          secondaryButtonShape = ComponentShape.ROUNDED,
          fabColor = accent,
          fabIconColor = 0xFF052214L,
          fabShape = ComponentShape.CIRCULAR,
          iconButtonColor = 0xFF202925L,
          iconButtonShape = ComponentShape.CIRCULAR,
          toggleActiveColor = accent,
          toggleTrackColor = 0xFF313D37L,
          toggleShape = ComponentShape.PILL,
          searchBackgroundColor = 0xFF1D2522L,
          searchTextColor = 0xFF93A199L,
          searchBarShape = ComponentShape.PILL,
          selectionColor = accent,
          selectionControlShape = ComponentShape.SOFT_ROUNDED,
        ),
      settingsPage =
        SettingsPageStyleConfig(
          backgroundColor = bg,
          sectionBackgroundColor = surface,
          rowBackgroundColor = surface,
          iconColor = accent,
          titleColor = 0xFFF3F7F4L,
          descriptionColor = 0xFF95A39BL,
          dividerColor = 0x1AFFFFFFL,
          profileCardBackgroundColor = surface,
          sectionCornerRadiusDp = 18f,
          sectionShape = ComponentShape.ROUNDED,
          profileCardShape = ComponentShape.ROUNDED,
        ),
      statusUpdates =
        StatusUpdatesStyleConfig(
          ringColor = accent,
          viewedRingColor = 0xFF4A5650L,
          backgroundColor = bg,
          channelCardBackgroundColor = surface,
          textColor = 0xFFF3F7F4L,
          iconColor = accent,
          unreadIndicatorColor = accent,
          ringShape = ComponentShape.CIRCULAR,
          channelCardShape = ComponentShape.ROUNDED,
        ),
      calls =
        CallsStyleConfig(
          backgroundColor = bg,
          incomingIconColor = accent,
          outgoingIconColor = 0xFF5FA8FFL,
          missedIndicatorColor = 0xFFFF6B6BL,
          callButtonColor = 0xFF183629L,
          callButtonIconColor = accent,
          contactTextColor = 0xFFF3F7F4L,
          videoControlColor = accent,
          callButtonShape = ComponentShape.CIRCULAR,
          rowShape = ComponentShape.SOFT_ROUNDED,
        ),
      wallpaper =
        WallpaperConfig(
          kind = wallpaperKind,
          primaryColor = wp1,
          secondaryColor = wp2,
          tertiaryColor = wp3,
          drawableKey = drawableKey,
          overlayOpacity = 0.16f,
        ),
      previewCardShape = ComponentShape.ROUNDED,
    )
  }

  fun ios26ClassicGlass(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "ios_26_classic_glass",
      name = "iOS 26 Classic Glass",
      description = "Signature translucent floating glass bars paired with authentic WhatsApp emerald.",
      lightMode = baseLightMode(),
      darkMode = baseDarkMode(),
      sourcePresetId = "ios_26_classic_glass",
    )

  fun softFrostedGlass(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "soft_frosted_glass",
      name = "Soft Frosted Glass",
      description = "Velvety high-blur frosted surfaces with gentle mint and warm alabaster tones.",
      lightMode =
        baseLightMode(
          accent = 0xFF16A364L,
          bg = 0xFFF7F8F6L,
          surface = 0xFFECEFECL,
          inBubble = 0xFFFFFFFFL,
          outBubble = 0xFFD3F7E1L,
          glassPreset = GlassPreset.SOFT_GLASS,
          glassOpacity = 0.84f,
          blur = 0.88f,
          wallpaperKind = WallpaperKind.GRADIENT,
          wp1 = 0xFFF3F8F5L,
          wp2 = 0xFFD9EFE3L,
          wp3 = 0xFFEAF2F6L,
        ),
      darkMode =
        baseDarkMode(
          accent = 0xFF34D399L,
          bg = 0xFF111615L,
          surface = 0xFF1B2321L,
          inBubble = 0xFF242D2AL,
          outBubble = 0xFF114D3CL,
          glassPreset = GlassPreset.SOFT_GLASS,
          glassOpacity = 0.78f,
          blur = 0.88f,
          wallpaperKind = WallpaperKind.GRADIENT,
          wp1 = 0xFF101816L,
          wp2 = 0xFF162C25L,
          wp3 = 0xFF18222CL,
        ),
      sourcePresetId = "soft_frosted_glass",
    )

  fun clearLiquidGlass(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "clear_liquid_glass",
      name = "Clear Liquid Glass",
      description = "Ultra-luminous crystal refraction with crisp specular borders and airy depth.",
      lightMode =
        baseLightMode(
          accent = 0xFF00B462L,
          bg = 0xFFF9FBFFL,
          surface = 0xFFEEF3F9L,
          inBubble = 0xFFF3F7FCL,
          outBubble = 0xFFCFFCE1L,
          glassPreset = GlassPreset.CLEAR_GLASS,
          glassOpacity = 0.52f,
          blur = 0.42f,
          wallpaperKind = WallpaperKind.ABSTRACT,
          wp1 = 0xFFEAF7FFL,
          wp2 = 0xFFD9F7E9L,
          wp3 = 0xFFF4FAFFL,
        ),
      darkMode =
        baseDarkMode(
          accent = 0xFF2EE58AL,
          bg = 0xFF090D10L,
          surface = 0xFF141B20L,
          inBubble = 0xFF1B242AL,
          outBubble = 0xFF0B4938L,
          glassPreset = GlassPreset.CLEAR_GLASS,
          glassOpacity = 0.46f,
          blur = 0.45f,
          wallpaperKind = WallpaperKind.ABSTRACT,
          wp1 = 0xFF080E14L,
          wp2 = 0xFF0D2B27L,
          wp3 = 0xFF112233L,
        ),
      sourcePresetId = "clear_liquid_glass",
    )

  fun minimalWhiteIos(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "minimal_white_ios",
      name = "Minimal White iOS",
      description = "Editorial monochrome iPhone clarity with precision hairline dividers and crisp green.",
      lightMode =
        baseLightMode(
          accent = 0xFF189D58L,
          bg = 0xFFFFFFFFL,
          surface = 0xFFF5F5F7L,
          inBubble = 0xFFF1F2F4L,
          outBubble = 0xFFE0F8E8L,
          glassPreset = GlassPreset.FROSTED_GLASS,
          glassOpacity = 0.88f,
          blur = 0.65f,
          wallpaperKind = WallpaperKind.SOLID,
          wp1 = 0xFFFAF9F6L,
          wp2 = 0xFFF2F3F5L,
          wp3 = 0xFFFFFFFFL,
        ).let { m ->
          m.copy(
            incomingBubble = m.incomingBubble.copy(shape = ComponentShape.SOFT_ROUNDED),
            outgoingBubble = m.outgoingBubble.copy(shape = ComponentShape.SOFT_ROUNDED),
          )
        },
      darkMode =
        baseDarkMode(
          accent = 0xFF22C55EL,
          bg = 0xFF0B0B0CL,
          surface = 0xFF161618L,
          inBubble = 0xFF222225L,
          outBubble = 0xFF0E472CL,
          glassPreset = GlassPreset.DARK_GLASS,
          glassOpacity = 0.84f,
          blur = 0.68f,
          wallpaperKind = WallpaperKind.SOLID,
          wp1 = 0xFF0C0C0EL,
          wp2 = 0xFF141417L,
          wp3 = 0xFF1C1C20L,
        ).let { m ->
          m.copy(
            incomingBubble = m.incomingBubble.copy(shape = ComponentShape.SOFT_ROUNDED),
            outgoingBubble = m.outgoingBubble.copy(shape = ComponentShape.SOFT_ROUNDED),
          )
        },
      sourcePresetId = "minimal_white_ios",
    )

  fun deepDarkGlass(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "deep_dark_glass",
      name = "Deep Dark Glass",
      description = "Obsidian-first studio aesthetic with smoked quartz glass and high-contrast mint.",
      lightMode =
        baseLightMode(
          accent = 0xFF138D53L,
          bg = 0xFFF2F4F3L,
          surface = 0xFFE5EAE7L,
          inBubble = 0xFFFFFFFFL,
          outBubble = 0xFFCCF0DBL,
          glassPreset = GlassPreset.TINTED_GLASS,
          glassOpacity = 0.74f,
          blur = 0.72f,
          wallpaperKind = WallpaperKind.TEXTURE,
          wp1 = 0xFFE4ECE7L,
          wp2 = 0xFFD0E0D7L,
          wp3 = 0xFFF0F5F2L,
        ),
      darkMode =
        baseDarkMode(
          accent = 0xFF25D366L,
          bg = 0xFF060908L,
          surface = 0xFF101614L,
          inBubble = 0xFF18201DL,
          outBubble = 0xFF084231L,
          glassPreset = GlassPreset.DARK_GLASS,
          glassOpacity = 0.76f,
          blur = 0.80f,
          wallpaperKind = WallpaperKind.GLASS,
          wp1 = 0xFF060A09L,
          wp2 = 0xFF0A241CL,
          wp3 = 0xFF0C1821L,
          drawableKey = "obsidian_prism",
        ),
      sourcePresetId = "deep_dark_glass",
    )

  fun emeraldGlass(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "emerald_glass",
      name = "Emerald Glass",
      description = "Rich botanical WhatsApp green infused directly into tinted Liquid Glass surfaces.",
      lightMode =
        baseLightMode(
          accent = 0xFF0D9F57L,
          bg = 0xFFF3FAF6L,
          surface = 0xFFE3F2EAL,
          inBubble = 0xFFFFFFFFL,
          outBubble = 0xFFC5F7D8L,
          glassPreset = GlassPreset.TINTED_GLASS,
          glassOpacity = 0.74f,
          blur = 0.75f,
          wallpaperKind = WallpaperKind.GLASS,
          wp1 = 0xFFE4F6ECL,
          wp2 = 0xFFC2EBDDL,
          wp3 = 0xFFF4FBF7L,
          drawableKey = "liquid_emerald",
        ),
      darkMode =
        baseDarkMode(
          accent = 0xFF2EE07DL,
          bg = 0xFF08140FL,
          surface = 0xFF10221AL,
          inBubble = 0xFF162C22L,
          outBubble = 0xFF0C5B3FL,
          glassPreset = GlassPreset.TINTED_GLASS,
          glassOpacity = 0.70f,
          blur = 0.75f,
          wallpaperKind = WallpaperKind.GLASS,
          wp1 = 0xFF071510L,
          wp2 = 0xFF0E3427L,
          wp3 = 0xFF0A2018L,
          drawableKey = "obsidian_prism",
        ),
      sourcePresetId = "emerald_glass",
    )

  fun silverMist(): WhatsAppThemeConfig =
    WhatsAppThemeConfig(
      id = "silver_mist",
      name = "Silver Mist",
      description = "Cool titanium slate and misted glass accents balanced with crisp emerald readouts.",
      lightMode =
        baseLightMode(
          accent = 0xFF1BA366L,
          bg = 0xFFF4F6F9L,
          surface = 0xFFE8ECF2L,
          inBubble = 0xFFFFFFFFL,
          outBubble = 0xFFD9F3E5L,
          glassPreset = GlassPreset.FROSTED_GLASS,
          glassOpacity = 0.78f,
          blur = 0.80f,
          wallpaperKind = WallpaperKind.PATTERN,
          wp1 = 0xFFEDF1F7L,
          wp2 = 0xFFDDE5EFL,
          wp3 = 0xFFF8FAFDL,
        ),
      darkMode =
        baseDarkMode(
          accent = 0xFF39D98AL,
          bg = 0xFF101318L,
          surface = 0xFF1A2028L,
          inBubble = 0xFF232A34L,
          outBubble = 0xFF114B3BL,
          glassPreset = GlassPreset.FROSTED_GLASS,
          glassOpacity = 0.74f,
          blur = 0.78f,
          wallpaperKind = WallpaperKind.PATTERN,
          wp1 = 0xFF10141AL,
          wp2 = 0xFF1A2430L,
          wp3 = 0xFF132224L,
        ),
      sourcePresetId = "silver_mist",
    )
}
