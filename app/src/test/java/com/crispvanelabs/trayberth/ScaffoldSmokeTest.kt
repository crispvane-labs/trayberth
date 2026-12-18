package com.crispvanelabs.trayberth

import org.junit.Assert.assertEquals
import org.junit.Test

class ScaffoldSmokeTest {
    @Test
    fun buildConfigMatchesReleaseIdentity() {
        assertEquals("com.crispvanelabs.trayberth", BuildConfig.APPLICATION_ID)
        assertEquals("0.6.0", BuildConfig.VERSION_NAME)
        assertEquals(6, BuildConfig.VERSION_CODE)
    }
}
