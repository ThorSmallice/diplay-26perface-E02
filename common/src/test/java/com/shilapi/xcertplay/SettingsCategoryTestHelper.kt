package com.shilapi.xcertplay

import org.robolectric.util.ReflectionHelpers

/** Opens implementation-only settings pages for focused control tests. */
internal fun openSettingsCategoryForTest(activity: DiPlayActivity, category: SettingsCategory) {
    ReflectionHelpers.callInstanceMethod<Unit>(
        activity,
        "openSettingsCategory",
        ReflectionHelpers.ClassParameter(SettingsCategory::class.java, category),
    )
}
