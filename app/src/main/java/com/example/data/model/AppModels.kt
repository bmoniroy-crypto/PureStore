package com.example.data.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class AppCategory(val label: String) {
    ALL("All"),
    PRODUCTIVITY("Productivity"),
    GAMES("Games"),
    ART_DESIGN("Art & Design"),
    UTILITIES("Utilities"),
    AUDIO("Audio");

    companion object {
        val selectable: List<AppCategory>
            get() = listOf(PRODUCTIVITY, GAMES, ART_DESIGN, UTILITIES, AUDIO)
    }
}

enum class VerificationBadge(val label: String) {
    HUMAN_CODE("100% Human Code"),
    NO_GEN_AI_ASSETS("No Gen-AI Assets"),
    OPEN_SOURCE("Open Source"),
    HAND_DRAWN("Hand-Drawn Art"),
    LIVE_RECORDED("Live Recorded Audio"),
    PENDING_AUDIT("Pending Audit")
}

enum class AppIconGlyph {
    NOTEBOOK,
    LEAF,
    GAMEPAD,
    BRUSH,
    CLOUD,
    WALLET,
    MUSIC,
    CAMERA,
    CALENDAR,
    COMPASS,
    TIMER,
    RADIO,
    BOOK,
    GRID
}

enum class ScreenshotStyle {
    JOURNAL,
    PIXEL_WORLD,
    CANVAS_STUDIO,
    WEATHER_CARD,
    LEDGER,
    WAVEFORM,
    TIMELINE,
    MINIMAL_GRID
}

data class AiVerificationAudit(
    val codeProvenance: String,
    val artProvenance: String,
    val audioProvenance: String,
    val auditorName: String,
    val lastAuditedDate: String,
    val checksumPrefix: String,
    val auditNote: String,
    val isCodeHumanVerified: Boolean = true,
    val isArtAiFreeVerified: Boolean = true,
    val isAudioAiFreeVerified: Boolean = true
)

data class AppReview(
    val id: String = UUID.randomUUID().toString(),
    val author: String,
    val rating: Int,
    val comment: String,
    val relativeDate: String
)

data class ScreenshotPreview(
    val caption: String,
    val subtitle: String,
    val style: ScreenshotStyle,
    val surfaceColor: Color,
    val accentColor: Color
)

data class PureApp(
    val id: String,
    val name: String,
    val tagline: String,
    val developerName: String,
    val developerLocation: String,
    val developerBio: String,
    val developerStory: String,
    val category: AppCategory,
    val version: String,
    val apkSizeMb: String,
    val rating: Double,
    val description: String,
    val isFeatured: Boolean = false,
    val isOpenSource: Boolean = false,
    val repoOrApkUrl: String,
    val iconGlyph: AppIconGlyph,
    val iconTileColor: Color,
    val badges: List<VerificationBadge>,
    val audit: AiVerificationAudit,
    val screenshots: List<ScreenshotPreview>,
    val reviews: List<AppReview>
) {
    val averageRating: Double
        get() = if (reviews.isEmpty()) rating else reviews.map { it.rating }.average()

    val isNoAiCode: Boolean
        get() = audit.isCodeHumanVerified

    val isNoAiArt: Boolean
        get() = audit.isArtAiFreeVerified
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val progress: Float) : DownloadState
    data object Verifying : DownloadState
    data object Installed : DownloadState
    data class Failed(val reason: String) : DownloadState
}

data class AppReport(
    val ticketId: String,
    val appId: String,
    val appName: String,
    val reason: String,
    val details: String,
    val submittedAt: String
)

data class SubmissionRequest(
    val appName: String,
    val developerName: String,
    val repoOrApkUrl: String,
    val category: AppCategory,
    val description: String,
    val isOpenSource: Boolean
)
