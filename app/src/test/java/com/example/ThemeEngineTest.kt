package com.example

import com.example.themeengine.ComponentShape
import com.example.themeengine.ThemeJsonCodec
import com.example.themeengine.ThemePresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeEngineTest {

  @Test
  fun `test A B C component shape isolation`() {
    val base = ThemePresets.ios26ClassicGlass()
    // TEST A: Changing incoming chat bubble shape does not change outgoing bubble, nav bar, or composer
    val bubbleEdited =
      base.updateMode(isDark = false) { mode ->
        mode.copy(incomingBubble = mode.incomingBubble.copy(shape = ComponentShape.SQUARE))
      }
    assertEquals(ComponentShape.SQUARE, bubbleEdited.lightMode.incomingBubble.shape)
    assertEquals(base.lightMode.outgoingBubble.shape, bubbleEdited.lightMode.outgoingBubble.shape)
    assertEquals(base.lightMode.navigation.barShape, bubbleEdited.lightMode.navigation.barShape)
    assertEquals(base.lightMode.composer.shape, bubbleEdited.lightMode.composer.shape)

    // TEST B: Changing search bar shape does not change navigation bar
    val searchEdited =
      base.updateMode(isDark = false) { mode ->
        mode.copy(controls = mode.controls.copy(searchBarShape = ComponentShape.SQUARE))
      }
    assertEquals(ComponentShape.SQUARE, searchEdited.lightMode.controls.searchBarShape)
    assertEquals(ComponentShape.PILL, searchEdited.lightMode.navigation.barShape)

    // TEST C: Changing avatar shape does not change message bubble shape
    val avatarEdited =
      base.updateMode(isDark = false) { mode ->
        mode.copy(chatList = mode.chatList.copy(avatarShape = ComponentShape.SOFT_ROUNDED))
      }
    assertEquals(ComponentShape.SOFT_ROUNDED, avatarEdited.lightMode.chatList.avatarShape)
    assertEquals(ComponentShape.ROUNDED, avatarEdited.lightMode.incomingBubble.shape)
    assertEquals(ComponentShape.ROUNDED, avatarEdited.lightMode.outgoingBubble.shape)
  }

  @Test
  fun `test D and E light and dark mode isolation`() {
    val base = ThemePresets.ios26ClassicGlass()
    val originalDarkBg = base.darkMode.global.backgroundColor
    val originalLightBg = base.lightMode.global.backgroundColor

    // TEST D: Changing Light Mode color does not alter Dark Mode color
    val lightChanged =
      base.updateMode(isDark = false) { m ->
        m.copy(global = m.global.copy(backgroundColor = 0xFFFFF0E5L))
      }
    assertEquals(0xFFFFF0E5L, lightChanged.lightMode.global.backgroundColor)
    assertEquals(originalDarkBg, lightChanged.darkMode.global.backgroundColor)

    // TEST E: Changing Dark Mode color does not alter Light Mode color
    val darkChanged =
      lightChanged.updateMode(isDark = true) { m ->
        m.copy(global = m.global.copy(backgroundColor = 0xFF010203L))
      }
    assertEquals(0xFF010203L, darkChanged.darkMode.global.backgroundColor)
    assertEquals(0xFFFFF0E5L, darkChanged.lightMode.global.backgroundColor)
    assertNotEquals(originalLightBg, darkChanged.lightMode.global.backgroundColor)
  }

  @Test
  fun `test J json roundtrip and malformed json validation`() {
    val original =
      ThemePresets.emeraldGlass().updateMode(isDark = true) { m ->
        m.copy(outgoingBubble = m.outgoingBubble.copy(shape = ComponentShape.PILL))
      }
    val encoded = ThemeJsonCodec.encode(original)
    val decoded = ThemeJsonCodec.decode(encoded)
    assertTrue(decoded.isSuccess)
    val restored = decoded.getOrThrow()
    assertEquals(original.name, restored.name)
    assertEquals(ComponentShape.PILL, restored.darkMode.outgoingBubble.shape)
    assertEquals(original.lightMode.global.accentColor, restored.lightMode.global.accentColor)

    // Reject malformed / unsupported JSON cleanly
    assertTrue(ThemeJsonCodec.decode("{ not valid json").isFailure)
    assertTrue(ThemeJsonCodec.decode("""{"schemaVersion":99,"name":"Bad"}""").isFailure)
    assertTrue(ThemeJsonCodec.decode("").isFailure)
  }

  @Test
  fun `all 7 required built-in presets exist and are distinct`() {
    val presets = ThemePresets.allPresets
    assertTrue(presets.size >= 7)
    assertEquals(presets.size, presets.map { it.id }.distinct().size)
  }
}
