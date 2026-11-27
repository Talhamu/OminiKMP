package com.fitfat.user.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startup() = rule.collect(
        packageName = APP_ID,
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()
        device.text("My Impact History")
    }

    @Test
    fun navigationAndScrolling() = rule.collect(packageName = APP_ID) {
        pressHome()
        startActivityAndWait()
        device.navigateAndScroll()
    }
}
