package com.example.simulator

enum class SimulatorScreen(val label: String) {
  CHATS("Chats"),
  CHAT_DETAIL("Chat"),
  GROUP_CHAT("Group"),
  UPDATES("Updates"),
  CALLS("Calls"),
  CONTACTS("Contacts"),
  COMMUNITIES("Communities"),
  SETTINGS("Settings"),
}

data class SimMessage(
  val id: String,
  val senderName: String,
  val isOutgoing: Boolean,
  val text: String,
  val timestamp: String,
  val isRead: Boolean = true,
  val replyToSender: String? = null,
  val replyToSnippet: String? = null,
  val attachmentType: AttachmentPreviewType = AttachmentPreviewType.NONE,
  val reactionEmoji: String? = null,
)

enum class AttachmentPreviewType {
  NONE,
  IMAGE,
  AUDIO,
}

data class SimChatThread(
  val id: String,
  val title: String,
  val initials: String,
  val avatarTintHex: Long,
  val lastMessage: String,
  val timestamp: String,
  val unreadCount: Int = 0,
  val isPinned: Boolean = false,
  val isMuted: Boolean = false,
  val isGroup: Boolean = false,
  val onlineStatus: String = "online",
  val messages: List<SimMessage>,
)

data class SimStatusUpdate(
  val id: String,
  val name: String,
  val initials: String,
  val timeAgo: String,
  val caption: String,
  val isViewed: Boolean,
  val ringAccentHex: Long,
)

data class SimChannel(
  val id: String,
  val name: String,
  val followers: String,
  val latestPost: String,
  val unreadCount: Int,
  val verified: Boolean = true,
)

enum class CallDirection { INCOMING, OUTGOING, MISSED }

data class SimCallEntry(
  val id: String,
  val name: String,
  val initials: String,
  val timestamp: String,
  val direction: CallDirection,
  val isVideo: Boolean,
)

data class SimContact(
  val id: String,
  val name: String,
  val initials: String,
  val about: String,
  val phone: String,
)

data class SimCommunity(
  val id: String,
  val name: String,
  val memberCount: String,
  val announcement: String,
  val groups: List<String>,
)

object SimulatorSeedData {
  val initialChats: List<SimChatThread> =
    listOf(
      SimChatThread(
        id = "chat_maya",
        title = "Maya Lin ✨",
        initials = "ML",
        avatarTintHex = 0xFF1FAF62L,
        lastMessage = "Just saw the Liquid Glass bubbles — love that frosted header!",
        timestamp = "09:42",
        unreadCount = 2,
        isPinned = true,
        onlineStatus = "online",
        messages =
          listOf(
            SimMessage(
              id = "m1",
              senderName = "Maya Lin ✨",
              isOutgoing = false,
              text = "Morning! Did you try the new iOS 26 glass preset yet? 🫧",
              timestamp = "09:38",
            ),
            SimMessage(
              id = "m2",
              senderName = "You",
              isOutgoing = true,
              text = "Yes! Tweaking the outgoing bubble radius & frosted composer right now 💚",
              timestamp = "09:39",
              replyToSender = "Maya Lin ✨",
              replyToSnippet = "Did you try the new iOS 26 glass preset yet?",
              reactionEmoji = "🤍",
            ),
            SimMessage(
              id = "m3",
              senderName = "Maya Lin ✨",
              isOutgoing = false,
              text = "Voice note from studio walkthrough",
              timestamp = "09:40",
              attachmentType = AttachmentPreviewType.AUDIO,
            ),
            SimMessage(
              id = "m4",
              senderName = "Maya Lin ✨",
              isOutgoing = false,
              text = "Mockup preview from this morning's wallpaper test",
              timestamp = "09:41",
              attachmentType = AttachmentPreviewType.IMAGE,
            ),
            SimMessage(
              id = "m5",
              senderName = "Maya Lin ✨",
              isOutgoing = false,
              text = "Just saw the Liquid Glass bubbles — love that frosted header!",
              timestamp = "09:42",
            ),
          ),
      ),
      SimChatThread(
        id = "chat_design_guild",
        title = "iOS 26 Design Guild",
        initials = "DG",
        avatarTintHex = 0xFF2D7FF9L,
        lastMessage = "Tariq: Exported the JSON preset for Dark Mode",
        timestamp = "09:15",
        unreadCount = 5,
        isPinned = true,
        isGroup = true,
        onlineStatus = "8 participants • 4 online",
        messages =
          listOf(
            SimMessage(
              id = "g1",
              senderName = "Nadia K.",
              isOutgoing = false,
              text = "Remember: keep bubble shape isolated from the bottom navigation pill!",
              timestamp = "09:10",
            ),
            SimMessage(
              id = "g2",
              senderName = "Tariq R.",
              isOutgoing = false,
              text = "Exported the JSON preset for Dark Mode — contrast looks crisp.",
              timestamp = "09:12",
              replyToSender = "Nadia K.",
              replyToSnippet = "keep bubble shape isolated from the bottom navigation pill!",
            ),
            SimMessage(
              id = "g3",
              senderName = "You",
              isOutgoing = true,
              text = "Verified Light and Dark configs stay completely independent 🔥",
              timestamp = "09:14",
              reactionEmoji = "✨",
            ),
            SimMessage(
              id = "g4",
              senderName = "Elena V.",
              isOutgoing = false,
              text = "Sending the emerald liquid wallpaper PNG next!",
              timestamp = "09:15",
            ),
          ),
      ),
      SimChatThread(
        id = "chat_leo",
        title = "Leo Vance 🎧",
        initials = "LV",
        avatarTintHex = 0xFF7E57C2L,
        lastMessage = "Are we testing the dark glass wallpaper tonight?",
        timestamp = "Yesterday",
        unreadCount = 0,
        isMuted = true,
        onlineStatus = "last seen today at 08:19",
        messages =
          listOf(
            SimMessage(
              id = "l1",
              senderName = "Leo Vance 🎧",
              isOutgoing = false,
              text = "Are we testing the dark glass wallpaper tonight?",
              timestamp = "Yesterday",
            ),
            SimMessage(
              id = "l2",
              senderName = "You",
              isOutgoing = true,
              text = "Absolutely — obsidian prism + emerald accent!",
              timestamp = "Yesterday",
            ),
          ),
      ),
      SimChatThread(
        id = "chat_sara",
        title = "Sara Al-Mansoor",
        initials = "SA",
        avatarTintHex = 0xFFE67E22L,
        lastMessage = "Thanks for sharing the Silver Mist palette!",
        timestamp = "Yesterday",
        unreadCount = 1,
        onlineStatus = "online",
        messages =
          listOf(
            SimMessage(
              id = "s1",
              senderName = "Sara Al-Mansoor",
              isOutgoing = false,
              text = "Thanks for sharing the Silver Mist palette!",
              timestamp = "Yesterday",
            ),
          ),
      ),
      SimChatThread(
        id = "chat_family",
        title = "Weekend Brunch 🥐",
        initials = "WB",
        avatarTintHex = 0xFF16A085L,
        lastMessage = "Mom: See everyone at 11 AM!",
        timestamp = "Monday",
        unreadCount = 0,
        isGroup = true,
        isMuted = true,
        onlineStatus = "5 participants",
        messages =
          listOf(
            SimMessage(
              id = "f1",
              senderName = "Mom",
              isOutgoing = false,
              text = "See everyone at 11 AM! 🥐☕",
              timestamp = "Monday",
            ),
          ),
      ),
    )

