package com.agasmus.quranfirst.domain.onboarding

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    fun completionState(): Flow<Boolean>
    suspend fun markCompleted()
}
