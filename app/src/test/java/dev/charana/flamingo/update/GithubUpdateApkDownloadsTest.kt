package dev.charana.flamingo.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GithubUpdateApkDownloadsTest {
    @Test
    fun sanitizesPathCharactersAndForcesApkExtension() {
        val sanitizedName =
            sanitizeUpdateApkDisplayName(
                "folder/release\\candidate.APK",
                FLAMINGO_UPDATE_APK_CACHE_NAME,
            )

        assertEquals("folder_release_candidate.apk", sanitizedName)
    }

    @Test
    fun removesUnsafeCharactersAndLimitsLength() {
        val sanitizedName =
            sanitizeUpdateApkDisplayName(
                "<>:\"/\\|?*\u0000" + "a".repeat(200),
                FLAMINGO_UPDATE_APK_CACHE_NAME,
            )

        assertFalse(sanitizedName.any { character -> character.isISOControl() })
        assertFalse(sanitizedName.any { character -> character in "<>:\"/\\|?*" })
        assertTrue(sanitizedName.length <= 120)
        assertTrue(sanitizedName.endsWith(".apk"))
    }

    @Test
    fun usesFallbackForBlankOrPunctuationOnlyName() {
        assertEquals(
            FLAMINGO_UPDATE_APK_CACHE_NAME,
            sanitizeUpdateApkDisplayName(" ... ", FLAMINGO_UPDATE_APK_CACHE_NAME),
        )
    }
}
