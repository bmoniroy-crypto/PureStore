package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppCategory
import com.example.data.model.AppIconGlyph
import com.example.data.model.AppReport
import com.example.data.model.AppReview
import com.example.data.model.DownloadState
import com.example.data.model.FirestorePureApp
import com.example.data.model.FirestoreReport
import com.example.data.model.FirestoreReview
import com.example.data.model.PureApp
import com.example.data.model.SubmissionRequest
import com.example.data.model.VerificationBadge
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID

class FirestoreAppRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val downloadScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : AppRepository {

    private val _downloadStates = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    override val downloadStates: StateFlow<Map<String, DownloadState>> = _downloadStates.asStateFlow()
    private val activeDownloadJobs = mutableMapOf<String, Job>()

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before performing this action.")

    override fun observeApps(): Flow<List<PureApp>> =
        db.collection(COLLECTION_APPS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestorePureApp::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toDomain() }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, COLLECTION_APPS)
                }
                throw error
            }

    override fun observeReviews(appId: String): Flow<List<AppReview>> {
        val path = "$COLLECTION_APPS/$appId/$SUBCOLLECTION_REVIEWS"
        return db.collection(COLLECTION_APPS)
            .document(appId)
            .collection(SUBCOLLECTION_REVIEWS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreReview::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toDomain() }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override fun observeReports(reporterId: String): Flow<List<AppReport>> =
        db.collection(COLLECTION_REPORTS)
            .whereEqualTo("reporterId", reporterId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    .map { it.toDomain() }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == reporterId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, COLLECTION_REPORTS)
                }
                throw error
            }

    override fun startDownload(appId: String) {
        val currentState = _downloadStates.value[appId]
        if (currentState is DownloadState.Downloading || currentState is DownloadState.Verifying) return
        activeDownloadJobs[appId]?.cancel()
        activeDownloadJobs[appId] = downloadScope.launch {
            _downloadStates.update { it + (appId to DownloadState.Downloading(0.05f)) }
            for (step in 1..20) {
                delay(90L)
                _downloadStates.update { it + (appId to DownloadState.Downloading(step / 20f)) }
            }
            _downloadStates.update { it + (appId to DownloadState.Verifying) }
            delay(800L)
            _downloadStates.update { it + (appId to DownloadState.Installed) }
            activeDownloadJobs.remove(appId)
        }
    }

    override fun cancelOrResetDownload(appId: String) {
        activeDownloadJobs[appId]?.cancel()
        activeDownloadJobs.remove(appId)
        _downloadStates.update { it + (appId to DownloadState.Idle) }
    }

    override suspend fun submitApp(request: SubmissionRequest): Result<PureApp> {
        var docPath = COLLECTION_APPS
        return try {
            val uid = requireUserId()
            val cleanName = request.appName.trim()
            val cleanDev = request.developerName.trim()
            val cleanUrl = request.repoOrApkUrl.trim()
            val cleanDesc = request.description.trim()
            val category = if (request.category == AppCategory.ALL) AppCategory.UTILITIES else request.category

            require(cleanName.length in 2..80) { "App name must be 2–80 characters." }
            require(cleanDev.length in 2..80) { "Developer name must be 2–80 characters." }
            require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
                "Repository or APK link must start with https:// or http://."
            }
            require(cleanDesc.length in 20..2000) { "Description must be 20–2000 characters." }

            val slug = cleanName.lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .take(28)
                .ifEmpty { "pure-app" }
            val docId = "$slug-${UUID.randomUUID().toString().take(8)}"
            val docRef = db.collection(COLLECTION_APPS).document(docId)
            docPath = docRef.path

            val glyph = when (category) {
                AppCategory.PRODUCTIVITY -> AppIconGlyph.NOTEBOOK
                AppCategory.GAMES -> AppIconGlyph.GAMEPAD
                AppCategory.ART_DESIGN -> AppIconGlyph.BRUSH
                AppCategory.UTILITIES -> AppIconGlyph.COMPASS
                AppCategory.AUDIO -> AppIconGlyph.MUSIC
                AppCategory.ALL -> AppIconGlyph.LEAF
            }

            val tileHex = when (category) {
                AppCategory.PRODUCTIVITY -> "#234E3A"
                AppCategory.GAMES -> "#3E6B53"
                AppCategory.ART_DESIGN -> "#9C523B"
                AppCategory.UTILITIES -> "#3B5668"
                AppCategory.AUDIO -> "#A66E2E"
                AppCategory.ALL -> "#5E6837"
            }

            val badges = buildList {
                add(VerificationBadge.HUMAN_CODE.name)
                add(VerificationBadge.NO_GEN_AI_ASSETS.name)
                if (request.openSource) add(VerificationBadge.OPEN_SOURCE.name)
                add(VerificationBadge.PENDING_AUDIT.name)
            }

            val tagline = cleanDesc.lineSequence().firstOrNull().orEmpty().take(120).ifBlank { cleanName }
            val checksumPrefix = "sha256:pend${UUID.randomUUID().toString().take(4)}"

            val payload = mapOf(
                "ownerId" to uid,
                "name" to cleanName,
                "tagline" to tagline,
                "developerName" to cleanDev,
                "developerLocation" to "Submitted via PureStore",
                "developerBio" to "Independent creator with a signed No-AI Declaration.",
                "developerStory" to cleanDesc.take(400),
                "category" to category.name,
                "version" to "1.0.0",
                "apkSizeMb" to "Release APK",
                "description" to cleanDesc,
                "openSource" to request.openSource,
                "featured" to false,
                "repoOrApkUrl" to cleanUrl,
                "iconGlyph" to glyph.name,
                "iconTileHex" to tileHex,
                "badges" to badges,
                "auditCode" to "Developer declared 100% human-written code",
                "auditArt" to "Developer declared zero generative-AI visual assets",
                "auditAudio" to "Developer declared human-sourced or silent audio",
                "auditorName" to "Editorial Intake Queue",
                "auditNote" to "Signed No-AI Declaration received via Developer Portal.",
                "checksumPrefix" to checksumPrefix,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            docRef.set(payload).await()

            val dto = FirestorePureApp(
                id = docId,
                ownerId = uid,
                name = cleanName,
                tagline = tagline,
                developerName = cleanDev,
                developerLocation = "Submitted via PureStore",
                developerBio = "Independent creator with a signed No-AI Declaration.",
                developerStory = cleanDesc.take(400),
                category = category.name,
                version = "1.0.0",
                apkSizeMb = "Release APK",
                description = cleanDesc,
                openSource = request.openSource,
                featured = false,
                repoOrApkUrl = cleanUrl,
                iconGlyph = glyph.name,
                iconTileHex = tileHex,
                badges = badges,
                auditCode = "Developer declared 100% human-written code",
                auditArt = "Developer declared zero generative-AI visual assets",
                auditAudio = "Developer declared human-sourced or silent audio",
                auditorName = "Editorial Intake Queue",
                auditNote = "Signed No-AI Declaration received via Developer Portal.",
                checksumPrefix = checksumPrefix,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            Result.success(dto.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteApp(appId: String): Result<Unit> {
        val docPath = "$COLLECTION_APPS/$appId"
        return try {
            requireUserId()
            require(appId.isNotBlank()) { "App ID is required." }
            db.collection(COLLECTION_APPS).document(appId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addReview(
        appId: String,
        author: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "$COLLECTION_APPS/$appId/$SUBCOLLECTION_REVIEWS"
        return try {
            val uid = requireUserId()
            val cleanComment = comment.trim()
            val cleanAuthor = author.trim()
                .ifBlank { auth.currentUser?.displayName?.take(40) ?: "Reader" }
                .take(80)
            require(appId.isNotBlank()) { "App ID is required." }
            require(cleanComment.length in 1..1000) { "Review must be 1–1000 characters." }

            val reviewRef = db.collection(COLLECTION_APPS)
                .document(appId)
                .collection(SUBCOLLECTION_REVIEWS)
                .document()
            docPath = reviewRef.path

            val payload = mapOf(
                "userId" to uid,
                "authorName" to cleanAuthor,
                "rating" to rating.coerceIn(1, 5),
                "comment" to cleanComment,
                "createdAt" to FieldValue.serverTimestamp()
            )
            reviewRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteReview(appId: String, reviewId: String): Result<Unit> {
        val docPath = "$COLLECTION_APPS/$appId/$SUBCOLLECTION_REVIEWS/$reviewId"
        return try {
            requireUserId()
            require(appId.isNotBlank() && reviewId.isNotBlank())
            db.collection(COLLECTION_APPS)
                .document(appId)
                .collection(SUBCOLLECTION_REVIEWS)
                .document(reviewId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun submitReport(
        appId: String,
        appName: String,
        reason: String,
        details: String
    ): Result<AppReport> {
        var docPath = COLLECTION_REPORTS
        return try {
            val uid = requireUserId()
            val cleanDetails = details.trim()
            require(appId.isNotBlank()) { "Please select a valid app." }
            require(cleanDetails.length in 8..1500) { "Details must be 8–1500 characters." }

            val ticketId = "PS-${UUID.randomUUID().toString().take(6).uppercase(Locale.US)}"
            val docRef = db.collection(COLLECTION_REPORTS).document()
            docPath = docRef.path

            val payload = mapOf(
                "reporterId" to uid,
                "ticketId" to ticketId,
                "appId" to appId,
                "appName" to appName.take(80),
                "reason" to reason.take(120),
                "details" to cleanDetails,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            Result.success(
                AppReport(
                    id = docRef.id,
                    reporterId = uid,
                    ticketId = ticketId,
                    appId = appId,
                    appName = appName,
                    reason = reason,
                    details = cleanDetails,
                    submittedAt = "Just now"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        const val COLLECTION_APPS = "apps"
        const val SUBCOLLECTION_REVIEWS = "reviews"
        const val COLLECTION_REPORTS = "reports"
    }
}
