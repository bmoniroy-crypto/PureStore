package com.example.data.repository

import com.example.data.model.AiVerificationAudit
import com.example.data.model.AppCategory
import com.example.data.model.AppIconGlyph
import com.example.data.model.AppReport
import com.example.data.model.AppReview
import com.example.data.model.DownloadState
import com.example.data.model.PureApp
import com.example.data.model.ScreenshotPreview
import com.example.data.model.ScreenshotStyle
import com.example.data.model.SubmissionRequest
import com.example.data.model.VerificationBadge
import com.example.ui.theme.OchreTint
import com.example.ui.theme.Parchment
import com.example.ui.theme.SageMist
import com.example.ui.theme.TileForest
import com.example.ui.theme.TileMoss
import com.example.ui.theme.TileOchre
import com.example.ui.theme.TileOlive
import com.example.ui.theme.TileSlateBlue
import com.example.ui.theme.TileTerracotta
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MockAppRepository(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : AppRepository {

    private val _apps = MutableStateFlow(MockAppCatalog.seedApps())
    override val apps: StateFlow<List<PureApp>> = _apps.asStateFlow()

    private val _downloadStates = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    override val downloadStates: StateFlow<Map<String, DownloadState>> = _downloadStates.asStateFlow()

    private val _reports = MutableStateFlow<List<AppReport>>(emptyList())
    override val reports: StateFlow<List<AppReport>> = _reports.asStateFlow()

    private val activeDownloadJobs = mutableMapOf<String, Job>()

    override fun getAppById(appId: String): PureApp? =
        _apps.value.firstOrNull { it.id == appId }

    override fun startDownload(appId: String) {
        val currentState = _downloadStates.value[appId]
        if (currentState is DownloadState.Downloading || currentState is DownloadState.Verifying) {
            return
        }
        activeDownloadJobs[appId]?.cancel()
        activeDownloadJobs[appId] = scope.launch {
            _downloadStates.update { it + (appId to DownloadState.Downloading(0.05f)) }
            val steps = 20
            for (step in 1..steps) {
                delay(95L)
                val progress = step.toFloat() / steps.toFloat()
                _downloadStates.update { it + (appId to DownloadState.Downloading(progress)) }
            }
            _downloadStates.update { it + (appId to DownloadState.Verifying) }
            delay(850L)
            _downloadStates.update { it + (appId to DownloadState.Installed) }
            activeDownloadJobs.remove(appId)
        }
    }

    override fun cancelOrResetDownload(appId: String) {
        activeDownloadJobs[appId]?.cancel()
        activeDownloadJobs.remove(appId)
        _downloadStates.update { it + (appId to DownloadState.Idle) }
    }

    override fun addReview(appId: String, author: String, rating: Int, comment: String) {
        val cleanAuthor = author.trim().ifEmpty { "Community Reader" }
        val cleanComment = comment.trim()
        if (cleanComment.isEmpty()) return

        val newReview = AppReview(
            author = cleanAuthor,
            rating = rating.coerceIn(1, 5),
            comment = cleanComment,
            relativeDate = "Just now"
        )

        _apps.update { current ->
            current.map { app ->
                if (app.id == appId) {
                    app.copy(reviews = listOf(newReview) + app.reviews)
                } else {
                    app
                }
            }
        }
    }

    override fun submitApp(request: SubmissionRequest): PureApp {
        val slug = request.appName
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "indie-app" }
        val id = "$slug-${UUID.randomUUID().toString().take(4)}"
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        val glyph = when (request.category) {
            AppCategory.PRODUCTIVITY -> AppIconGlyph.NOTEBOOK
            AppCategory.GAMES -> AppIconGlyph.GAMEPAD
            AppCategory.ART_DESIGN -> AppIconGlyph.BRUSH
            AppCategory.UTILITIES -> AppIconGlyph.COMPASS
            AppCategory.AUDIO -> AppIconGlyph.MUSIC
            AppCategory.ALL -> AppIconGlyph.LEAF
        }

        val tileColor = when (request.category) {
            AppCategory.PRODUCTIVITY -> TileForest
            AppCategory.GAMES -> TileMoss
            AppCategory.ART_DESIGN -> TileTerracotta
            AppCategory.UTILITIES -> TileSlateBlue
            AppCategory.AUDIO -> TileOchre
            AppCategory.ALL -> TileOlive
        }

        val badges = buildList {
            add(VerificationBadge.HUMAN_CODE)
            add(VerificationBadge.NO_GEN_AI_ASSETS)
            if (request.isOpenSource) add(VerificationBadge.OPEN_SOURCE)
            add(VerificationBadge.PENDING_AUDIT)
        }

        val newApp = PureApp(
            id = id,
            name = request.appName.trim(),
            tagline = request.description.trim().lineSequence().firstOrNull().orEmpty().take(90),
            developerName = request.developerName.trim().ifEmpty { "Independent Maker" },
            developerLocation = "Developer Portal Submission",
            developerBio = "Submitted via PureStore Developer Portal with a signed No-AI Declaration.",
            developerStory = "This project was just submitted by its creator after signing all four mandatory PureStore human-craft declarations. Our volunteer editors will complete the full repository and asset review shortly.",
            category = if (request.category == AppCategory.ALL) AppCategory.UTILITIES else request.category,
            version = "1.0.0",
            apkSizeMb = "8.0 MB",
            rating = 5.0,
            description = request.description.trim(),
            isFeatured = false,
            isOpenSource = request.isOpenSource,
            repoOrApkUrl = request.repoOrApkUrl.trim(),
            iconGlyph = glyph,
            iconTileColor = tileColor,
            badges = badges,
            audit = AiVerificationAudit(
                codeProvenance = "Developer declared 100% human-written code (review queued)",
                artProvenance = "Developer declared zero generative-AI visual assets",
                audioProvenance = "Developer declared human-sourced or silent audio",
                auditorName = "Editorial Intake Queue",
                lastAuditedDate = today,
                checksumPrefix = "sha256:pend…${UUID.randomUUID().toString().take(4)}",
                auditNote = "Signed No-AI Declaration received on $today. Awaiting volunteer build reproducibility verification.",
                isCodeHumanVerified = true,
                isArtAiFreeVerified = true,
                isAudioAiFreeVerified = true
            ),
            screenshots = listOf(
                ScreenshotPreview("Submitted Build", "Preview queued for audit", ScreenshotStyle.JOURNAL, WarmCream, tileColor),
                ScreenshotPreview("Source Check", "Pending human review", ScreenshotStyle.MINIMAL_GRID, SageMist, TileForest),
                ScreenshotPreview("Community Notes", "Open for early feedback", ScreenshotStyle.TIMELINE, Parchment, TileOchre)
            ),
            reviews = emptyList()
        )

        _apps.update { current -> listOf(newApp) + current }
        return newApp
    }

    override fun submitReport(
        appId: String,
        appName: String,
        reason: String,
        details: String
    ): AppReport {
        val ticket = "PS-${UUID.randomUUID().toString().take(6).uppercase(Locale.US)}"
        val timestamp = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date())
        val report = AppReport(
            ticketId = ticket,
            appId = appId,
            appName = appName,
            reason = reason,
            details = details.trim(),
            submittedAt = timestamp
        )
        _reports.update { listOf(report) + it }
        return report
    }
}
