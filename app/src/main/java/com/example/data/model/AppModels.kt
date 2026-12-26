package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.OchreTint
import com.example.ui.theme.Parchment
import com.example.ui.theme.SageMist
import com.example.ui.theme.TileForest
import com.example.ui.theme.TileOchre
import com.example.ui.theme.WarmCream
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Locale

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

        fun fromStorage(raw: String): AppCategory =
            selectable.firstOrNull { it.name == raw } ?: UTILITIES
    }
}

enum class VerificationBadge(val label: String) {
    HUMAN_CODE("100% Human Code"),
    NO_GEN_AI_ASSETS("No Gen-AI Assets"),
    OPEN_SOURCE("Open Source"),
    HAND_DRAWN("Hand-Drawn Art"),
    LIVE_RECORDED("Live Recorded Audio"),
    PENDING_AUDIT("Pending Audit");

    companion object {
        fun fromStorage(raw: String): VerificationBadge? =
            entries.firstOrNull { it.name == raw }
    }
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
    GRID;

    companion object {
        fun fromStorage(raw: String): AppIconGlyph =
            entries.firstOrNull { it.name == raw } ?: LEAF
    }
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
    val codeHumanVerified: Boolean = true,
    val artAiFreeVerified: Boolean = true,
    val audioAiFreeVerified: Boolean = true
)

data class AppReview(
    val id: String,
    val userId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val relativeDate: String,
    val createdAt: Timestamp? = null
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
    val ownerId: String,
    val name: String,
    val tagline: String,
    val developerName: String,
    val developerLocation: String,
    val developerBio: String,
    val developerStory: String,
    val category: AppCategory,
    val version: String,
    val apkSizeMb: String,
    val description: String,
    val featured: Boolean = false,
    val openSource: Boolean = false,
    val repoOrApkUrl: String,
    val iconGlyph: AppIconGlyph,
    val iconTileColor: Color,
    val badges: List<VerificationBadge>,
    val audit: AiVerificationAudit,
    val screenshots: List<ScreenshotPreview>,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val noAiCode: Boolean
        get() = audit.codeHumanVerified

    val noAiArt: Boolean
        get() = audit.artAiFreeVerified

    val submittedDateLabel: String
        get() = formatTimestampLabel(createdAt)
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val progress: Float) : DownloadState
    data object Verifying : DownloadState
    data object Installed : DownloadState
    data class Failed(val reason: String) : DownloadState
}

data class AppReport(
    val id: String,
    val reporterId: String,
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
    val openSource: Boolean
)

// --- Firestore DTOs (no-arg defaults, @Keep, @IgnoreExtraProperties, @DocumentId, no `is` prefixes) ---

@Keep
@IgnoreExtraProperties
data class FirestorePureApp(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val tagline: String = "",
    val developerName: String = "",
    val developerLocation: String = "",
    val developerBio: String = "",
    val developerStory: String = "",
    val category: String = AppCategory.UTILITIES.name,
    val version: String = "1.0.0",
    val apkSizeMb: String = "8.0 MB",
    val description: String = "",
    val openSource: Boolean = false,
    val featured: Boolean = false,
    val repoOrApkUrl: String = "",
    val iconGlyph: String = AppIconGlyph.LEAF.name,
    val iconTileHex: String = "#234E3A",
    val badges: List<String> = emptyList(),
    val auditCode: String = "",
    val auditArt: String = "",
    val auditAudio: String = "",
    val auditorName: String = "",
    val auditNote: String = "",
    val checksumPrefix: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): PureApp {
        val cat = AppCategory.fromStorage(category)
        val tileColor = parseHexColor(iconTileHex, TileForest)
        val mappedBadges = badges.mapNotNull { VerificationBadge.fromStorage(it) }
            .ifEmpty { listOf(VerificationBadge.HUMAN_CODE, VerificationBadge.PENDING_AUDIT) }
        val previewStyle = when (cat) {
            AppCategory.PRODUCTIVITY -> ScreenshotStyle.JOURNAL
            AppCategory.GAMES -> ScreenshotStyle.PIXEL_WORLD
            AppCategory.ART_DESIGN -> ScreenshotStyle.CANVAS_STUDIO
            AppCategory.UTILITIES -> ScreenshotStyle.MINIMAL_GRID
            AppCategory.AUDIO -> ScreenshotStyle.WAVEFORM
            AppCategory.ALL -> ScreenshotStyle.JOURNAL
        }
        val dateStr = formatTimestampDate(updatedAt ?: createdAt)

        return PureApp(
            id = id,
            ownerId = ownerId,
            name = name,
            tagline = tagline,
            developerName = developerName,
            developerLocation = developerLocation,
            developerBio = developerBio,
            developerStory = developerStory,
            category = cat,
            version = version,
            apkSizeMb = apkSizeMb,
            description = description,
            featured = featured,
            openSource = openSource,
            repoOrApkUrl = repoOrApkUrl,
            iconGlyph = AppIconGlyph.fromStorage(iconGlyph),
            iconTileColor = tileColor,
            badges = mappedBadges,
            audit = AiVerificationAudit(
                codeProvenance = auditCode,
                artProvenance = auditArt,
                audioProvenance = auditAudio,
                auditorName = auditorName,
                lastAuditedDate = dateStr,
                checksumPrefix = checksumPrefix,
                auditNote = auditNote,
                codeHumanVerified = true,
                artAiFreeVerified = true,
                audioAiFreeVerified = true
            ),
            screenshots = listOf(
                ScreenshotPreview("Submitted Build", cat.label, previewStyle, WarmCream, tileColor),
                ScreenshotPreview("Audit Trail", "Human declaration", ScreenshotStyle.TIMELINE, SageMist, TileForest),
                ScreenshotPreview("Release Notes", "v$version", ScreenshotStyle.MINIMAL_GRID, Parchment, TileOchre)
            ),
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toDomain(): AppReview = AppReview(
        id = id,
        userId = userId,
        author = authorName.ifBlank { "Reader" },
        rating = rating.toInt().coerceIn(1, 5),
        comment = comment,
        relativeDate = formatTimestampLabel(createdAt),
        createdAt = createdAt
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val ticketId: String = "",
    val appId: String = "",
    val appName: String = "",
    val reason: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toDomain(): AppReport = AppReport(
        id = id,
        reporterId = reporterId,
        ticketId = ticketId,
        appId = appId,
        appName = appName,
        reason = reason,
        details = details,
        submittedAt = formatTimestampLabel(createdAt)
    )
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        if (cleaned.length == 6) Color(android.graphics.Color.parseColor("#$cleaned")) else fallback
    } catch (_: Exception) {
        fallback
    }
}

fun formatTimestampDate(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Pending"
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
}

fun formatTimestampLabel(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Just now"
    val diffMs = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
    }
}
