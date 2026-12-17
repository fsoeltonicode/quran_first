package com.agasmus.quranfirst

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeScreenShowsExpectedContent() {
        composeRule.onNodeWithText("Quran First").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Bangun kebiasaan tilawah sebelum membuka aplikasi hiburan pilihanmu."
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Belum ada interaksi.").assertIsDisplayed()
    }

    @Test
    fun sampleInteractionUpdatesTheCounter() {
        composeRule.onNodeWithText("Coba interaksi").performClick()
        composeRule.onNodeWithText("Interaksi berhasil: 1").assertIsDisplayed()
    }
}
