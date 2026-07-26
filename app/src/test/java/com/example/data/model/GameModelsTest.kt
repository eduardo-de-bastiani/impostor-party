package com.example.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for data model classes — pure JUnit.
 */
class GameModelsTest {

    // ── WordItem ───────────────────────────────────────────────────────

    @Test
    fun `WordItem getWord returns Portuguese when language is PORTUGUESE`() {
        val word = WordItem(
            id = "test",
            wordPt = "Gato",
            hintPt = "Bigode",
            wordEn = "Cat",
            hintEn = "Whiskers"
        )
        assertEquals("Gato", word.getWord(AppLanguage.PORTUGUESE))
    }

    @Test
    fun `WordItem getWord returns English when language is ENGLISH`() {
        val word = WordItem(
            id = "test",
            wordPt = "Gato",
            hintPt = "Bigode",
            wordEn = "Cat",
            hintEn = "Whiskers"
        )
        assertEquals("Cat", word.getWord(AppLanguage.ENGLISH))
    }

    @Test
    fun `WordItem getHint returns Portuguese when language is PORTUGUESE`() {
        val word = WordItem(
            id = "test",
            wordPt = "Gato",
            hintPt = "Bigode",
            wordEn = "Cat",
            hintEn = "Whiskers"
        )
        assertEquals("Bigode", word.getHint(AppLanguage.PORTUGUESE))
    }

    @Test
    fun `WordItem getHint returns English when language is ENGLISH`() {
        val word = WordItem(
            id = "test",
            wordPt = "Gato",
            hintPt = "Bigode",
            wordEn = "Cat",
            hintEn = "Whiskers"
        )
        assertEquals("Whiskers", word.getHint(AppLanguage.ENGLISH))
    }

    @Test
    fun `WordItem default difficulty is MEDIUM`() {
        val word = WordItem(
            id = "test",
            wordPt = "Test",
            hintPt = "Test",
            wordEn = "Test",
            hintEn = "Test"
        )
        assertEquals(GameDifficulty.MEDIUM, word.difficulty)
    }

    // ── Category ───────────────────────────────────────────────────────

    @Test
    fun `Category getName returns Portuguese when language is PORTUGUESE`() {
        val cat = Category(
            id = "animals",
            namePt = "Animais",
            nameEn = "Animals"
        )
        assertEquals("Animais", cat.getName(AppLanguage.PORTUGUESE))
    }

    @Test
    fun `Category getName returns English when language is ENGLISH`() {
        val cat = Category(
            id = "animals",
            namePt = "Animais",
            nameEn = "Animals"
        )
        assertEquals("Animals", cat.getName(AppLanguage.ENGLISH))
    }

    @Test
    fun `Category isCustom defaults to false`() {
        val cat = Category(
            id = "test",
            namePt = "Teste",
            nameEn = "Test"
        )
        assertFalse(cat.isCustom)
    }

    // ── GameSettings ──────────────────────────────────────────────────

    @Test
    fun `GameSettings defaults are correct`() {
        val settings = GameSettings()
        assertEquals(1, settings.impostorCount)
        assertTrue(settings.giveHintToImpostor)
        assertEquals(3, settings.timerDurationSeconds)
        assertEquals(3, settings.totalRounds)
        assertTrue(settings.selectedCategoryIds.isEmpty())
        assertEquals(GameDifficulty.MEDIUM, settings.difficulty)
        assertEquals(AppLanguage.PORTUGUESE, settings.language)
        assertEquals(AppThemeMode.DARK, settings.themeMode)
    }

    // ── PlayerRole ────────────────────────────────────────────────────

    @Test
    fun `PlayerRole preserves player data`() {
        val player = Player(id = 42, name = "Alice", isSelected = true, orderIndex = 0)
        val role = PlayerRole(
            player = player,
            isImpostor = false,
            secretWord = "Telescópio",
            hint = null,
            categoryName = "Ciência"
        )
        assertEquals(42L, role.player.id)
        assertEquals("Alice", role.player.name)
        assertEquals("Telescópio", role.secretWord)
        assertNull(role.hint)
    }

    // ── Player ────────────────────────────────────────────────────────

    @Test
    fun `Player defaults are correct`() {
        val player = Player(name = "Bob")
        assertEquals(0L, player.id)
        assertTrue(player.isSelected)
        assertEquals(0, player.orderIndex)
    }

    // ── ActiveGame ────────────────────────────────────────────────────

    @Test
    fun `ActiveGame defaults are correct`() {
        val cat = Category("c", "C", "C")
        val word = WordItem("w", "W", "H", "W", "H")
        val player = Player(id = 1, name = "P1")
        val role = PlayerRole(player, false, "W", null, "C")

        val game = ActiveGame(
            secretCategory = cat,
            secretWord = word,
            roles = listOf(role),
            startingPlayer = player
        )
        assertEquals(0, game.currentRoleIndex)
        assertEquals(1, game.currentRound)
        assertTrue(game.secretVotes.isEmpty())
        assertEquals(0, game.currentVoterIndex)
        assertTrue(game.voteCandidates.isEmpty())
        assertEquals(0, game.tiebreakRound)
        assertTrue(game.confirmedVoted.isEmpty())
        assertNull(game.tieAlertInfo)
        assertFalse(game.noConsensusVictory)
        assertFalse(game.isCompleted)
    }
}
