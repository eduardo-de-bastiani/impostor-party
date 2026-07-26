package com.example.data.model

/**
 * Pure game logic engine — no Android dependencies.
 * Extracted from GameViewModel for testability.
 */
class GameEngine {

    private val _usedWordIds = mutableSetOf<String>()

    /**
     * Calculates the maximum number of impostors allowed based on player count.
     */
    fun calculateMaxImpostors(playerCount: Int): Int = when {
        playerCount <= 5 -> 1
        playerCount in 6..8 -> 2
        else -> 3
    }

    /**
     * Filters words by difficulty with fallback to all words.
     */
    fun filterWordsByDifficulty(
        words: List<WordItem>,
        difficulty: GameDifficulty
    ): List<WordItem> {
        val filtered = words.filter { it.difficulty == difficulty }
        return if (filtered.isNotEmpty()) filtered else words
    }

    /**
     * Selects a word from the pool avoiding repeats.
     * Resets the used set when the pool is exhausted.
     * Returns the chosen word.
     */
    fun selectWordAvoidingRepeats(
        pool: List<WordItem>,
        usedIds: MutableSet<String> = _usedWordIds
    ): WordItem {
        val available = pool.filter { !usedIds.contains(it.id) }
        val effectivePool = if (available.isEmpty()) {
            usedIds.clear()
            pool
        } else {
            available
        }
        val chosen = effectivePool.random()
        usedIds.add(chosen.id)
        return chosen
    }

    /**
     * Assigns roles to players for a game round.
     */
    fun assignRoles(
        activePlayers: List<Player>,
        impostorCount: Int,
        word: WordItem,
        category: Category,
        language: AppLanguage,
        giveHintToImpostor: Boolean
    ): List<PlayerRole> {
        val maxAllowed = calculateMaxImpostors(activePlayers.size)
        val actualImpostorCount = impostorCount.coerceAtMost(maxAllowed).coerceAtLeast(1)

        val indices = activePlayers.indices.toList().shuffled()
        val impostorIndices = indices.take(actualImpostorCount).toSet()

        return activePlayers.mapIndexed { index, player ->
            val isImp = impostorIndices.contains(index)
            PlayerRole(
                player = player,
                isImpostor = isImp,
                secretWord = if (isImp) "" else word.getWord(language),
                hint = if (isImp && giveHintToImpostor) word.getHint(language) else null,
                categoryName = category.getName(language)
            )
        }
    }

    /**
     * Selects a random category from the pool.
     */
    fun selectRandomCategory(pool: List<Category>): Category {
        return pool.random()
    }

    /**
     * Processes the voting tally and returns an updated ActiveGame.
     */
    fun processVotingTally(game: ActiveGame): ActiveGame {
        val n = game.roles.count { it.isImpostor }
        val candidatesPool =
            if (game.voteCandidates.isEmpty()) game.roles.map { it.player }
            else game.voteCandidates

        // Tally votes for each candidate in pool
        val voteCounts = candidatesPool.associateWith { candidate ->
            game.secretVotes.values.sumOf { votesList ->
                if (votesList.contains(candidate.id)) 1 as Int else 0
            }
        }

        // Sort descending by vote count
        val sortedList = voteCounts.entries.sortedByDescending { it.value }

        // How many slots remain to fill
        val slotsToFill = n - game.confirmedVoted.size

        // Check tie at cutoff
        val cutoffRankIndex = slotsToFill - 1
        var isTie = false
        var tiedValue = 0

        if (cutoffRankIndex >= 0 && sortedList.size > slotsToFill) {
            val cutoffScore = sortedList[cutoffRankIndex].value
            val nextScore = sortedList[cutoffRankIndex + 1].value
            if (cutoffScore == nextScore) {
                isTie = true
                tiedValue = cutoffScore
            }
        }

        return if (isTie) {
            if (game.tiebreakRound < 2) {
                val tiedCandidates = sortedList.filter { it.value == tiedValue }.map { it.key }
                val confirmedAboveTie = sortedList
                    .filter { it.value > tiedValue }
                    .take(cutoffRankIndex)
                    .map { it.key }
                val allConfirmed = game.confirmedVoted + confirmedAboveTie

                val nextRound = game.tiebreakRound + 1
                val tieInfo = TieAlertInfo(
                    countTiedPlayers = tiedCandidates.size,
                    votesEachCount = tiedValue,
                    tiebreakRound = nextRound
                )
                game.copy(
                    tieAlertInfo = tieInfo,
                    voteCandidates = tiedCandidates,
                    confirmedVoted = allConfirmed,
                    tiebreakRound = nextRound,
                    noConsensusVictory = false
                )
            } else {
                // 3rd tie → impostors win
                game.copy(
                    tieAlertInfo = null,
                    noConsensusVictory = true
                )
            }
        } else {
            game.copy(
                tieAlertInfo = null,
                noConsensusVictory = false
            )
        }
    }

    fun clearUsedWords() {
        _usedWordIds.clear()
    }
}
