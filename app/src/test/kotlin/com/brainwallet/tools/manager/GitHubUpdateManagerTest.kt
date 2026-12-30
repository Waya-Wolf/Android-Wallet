package com.brainwallet.tools.manager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateManagerTest {

    @Test
    fun `repository constants point to Waya-Wolf Android-Wallet`() {
        assertEquals("Waya-Wolf", GitHubUpdateManager.REPO_OWNER)
        assertEquals("Android-Wallet", GitHubUpdateManager.REPO_NAME)
        assertEquals("https://github.com/Waya-Wolf/Android-Wallet", GitHubUpdateManager.REPO_WEB_URL)
    }

    @Test
    fun `parseVersionManifestJson parses manifest cleanly`() {
        val json = """
            {
              "versionCode": 202506364,
              "versionName": "v4.14.0-beta4",
              "tag": "WW3-Wallet-beta4",
              "apkUrl": "https://github.com/Waya-Wolf/Android-Wallet/releases/download/WW3-Wallet-beta4/WW3-Wallet-beta4.apk",
              "apkSizeBytes": 75303961,
              "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
              "notes": "Auto-update test release"
            }
        """.trimIndent()

        val parsed = GitHubUpdateManager.parseVersionManifestJson(json)
        assertNotNull(parsed)
        assertEquals(202506364, parsed!!.versionCode)
        assertEquals("WW3-Wallet-beta4", parsed.tagName)
        assertEquals(75303961L, parsed.apkSizeBytes)
        assertTrue(parsed.apkUrl.endsWith("WW3-Wallet-beta4.apk"))
    }

    @Test
    fun `parseGitHubReleaseJson selects apk asset and extracts versionCode and digest`() {
        val releaseJson = """
            {
              "tag_name": "WW3-Wallet-beta4",
              "name": "WW3 Wallet Beta 4",
              "html_url": "https://github.com/Waya-Wolf/Android-Wallet/releases/tag/WW3-Wallet-beta4",
              "body": "Changelog\nversionCode: 202506364",
              "assets": [
                {
                  "name": "README.txt",
                  "browser_download_url": "https://example.com/readme.txt",
                  "size": 100
                },
                {
                  "name": "WW3-Wallet-beta4.apk",
                  "browser_download_url": "https://github.com/Waya-Wolf/Android-Wallet/releases/download/WW3-Wallet-beta4/WW3-Wallet-beta4.apk",
                  "size": 75000000,
                  "digest": "sha256:abcdef0123456789"
                }
              ]
            }
        """.trimIndent()

        val parsed = GitHubUpdateManager.parseGitHubReleaseJson(releaseJson)
        assertNotNull(parsed)
        assertEquals(202506364, parsed!!.versionCode)
        assertEquals("abcdef0123456789", parsed.sha256)
        assertTrue(parsed.apkUrl.endsWith("WW3-Wallet-beta4.apk"))
    }

    @Test
    fun `selectBestUpdate ignores same or older version and picks newest candidate`() {
        val current = GitHubReleaseInfo(
            versionCode = 202506363,
            versionName = "v4.14.0-beta3",
            tagName = "WW3-Wallet-beta3",
            apkUrl = "https://example.com/beta3.apk"
        )
        val newer = GitHubReleaseInfo(
            versionCode = 202506364,
            versionName = "v4.14.0-beta4",
            tagName = "WW3-Wallet-beta4",
            apkUrl = "https://example.com/beta4.apk"
        )
        assertNull(GitHubUpdateManager.selectBestUpdate(202506363, "v4.14.0-beta3", current, null))

        val picked = GitHubUpdateManager.selectBestUpdate(202506363, "v4.14.0-beta3", current, newer)
        assertNotNull(picked)
        assertEquals(202506364, picked!!.versionCode)
    }
}
