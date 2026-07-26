package com.example.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Integration test that validates the integrity of words.json.
 * Uses Robolectric to access Android assets.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WordsJsonIntegrityTest {

    private lateinit var root: JSONObject

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val jsonStr = app.assets.open("words.json").bufferedReader().use { it.readText() }
        root = JSONObject(jsonStr)
    }

    @Test
    fun `words json contains 21 categories`() {
        val categories = root.getJSONArray("categories")
        assertEquals(
            "Expected 21 categories in words.json",
            21,
            categories.length()
        )
    }

    @Test
    fun `each category has exactly 45 words`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")
            if (words.length() != 45) {
                failures.add("Category '$catId' has ${words.length()} words (expected 45)")
            }
        }
        assertTrue(
            "Word count failures:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `each category has 15 EASY, 15 MEDIUM, and 15 HARD words`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")
            val counts = mutableMapOf("EASY" to 0, "MEDIUM" to 0, "HARD" to 0)

            for (j in 0 until words.length()) {
                val diff = words.getJSONObject(j).optString("difficulty", "MEDIUM")
                counts[diff] = (counts[diff] ?: 0) + 1
            }

            listOf("EASY", "MEDIUM", "HARD").forEach { diff ->
                if (counts[diff] != 15) {
                    failures.add("Category '$catId': $diff has ${counts[diff]} words (expected 15)")
                }
            }
        }
        assertTrue(
            "Difficulty count failures:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `all difficulty values are valid`() {
        val validDifficulties = setOf("EASY", "MEDIUM", "HARD")
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")

            for (j in 0 until words.length()) {
                val diff = words.getJSONObject(j).optString("difficulty", "MISSING")
                if (diff !in validDifficulties) {
                    val word = words.getJSONObject(j).optString("wordPt", "?")
                    failures.add("Category '$catId', word '$word': invalid difficulty '$diff'")
                }
            }
        }
        assertTrue(
            "Invalid difficulty values:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `no word or hint field is empty or blank`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()
        val fields = listOf("wordPt", "hintPt", "wordEn", "hintEn")

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")

            for (j in 0 until words.length()) {
                val wObj = words.getJSONObject(j)
                fields.forEach { field ->
                    val value = wObj.optString(field, "")
                    if (value.isBlank()) {
                        failures.add("Category '$catId', index $j: field '$field' is empty/blank")
                    }
                }
            }
        }
        assertTrue(
            "Empty/blank field failures:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `no Portuguese hint contains spaces (single word rule)`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")

            for (j in 0 until words.length()) {
                val wObj = words.getJSONObject(j)
                val hintPt = wObj.optString("hintPt", "")
                if (hintPt.contains(" ")) {
                    val wordPt = wObj.optString("wordPt", "?")
                    failures.add("Category '$catId': word '$wordPt' has multi-word hintPt '$hintPt'")
                }
            }
        }
        assertTrue(
            "Multi-word hints found (Portuguese):\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `no English hint contains spaces (single word rule)`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val catId = cat.getString("id")
            val words = cat.getJSONArray("words")

            for (j in 0 until words.length()) {
                val wObj = words.getJSONObject(j)
                val hintEn = wObj.optString("hintEn", "")
                if (hintEn.contains(" ")) {
                    val wordPt = wObj.optString("wordPt", "?")
                    failures.add("Category '$catId': word '$wordPt' has multi-word hintEn '$hintEn'")
                }
            }
        }
        assertTrue(
            "Multi-word hints found (English):\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `each category has required metadata fields`() {
        val categories = root.getJSONArray("categories")
        val failures = mutableListOf<String>()

        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            listOf("id", "namePt", "nameEn").forEach { field ->
                if (!cat.has(field) || cat.optString(field, "").isBlank()) {
                    failures.add("Category at index $i missing or blank field '$field'")
                }
            }
        }
        assertTrue(
            "Category metadata failures:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun `all category IDs are unique`() {
        val categories = root.getJSONArray("categories")
        val ids = mutableListOf<String>()
        for (i in 0 until categories.length()) {
            ids.add(categories.getJSONObject(i).getString("id"))
        }
        assertEquals(
            "Duplicate category IDs found: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}",
            ids.size,
            ids.toSet().size
        )
    }
}
