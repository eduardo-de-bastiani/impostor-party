package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Language options for the game.
 */
enum class AppLanguage {
    PORTUGUESE,
    ENGLISH
}

/**
 * Theme mode options.
 */
enum class AppThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

/**
 * Game difficulty levels.
 */
enum class GameDifficulty {
    EASY,
    MEDIUM,
    HARD
}

/**
 * Game screens navigation state.
 */
enum class GameScreen {
    HOME,
    PLAYER_SETUP,
    CATEGORY_SELECT,
    GAME_SETTINGS,
    ROLE_REVEAL,
    IN_GAME,
    VOTING,
    RESULTS
}

/**
 * Player model for Room and game sessions.
 */
@Entity(tableName = "players")
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isSelected: Boolean = true,
    val orderIndex: Int = 0
)

/**
 * Word item with its associated hint for impostors.
 */
data class WordItem(
    val id: String,
    val wordPt: String,
    val hintPt: String,
    val wordEn: String,
    val hintEn: String,
    val difficulty: GameDifficulty = GameDifficulty.MEDIUM
) {
    fun getWord(language: AppLanguage): String = if (language == AppLanguage.PORTUGUESE) wordPt else wordEn
    fun getHint(language: AppLanguage): String = if (language == AppLanguage.PORTUGUESE) hintPt else hintEn
}

/**
 * Category data model with 20+ default categories and user custom categories.
 */
data class Category(
    val id: String,
    val namePt: String,
    val nameEn: String,
    val iconName: String = "category",
    val isCustom: Boolean = false
) {
    fun getName(language: AppLanguage): String = if (language == AppLanguage.PORTUGUESE) namePt else nameEn
}

/**
 * Player role assigned for a game round.
 */
data class PlayerRole(
    val player: Player,
    val isImpostor: Boolean,
    val secretWord: String,
    val hint: String?,
    val categoryName: String
)

/**
 * Configuration options chosen before starting a game.
 */
data class GameSettings(
    val impostorCount: Int = 1,
    val giveHintToImpostor: Boolean = true,
    val timerDurationSeconds: Int = 3, // Equalizer timer (0 for disabled)
    val totalRounds: Int = 3,
    val selectedCategoryIds: Set<String> = emptySet(),
    val difficulty: GameDifficulty = GameDifficulty.MEDIUM,
    val language: AppLanguage = AppLanguage.PORTUGUESE,
    val themeMode: AppThemeMode = AppThemeMode.DARK
)

/**
 * Information for tie alert modal during voting.
 */
data class TieAlertInfo(
    val countTiedPlayers: Int,
    val votesEachCount: Int,
    val tiebreakRound: Int = 1
)

/**
 * State for an ongoing game round.
 */
data class ActiveGame(
    val secretCategory: Category,
    val secretWord: WordItem,
    val roles: List<PlayerRole>,
    val currentRoleIndex: Int = 0,
    val currentRound: Int = 1,
    val startingPlayer: Player,
    val secretVotes: Map<Long, List<Long>> = emptyMap(), // Voter ID -> List of Suspect IDs
    val currentVoterIndex: Int = 0,
    val voteCandidates: List<Player> = emptyList(), // Candidates available for voting
    val tiebreakRound: Int = 0,
    val confirmedVoted: List<Player> = emptyList(),
    val tieAlertInfo: TieAlertInfo? = null,
    val noConsensusVictory: Boolean = false,
    val isCompleted: Boolean = false
)
