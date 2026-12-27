package com.brainwallet.tools.util

import com.brainwallet.data.model.Language
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class Wwc3LocaleHelperTest {

    @Test
    fun `Language find resolves regional and legacy tags accurately`() {
        assertEquals(Language.ENGLISH, Language.find(null))
        assertEquals(Language.ENGLISH, Language.find(""))
        assertEquals(Language.ROMANIAN, Language.find("ro"))
        assertEquals(Language.ROMANIAN, Language.find("ro-RO"))
        assertEquals(Language.INDONESIAN, Language.find("id"))
        assertEquals(Language.INDONESIAN, Language.find("in"))
        assertEquals(Language.PORTUGUESE, Language.find("pt"))
        assertEquals(Language.PORTUGUESE, Language.find("pt-BR"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.find("zh-CN"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.find("zh_Hans"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.find("zh-TW"))
        assertEquals(Language.SPANISH, Language.find("es-ES"))
    }

    @Test
    fun `toLocale maps Portuguese and Chinese variants cleanly`() {
        assertEquals(Locale("ro"), Language.ROMANIAN.toLocale())
        assertEquals(Locale("pt", "BR"), Language.PORTUGUESE.toLocale())
        assertEquals(Locale("zh", "CN"), Language.CHINESE_SIMPLIFIED.toLocale())
        assertEquals(Locale("zh", "TW"), Language.CHINESE_TRADITIONAL.toLocale())
        assertTrue(Language.INDONESIAN.toLocale().language in setOf("in", "id"))
    }
}
