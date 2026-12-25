package com.example.data.repository

import com.example.data.model.AppReport
import com.example.data.model.DownloadState
import com.example.data.model.PureApp
import com.example.data.model.SubmissionRequest
import kotlinx.coroutines.flow.StateFlow

interface AppRepository {
    val apps: StateFlow<List<PureApp>>
    val downloadStates: StateFlow<Map<String, DownloadState>>
    val reports: StateFlow<List<AppReport>>

    fun getAppById(appId: String): PureApp?
    fun startDownload(appId: String)
    fun cancelOrResetDownload(appId: String)
    fun addReview(appId: String, author: String, rating: Int, comment: String)
    fun submitApp(request: SubmissionRequest): PureApp
    fun submitReport(appId: String, appName: String, reason: String, details: String): AppReport
}
