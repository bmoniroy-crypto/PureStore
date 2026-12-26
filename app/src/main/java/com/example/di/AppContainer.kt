package com.example.di

import android.content.Context
import com.example.R
import com.example.data.repository.AppRepository
import com.example.data.repository.FirestoreAppRepository
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(context: Context) {
    private val databaseId: String =
        context.applicationContext.getString(R.string.firestore_database_id)

    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(databaseId)

    val appRepository: AppRepository = FirestoreAppRepository(firestore)
}
