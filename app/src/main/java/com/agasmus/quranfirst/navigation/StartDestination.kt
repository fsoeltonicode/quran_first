package com.agasmus.quranfirst.navigation

enum class StartDestination {
    ONBOARDING,
    DASHBOARD,
}

object StartDestinationResolver {
    fun resolve(hasCompletedOnboarding: Boolean): StartDestination =
        if (hasCompletedOnboarding) StartDestination.DASHBOARD else StartDestination.ONBOARDING
}
