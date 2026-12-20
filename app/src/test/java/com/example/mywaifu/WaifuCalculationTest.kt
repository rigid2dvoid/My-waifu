package com.example.mywaifu

import com.example.mywaifu.data.model.PlayerDataJson
import com.example.mywaifu.data.repository.WaifuRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WaifuCalculationTest {

    @Test
    fun testTierCalculation() {
        // Dummy repo context null test logic for pure helper methods
        val repo = WaifuRepository(FakeContext())
        assertEquals("bebas halu", repo.getTier(0))
        assertEquals("setia", repo.getTier(1))
        assertEquals("wibu", repo.getTier(2))
        assertEquals("raja harem", repo.getTier(3))
        assertEquals("raja harem", repo.getTier(5))
        assertEquals("karbit pemula", repo.getTier(6))
        assertEquals("karbit pemula", repo.getTier(10))
        assertEquals("karbit asli", repo.getTier(11))
        assertEquals("karbit asli", repo.getTier(15))
        assertEquals("sesepuh karbit", repo.getTier(16))
        assertEquals("sesepuh karbit", repo.getTier(20))
        assertEquals("dewa anime", repo.getTier(21))
        assertEquals("dewa anime", repo.getTier(30))
    }

    @Test
    fun testUniqueWordCountAndPunctuation() {
        val repo = WaifuRepository(FakeContext())

        // Repeating punctuation and duplicate words
        val text = "Saya suka dia!! Karena dia sangat cantik... Cantik sekali!"
        // Cleaned: "saya suka dia karena dia sangat cantik cantik sekali"
        // Unique words: "saya", "suka", "dia", "karena", "sangat", "cantik", "sekali" -> 7 unique words
        val uniqueCount = repo.calculateUniqueWordCount(text)
        assertEquals(7, uniqueCount)

        val score = repo.calculateScorePerWaifu(uniqueCount)
        assertEquals(70, score)
    }

    @Test
    fun testJsonFormat() {
        val json = Json { prettyPrint = true }
        val testData = PlayerDataJson(
            playerName = "WibuMaster",
            waifuCount = 2,
            tier = "wibu",
            hallucinationScore = 140,
            perWaifu = emptyList()
        )
        val serialized = json.encodeToString(testData)
        assertTrue(serialized.contains("\"player_name\": \"WibuMaster\""))
        assertTrue(serialized.contains("\"waifu_count\": 2"))
        assertTrue(serialized.contains("\"tier\": \"wibu\""))
        assertTrue(serialized.contains("\"hallucination_score\": 140"))
    }

    private class FakeContext : android.content.ContextWrapper(null) {
        override fun getSharedPreferences(name: String?, mode: Int): android.content.SharedPreferences {
            return FakeSharedPreferences()
        }
    }

    private class FakeSharedPreferences : android.content.SharedPreferences {
        override fun getAll(): MutableMap<String, *> = mutableMapOf<String, Any>()
        override fun getString(key: String?, defValue: String?): String? = defValue
        override fun getStringSet(key: String?, defValue: MutableSet<String>?): MutableSet<String>? = defValue
        override fun getInt(key: String?, defValue: Int): Int = defValue
        override fun getLong(key: String?, defValue: Long): Long = defValue
        override fun getFloat(key: String?, defValue: Float): Float = defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = defValue
        override fun contains(key: String?): Boolean = false
        override fun edit(): android.content.SharedPreferences.Editor = FakeEditor()
        override fun registerOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }

    private class FakeEditor : android.content.SharedPreferences.Editor {
        override fun putString(key: String?, value: String?): android.content.SharedPreferences.Editor = this
        override fun putStringSet(key: String?, values: MutableSet<String>?): android.content.SharedPreferences.Editor = this
        override fun putInt(key: String?, value: Int): android.content.SharedPreferences.Editor = this
        override fun putLong(key: String?, value: Long): android.content.SharedPreferences.Editor = this
        override fun putFloat(key: String?, value: Float): android.content.SharedPreferences.Editor = this
        override fun putBoolean(key: String?, value: Boolean): android.content.SharedPreferences.Editor = this
        override fun remove(key: String?): android.content.SharedPreferences.Editor = this
        override fun clear(): android.content.SharedPreferences.Editor = this
        override fun apply() {}
        override fun commit(): Boolean = true
    }
}
