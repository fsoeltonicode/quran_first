package com.agasmus.quranfirst.domain.onboarding

interface OnboardingRepository {
    fun isCompleted(): Boolean
    fun markCompleted()
}
