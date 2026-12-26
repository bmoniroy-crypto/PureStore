package com.example.data.repository

import com.example.data.model.AppReport
import com.example.data.model.AppReview
import com.example.data.model.DownloadState
import com.example.data.model.PureApp
import com.example.data.model.SubmissionRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AppRepository {
    val downloadStates: StateFlow<Map<String, DownloadState>>

    fun observeApps(): Flow<List<PureApp>>
    fun observeReviews(appId: String): Flow<List<AppReview>>
    fun observeReports(reporterId: String): Flow<List<AppReport>>

    fun startDownload(appId: String)
    fun cancelOrResetDownload(appId: String)

    suspend fun submitApp(request: SubmissionRequest): Result<PureApp>
    suspend fun deleteApp(appId: String): Result<Unit>
    suspend fun addReview(appId: String, author: String, rating: Int, comment: String): Result<Unit>
    suspend fun deleteReview(appId: String, reviewId: String): Result<Unit>
    suspend fun submitReport(appId: String, appName: String, reason: String, details: String): Result<AppReport>
}