  val statuses: List<SimStatusUpdate> =
    listOf(
      SimStatusUpdate("st1", "Maya Lin ✨", "ML", "14m ago", "Testing frosted composer blur 🫧", false, 0xFF25D366L),
      SimStatusUpdate("st2", "Tariq R.", "TR", "42m ago", "New dark emerald wallpaper ✨", false, 0xFF25D366L),
      SimStatusUpdate("st3", "Sara Al-Mansoor", "SA", "3h ago", "Coffee & palette tuning ☕", true, 0xFF9AA49EL),
      SimStatusUpdate("st4", "Leo Vance 🎧", "LV", "5h ago", "Studio session tonight 🎵", true, 0xFF9AA49EL),
    )

  val channels: List<SimChannel> =
    listOf(
      SimChannel("ch1", "iOS Design Dispatch", "142K followers", "Liquid Glass refraction tokens & contrast best practices.", 3),
      SimChannel("ch2", "Minimalist Wallpapers", "89K followers", "New emerald & obsidian wave packs added for chat backdrops.", 1),
      SimChannel("ch3", "Typography Weekly", "54K followers", "Pairing clean sans-serifs with readable chat timestamps.", 0),
    )

  val calls: List<SimCallEntry> =
    listOf(
      SimCallEntry("c1", "Maya Lin ✨", "ML", "Today, 09:20", CallDirection.INCOMING, isVideo = true),
      SimCallEntry("c2", "Leo Vance 🎧", "LV", "Today, 08:05", CallDirection.MISSED, isVideo = false),
      SimCallEntry("c3", "Tariq R.", "TR", "Yesterday, 21:14", CallDirection.OUTGOING, isVideo = false),
      SimCallEntry("c4", "Sara Al-Mansoor", "SA", "Yesterday, 16:40", CallDirection.MISSED, isVideo = true),
    )

  val contacts: List<SimContact> =
    listOf(
      SimContact("ct1", "Elena Volkov", "EV", "Liquid glass & tactile motion", "+1 (415) 555-0194"),
      SimContact("ct2", "Leo Vance 🎧", "LV", "Sound & visual systems", "+1 (415) 555-0132"),
      SimContact("ct3", "Maya Lin ✨", "ML", "Designing calm interfaces", "+1 (415) 555-0188"),
      SimContact("ct4", "Nadia Karim", "NK", "Available", "+1 (415) 555-0145"),
      SimContact("ct5", "Sara Al-Mansoor", "SA", "At the studio 🎨", "+1 (415) 555-0177"),
      SimContact("ct6", "Tariq Rahman", "TR", "Dark mode enthusiast", "+1 (415) 555-0163"),
    )

  val communities: List<SimCommunity> =
    listOf(
      SimCommunity(
        id = "cm1",
        name = "Mobile UI Architects",
        memberCount = "1,240 members",
        announcement = "Announcement: Share your Light & Dark WhatsApp glass experiments in Showcase.",
        groups = listOf("General Critique", "Wallpaper Drops", "Accessibility & Contrast"),
      ),
      SimCommunity(
        id = "cm2",
        name = "Liquid Glass Creators",
        memberCount = "680 members",
        announcement = "Announcement: New JSON schema v1 backup guidelines posted.",
        groups = listOf("Theme Presets", "iOS 26 Aesthetics"),
      ),
    )
}
