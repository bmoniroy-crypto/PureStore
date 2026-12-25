package com.example.di

import com.example.data.repository.AppRepository
import com.example.data.repository.MockAppRepository

class AppContainer {
    val appRepository: AppRepository = MockAppRepository()
}
