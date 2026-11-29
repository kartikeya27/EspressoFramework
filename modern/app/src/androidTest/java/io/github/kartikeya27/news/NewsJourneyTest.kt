package io.github.kartikeya27.news

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewsJourneyTest {
    @Before fun resetSession() {
        ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().commit()
    }
    private fun enterCredentials(password: String = "demo") {
        onView(withContentDescription("Username")).perform(replaceText("demo"))
        onView(withContentDescription("Password")).perform(replaceText(password), closeSoftKeyboard())
        onView(withText("Sign in")).perform(click())
    }
    @Test fun loginScreen() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withText("Sign in")).check(matches(isDisplayed()))
        }
    }
    @Test fun invalidLogin() {
        ActivityScenario.launch(MainActivity::class.java).use {
            enterCredentials("invalid")
            onView(withContentDescription("Username")).check(matches(hasErrorText("Invalid credentials")))
        }
    }
    @Test fun loginPersistsAcrossActivityRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            enterCredentials()
            onView(withText("Technology news")).check(matches(isDisplayed()))
            scenario.recreate()
            onView(withText("Technology news")).check(matches(isDisplayed()))
        }
    }
    @Test fun offlineAndRecovery() {
        ActivityScenario.launch(MainActivity::class.java).use {
            enterCredentials()
            onView(withText("Simulate offline")).perform(click())
            onView(withText("Failed to load news")).check(matches(isDisplayed()))
            onView(withText("Retry")).perform(click())
            onView(withText("Failed to load news")).check(matches(isDisplayed()))
            onView(withText("Restore connection")).perform(click())
            onView(withText("Science news")).check(matches(isDisplayed()))
        }
    }
    @Test fun articleNavigation() {
        ActivityScenario.launch(MainActivity::class.java).use {
            enterCredentials()
            onView(withText("Technology news")).perform(click())
            onView(withText("Article: Technology news")).check(matches(isDisplayed()))
            onView(withText("Back to news")).perform(click())
            onView(withText("Technology news")).check(matches(isDisplayed()))
        }
    }
}
