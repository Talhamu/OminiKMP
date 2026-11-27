package com.fitfat.user.baselineprofile

import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

internal const val APP_ID = "com.fitfat.user"

// The generator runs with the English demo UI. Keep journeys here so profiling
// and frame benchmarks exercise the same interactions.
internal fun UiDevice.text(value: String): UiObject2 =
    wait(Until.findObject(By.text(value)), 10_000)
        ?: error("Expected visible text: $value")

internal fun UiDevice.navigateAndScroll() {
    text("My Impact History")
    text("Profile").click()
    waitForIdle()
    text("Home").click()
    text("My Impact History")

    // Full history is below the chart on small displays.
    repeat(3) {
        if (!hasObject(By.text("View all"))) scrollPage(Direction.DOWN)
    }
    text("View all").click()
    waitForIdle()

    // Session rows are clickable ancestors of their impact-count labels.
    val impacts = wait(Until.findObject(By.text("impacts")), 10_000)
        ?: wait(Until.findObject(By.textContains(" impacts")), 2_000)
        ?: error("Add a demo session in the selected period before generating profiles")
    impacts.click()
    text("Session Details")

    waitForIdle()
    repeat(3) {
        if (!hasObject(By.text("Impact Locations"))) scrollPage(Direction.DOWN)
    }
    text("Impact Locations")
    waitForIdle()
    pressBack()
    waitForIdle()
    pressBack()
    waitForIdle()
    repeat(3) {
        if (!hasObject(By.text("My Impact History"))) scrollPage(Direction.UP)
    }
    text("My Impact History")
}


// Compose may replace accessibility nodes while a lazy list scrolls.
// Device gestures avoid retaining UiObject2 references across that update.
private fun UiDevice.scrollPage(direction: Direction) {
    val lower = displayHeight * 3 / 4
    val upper = displayHeight / 3
    if (direction == Direction.DOWN) swipe(displayWidth / 2, lower, displayWidth / 2, upper, 20)
    else swipe(displayWidth / 2, upper, displayWidth / 2, lower, 20)
    waitForIdle()
}
