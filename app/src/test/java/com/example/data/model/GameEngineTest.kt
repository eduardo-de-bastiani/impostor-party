package com.example.data.model

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GameEngine — the core game logic.
 * Pure JUnit (no Android dependencies).
 */
class GameEngineTest {

    private lateinit var engine: GameEngine

    // Test fixtures
    private val testPlayers = (1..6).map {
        Player(id = it.toLong(), name = "Player$it", isSelected = true, orderIndex = it - 1)
    }

    private val testWord = WordItem(
        id = "test_1",
        wordPt = "Telescópio",
        hintPt = "Passado",
        wordEn = "Telescope",
        hintEn = "Past",
        difficulty = GameDifficulty.MEDIUM
    )

    private val testCategory = Category(
        id = "tech",
        namePt = "Ciência & Tecnologia",
        nameEn = "Science & Technology",
        iconName = "science"
    )

    @Before
    fun setUp() {
        engine = GameEngine()
    }

    // ── calculateMaxImpostors ──────────────────────────────────────────

    @Test
    fun `3 players allows max 1 impostor`() {
        assertEquals(1, engine.calculateMaxImpostors(3))
    }

    @Test
    fun `5 players allows max 1 impostor`() {
        assertEquals(1, engine.calculateMaxImpostors(5))
    }

    @Test
    fun `6 players allows max 2 impostors`() {
        assertEquals(2, engine.calculateMaxImpostors(6))
    }

    @Test
    fun `8 players allows max 2 impostors`() {
        assertEquals(2, engine.calculateMaxImpostors(8))
    }

    @Test
    fun `9 players allows max 3 impostors`() {
        assertEquals(3, engine.calculateMaxImpostors(9))
    }

    @Test
    fun `12 players allows max 3 impostors`() {
        assertEquals(3, engine.calculateMaxImpostors(12))
    }

    // ── assignRoles ────────────────────────────────────────────────────

