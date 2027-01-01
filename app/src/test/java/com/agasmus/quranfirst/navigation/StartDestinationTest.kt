package com.agasmus.quranfirst.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class StartDestinationTest {
    @Test
    fun firstTimeUserIsSentToOnboarding() {
        assertEquals(
            StartDestination.ONBOARDING,
            StartDestinationResolver.resolve(hasCompletedOnboarding = false),
        )
    }

    @Test
    fun returningUserIsSentToDashboard() {
        assertEquals(
            StartDestination.DASHBOARD,
            StartDestinationResolver.resolve(hasCompletedOnboarding = true),
        )
    }
}
