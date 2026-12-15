package com.shilapi.xcertplay

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class E02DefaultProfileTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val preferences get() = context.getSharedPreferences("xcertplay_airplay", Context.MODE_PRIVATE)

    @Before fun clearPreferences() {
        preferences.edit().clear().commit()
    }

    @Test fun firstRunUsesAutomaticRoutingSixtyFpsAndAudibleCallsWithoutClearingPairing() {
        preferences.edit()
            .putInt("display_fps", 30)
            .putInt("media_audio_channel", 5)
            .putInt("navigation_audio_channel", 8)
            .putBoolean("audio_focus_enabled", false)
            .putBoolean("navigation_prompt_audio_focus", false)
            .putBoolean("call_media_output", false)
            .putBoolean("call_echo_cancellation", false)
            .putString("manual_hotspot_ssid", "saved hotspot")
            .putString("pairing_id", "saved phone")
            .commit()

        AirPlayPersistence.applyE02DefaultProfile(context)

        assertEquals(60, AirPlayPersistence.loadFps(context))
        assertEquals(0, AirPlayPersistence.loadMediaAudioChannel(context))
        assertEquals(0, AirPlayPersistence.loadNavigationAudioChannel(context))
        assertEquals(0, AirPlayPersistence.loadNavigationStreamType(context))
        assertTrue(AirPlayPersistence.loadAudioFocusEnabled(context))
        assertTrue(AirPlayPersistence.loadNavigationPromptAudioFocus(context))
        assertTrue(AirPlayPersistence.loadCallMediaOutput(context))
        assertTrue(AirPlayPersistence.loadCallEchoCancellation(context))
        assertEquals("saved hotspot", preferences.getString("manual_hotspot_ssid", null))
        assertEquals("saved phone", preferences.getString("pairing_id", null))
    }

    @Test fun profileMigrationRunsOnceAndDoesNotOverwriteLaterUserChanges() {
        AirPlayPersistence.applyE02DefaultProfile(context)
        AirPlayPersistence.saveFps(context, 45)
        AirPlayPersistence.saveCallMediaOutput(context, false)

        AirPlayPersistence.applyE02DefaultProfile(context)

        assertEquals(45, AirPlayPersistence.loadFps(context))
        assertFalse(AirPlayPersistence.loadCallMediaOutput(context))
    }
}