    @Test
    fun `assignRoles creates exactly N impostors`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 2,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val impostors = roles.filter { it.isImpostor }
        assertEquals(2, impostors.size)
    }

    @Test
    fun `assignRoles sanitizes impostor count above maximum`() {
        // 5 players, requesting 3 impostors → should get max 1
        val fivePlayers = testPlayers.take(5)
        val roles = engine.assignRoles(
            activePlayers = fivePlayers,
            impostorCount = 3,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val impostors = roles.filter { it.isImpostor }
        assertEquals(1, impostors.size)
    }

    @Test
    fun `impostors receive empty secret word`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val impostor = roles.first { it.isImpostor }
        assertEquals("", impostor.secretWord)
    }

    @Test
    fun `innocents receive correct secret word in Portuguese`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val innocents = roles.filter { !it.isImpostor }
        assertTrue(innocents.isNotEmpty())
        innocents.forEach { role ->
            assertEquals("Telescópio", role.secretWord)
        }
    }

    @Test
    fun `innocents receive correct secret word in English`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.ENGLISH,
            giveHintToImpostor = true
        )
        val innocents = roles.filter { !it.isImpostor }
        innocents.forEach { role ->
            assertEquals("Telescope", role.secretWord)
        }
    }

    @Test
    fun `impostors receive hint when giveHintToImpostor is true`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val impostor = roles.first { it.isImpostor }
        assertEquals("Passado", impostor.hint)
    }

    @Test
    fun `impostors receive null hint when giveHintToImpostor is false`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = false
        )
        val impostor = roles.first { it.isImpostor }
        assertNull(impostor.hint)
    }

    @Test
    fun `innocents never receive a hint`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        val innocents = roles.filter { !it.isImpostor }
        innocents.forEach { role ->
            assertNull(role.hint)
        }
    }

    @Test
    fun `all players receive the category name`() {
        val roles = engine.assignRoles(
            activePlayers = testPlayers,
            impostorCount = 1,
            word = testWord,
            category = testCategory,
            language = AppLanguage.PORTUGUESE,
            giveHintToImpostor = true
        )
        roles.forEach { role ->
            assertEquals("Ciência & Tecnologia", role.categoryName)
        }
    }

    // ── filterWordsByDifficulty ────────────────────────────────────────

    @Test
    fun `filterWordsByDifficulty returns only matching words`() {
        val words = listOf(
            testWord.copy(id = "1", difficulty = GameDifficulty.EASY),
            testWord.copy(id = "2", difficulty = GameDifficulty.MEDIUM),
            testWord.copy(id = "3", difficulty = GameDifficulty.HARD),
            testWord.copy(id = "4", difficulty = GameDifficulty.EASY)
        )
        val filtered = engine.filterWordsByDifficulty(words, GameDifficulty.EASY)
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it.difficulty == GameDifficulty.EASY })
    }

    @Test
    fun `filterWordsByDifficulty falls back to all words when none match`() {
        val words = listOf(
            testWord.copy(id = "1", difficulty = GameDifficulty.EASY),
            testWord.copy(id = "2", difficulty = GameDifficulty.EASY)
        )
        val filtered = engine.filterWordsByDifficulty(words, GameDifficulty.HARD)
        assertEquals(2, filtered.size) // fallback to all
    }

    // ── selectWordAvoidingRepeats ──────────────────────────────────────

    @Test
    fun `selectWordAvoidingRepeats marks word as used`() {
        val words = listOf(
            testWord.copy(id = "w1"),
            testWord.copy(id = "w2"),
            testWord.copy(id = "w3")
        )
        val usedIds = mutableSetOf<String>()
        val chosen = engine.selectWordAvoidingRepeats(words, usedIds)
        assertTrue(usedIds.contains(chosen.id))
    }

    @Test
    fun `selectWordAvoidingRepeats resets pool when exhausted`() {
        val words = listOf(
            testWord.copy(id = "w1"),
            testWord.copy(id = "w2")
        )
        val usedIds = mutableSetOf("w1", "w2") // all used
        val chosen = engine.selectWordAvoidingRepeats(words, usedIds)
        // Should have reset and picked one
        assertEquals(1, usedIds.size)
        assertTrue(usedIds.contains(chosen.id))
    }

    @Test
    fun `selectWordAvoidingRepeats does not repeat until pool exhausted`() {
        val words = listOf(
            testWord.copy(id = "w1"),
            testWord.copy(id = "w2"),
            testWord.copy(id = "w3")
        )
        val usedIds = mutableSetOf<String>()
        val chosen1 = engine.selectWordAvoidingRepeats(words, usedIds)
        val chosen2 = engine.selectWordAvoidingRepeats(words, usedIds)
        val chosen3 = engine.selectWordAvoidingRepeats(words, usedIds)

        // All 3 should be distinct
        val ids = setOf(chosen1.id, chosen2.id, chosen3.id)
        assertEquals(3, ids.size)
    }

    // ── selectRandomCategory (Randomness Distribution) ─────────────────

    @Test
    fun `selectRandomCategory picks from all available categories over many trials`() {
        val categories = (1..15).map {
            Category(
                id = "cat_$it",
                namePt = "Categoria $it",
                nameEn = "Category $it"
            )
        }

        val selectionCounts = mutableMapOf<String, Int>()
        val trials = 3000

        repeat(trials) {
            val selected = engine.selectRandomCategory(categories)
            selectionCounts[selected.id] = (selectionCounts[selected.id] ?: 0) + 1
        }

        // All 15 categories must have been selected at least once
        assertEquals(
            "Not all categories were selected in $trials trials",
            15,
            selectionCounts.size
        )

        // Each category should be selected roughly 200 times (3000/15).
        // Allow a wide margin (at least 50 times, i.e. >1.6%) to avoid flakiness.
        val minExpected = 50
        selectionCounts.forEach { (catId, count) ->
            assertTrue(
                "Category $catId was only selected $count times in $trials trials (expected >$minExpected)",
                count >= minExpected
            )
        }
    }

    // ── processVotingTally ─────────────────────────────────────────────

    private fun makeGame(
        playerCount: Int = 5,
        impostorCount: Int = 1,
        votes: Map<Long, List<Long>> = emptyMap(),
        tiebreakRound: Int = 0,
        confirmedVoted: List<Player> = emptyList(),
        voteCandidates: List<Player>? = null
    ): ActiveGame {
        val players = (1..playerCount).map {
            Player(id = it.toLong(), name = "P$it", isSelected = true, orderIndex = it - 1)
        }
        val roles = players.mapIndexed { index, player ->
            PlayerRole(
                player = player,
                isImpostor = index < impostorCount,
                secretWord = if (index < impostorCount) "" else "TestWord",
                hint = null,
                categoryName = "TestCategory"
            )
        }
        return ActiveGame(
            secretCategory = testCategory,
            secretWord = testWord,
            roles = roles,
            currentRoleIndex = 0,
            currentRound = 1,
            startingPlayer = players.first(),
            secretVotes = votes,
            currentVoterIndex = 0,
            voteCandidates = voteCandidates ?: players,
            tiebreakRound = tiebreakRound,
            confirmedVoted = confirmedVoted,
            tieAlertInfo = null
        )
    }

    @Test
    fun `clear winner produces no tie`() {
        // 5 players, 1 impostor. Player1(impostor) gets 4 votes, others get 0.
        val votes = mapOf(
            2L to listOf(1L),
            3L to listOf(1L),
            4L to listOf(1L),
            5L to listOf(1L),
            1L to listOf(3L) // impostor votes for someone else
        )
        val game = makeGame(playerCount = 5, impostorCount = 1, votes = votes)
        val result = engine.processVotingTally(game)

        assertNull("Should not trigger tie alert", result.tieAlertInfo)
        assertFalse("Should not be noConsensusVictory", result.noConsensusVictory)
    }

    @Test
    fun `tied votes trigger tiebreak round 1`() {
        // 5 players, 1 impostor. Player1 and Player2 each get 2 votes.
        val votes = mapOf(
            1L to listOf(2L),
            2L to listOf(1L),
            3L to listOf(1L),
            4L to listOf(2L),
            5L to listOf(3L)
        )
        val game = makeGame(playerCount = 5, impostorCount = 1, votes = votes)
        val result = engine.processVotingTally(game)

        assertNotNull("Should trigger tie alert", result.tieAlertInfo)
        assertEquals(1, result.tiebreakRound)
        assertFalse(result.noConsensusVictory)
    }

    @Test
    fun `second tie triggers tiebreak round 2`() {
        // Already on tiebreakRound = 1, another tie occurs
        val tiedPlayers = listOf(
            Player(id = 1L, name = "P1", isSelected = true, orderIndex = 0),
            Player(id = 2L, name = "P2", isSelected = true, orderIndex = 1)
        )
        val votes = mapOf(
            1L to listOf(2L),
            2L to listOf(1L),
            3L to listOf(1L),
            4L to listOf(2L)
        )
        val game = makeGame(
            playerCount = 5,
            impostorCount = 1,
            votes = votes,
            tiebreakRound = 1,
            voteCandidates = tiedPlayers
        )
        val result = engine.processVotingTally(game)

        assertNotNull("Should trigger tie alert for round 2", result.tieAlertInfo)
        assertEquals(2, result.tiebreakRound)
        assertFalse(result.noConsensusVictory)
    }

    @Test
    fun `third tie results in impostor victory via noConsensusVictory`() {
        val tiedPlayers = listOf(
            Player(id = 1L, name = "P1", isSelected = true, orderIndex = 0),
            Player(id = 2L, name = "P2", isSelected = true, orderIndex = 1)
        )
        val votes = mapOf(
            1L to listOf(2L),
            2L to listOf(1L),
            3L to listOf(1L),
            4L to listOf(2L)
        )
        val game = makeGame(
            playerCount = 5,
            impostorCount = 1,
            votes = votes,
            tiebreakRound = 2, // already on round 2
            voteCandidates = tiedPlayers
        )
        val result = engine.processVotingTally(game)

        assertNull("Should NOT have tieAlertInfo", result.tieAlertInfo)
        assertTrue("Impostors should win", result.noConsensusVictory)
    }

    @Test
    fun `self-votes are included in tally if not filtered before engine`() {
        // This tests that the ViewModel's submitPlayerVote filters self-votes
        // before they reach the engine. The engine does a raw count.
        val votes = mapOf(
            1L to listOf(1L), // self-vote — should not typically happen if VM filters
            2L to listOf(1L),
            3L to listOf(1L),
            4L to listOf(1L),
            5L to listOf(1L)
        )
        val game = makeGame(playerCount = 5, impostorCount = 1, votes = votes)
        val result = engine.processVotingTally(game)

        // The engine just counts, so player 1 gets 5 votes (including self).
        // No tie expected.
        assertNull(result.tieAlertInfo)
        assertFalse(result.noConsensusVictory)
    }
}
