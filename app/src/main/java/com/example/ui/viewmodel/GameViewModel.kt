package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val playerDao = db.playerDao()
    val gameEngine = GameEngine()

    val players: StateFlow<List<Player>> = playerDao.getAllPlayers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(GameScreen.HOME)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _settings = MutableStateFlow(
        GameSettings(
            selectedCategoryIds = emptySet()
        )
    )
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGame?>(null)
    val activeGame: StateFlow<ActiveGame?> = _activeGame.asStateFlow()

    private val _customCategories = MutableStateFlow<List<Category>>(emptyList())
    val customCategories: StateFlow<List<Category>> = _customCategories.asStateFlow()

    private val _customWordsMap = MutableStateFlow<Map<String, List<WordItem>>>(emptyMap())
    val customWordsMap: StateFlow<Map<String, List<WordItem>>> = _customWordsMap.asStateFlow()

    private var standardCategories: List<Category> = emptyList()
    private var standardWordsMap: Map<String, List<WordItem>> = emptyMap()

    // Word tracking is now managed by gameEngine

    private val prefs = application.getSharedPreferences("impostor_custom_cats_pref", Context.MODE_PRIVATE)

    private fun JSONArray.mapObjects(transform: (JSONObject) -> Unit) {
        for (i in 0 until length()) transform(getJSONObject(i))
    }

    init {
        viewModelScope.launch {
            playerDao.deleteAllPlayers()
        }
        loadWordsFromJson()
        loadCustomCategories()
    }

    private fun loadWordsFromJson() {
        try {
            val jsonStr = getApplication<Application>().assets.open("words.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonStr)
            val catsArray = root.getJSONArray("categories")
            val newCats = mutableListOf<Category>()
            val newWordsMap = mutableMapOf<String, List<WordItem>>()

            for (i in 0 until catsArray.length()) {
                val catObj = catsArray.getJSONObject(i)
                val id = catObj.getString("id")
                newCats.add(
                    Category(
                        id = id,
                        namePt = catObj.getString("namePt"),
                        nameEn = catObj.getString("nameEn"),
                        iconName = catObj.optString("iconName", "category")
                    )
                )

                val wordsArray = catObj.getJSONArray("words")
                val wordItems = mutableListOf<WordItem>()
                for (j in 0 until wordsArray.length()) {
                    val wObj = wordsArray.getJSONObject(j)
                    val diffStr = wObj.optString("difficulty", "MEDIUM")
                    val diff = try { GameDifficulty.valueOf(diffStr) } catch(e: Exception) { GameDifficulty.MEDIUM }
                    wordItems.add(
                        WordItem(
                            id = "${id}_$j",
                            wordPt = wObj.getString("wordPt"),
                            hintPt = wObj.getString("hintPt"),
                            wordEn = wObj.optString("wordEn", wObj.getString("wordPt")),
                            hintEn = wObj.optString("hintEn", wObj.getString("hintPt")),
                            difficulty = diff
                        )
                    )
                }
                newWordsMap[id] = wordItems
            }
            if (newCats.isNotEmpty()) {
                standardCategories = newCats
                standardWordsMap = newWordsMap
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadCustomCategories() {
        val json = prefs.getString("custom_cats_data", null) ?: return
        try {
            val jsonArray = JSONArray(json)
            val catList = mutableListOf<Category>()
            val wordMap = mutableMapOf<String, List<WordItem>>()

            jsonArray.mapObjects { obj ->
                val catId = obj.getString("id")
                val name = obj.getString("name")
                catList.add(Category(catId, name, name, "star", isCustom = true))

                val wordItems = mutableListOf<WordItem>()
                obj.getJSONArray("words").mapObjects { wObj ->
                    val diffStr = wObj.optString("diff", GameDifficulty.MEDIUM.name)
                    val diff = try { GameDifficulty.valueOf(diffStr) } catch (e: Exception) { GameDifficulty.MEDIUM }
                    wordItems.add(WordItem("cw_${catId}_${wordItems.size}", wObj.getString("word"), wObj.getString("hint"), wObj.getString("word"), wObj.getString("hint"), diff))
                }
                wordMap[catId] = wordItems
            }
            _customCategories.value = catList
            _customWordsMap.value = wordMap
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveCustomCategories() {
        try {
            val jsonArray = JSONArray()
            _customCategories.value.forEach { cat ->
                val obj = JSONObject()
                obj.put("id", cat.id)
                obj.put("name", cat.namePt)
                val wordsList = _customWordsMap.value[cat.id] ?: emptyList()
                val wordsArray = JSONArray()
                wordsList.forEach { w ->
                    val wObj = JSONObject()
                    wObj.put("word", w.wordPt)
                    wObj.put("hint", w.hintPt)
                    wObj.put("diff", w.difficulty.name)
                    wordsArray.put(wObj)
                }
                obj.put("words", wordsArray)
                jsonArray.put(obj)
            }
            prefs.edit().putString("custom_cats_data", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun navigateTo(screen: GameScreen) {
        _currentScreen.value = screen
    }

    fun setLanguage(language: AppLanguage) {
        _settings.update { it.copy(language = language) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _settings.update { it.copy(themeMode = mode) }
    }

    fun addPlayer(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val currentCount = players.value.size
            playerDao.insertPlayer(Player(name = name.trim(), isSelected = true, orderIndex = currentCount))
        }
    }

    fun togglePlayerSelection(playerId: Long) {
        viewModelScope.launch {
            val player = players.value.find { it.id == playerId }
            if (player != null) {
                playerDao.updatePlayerSelection(player.id, !player.isSelected)
            }
        }
    }

    fun deletePlayer(player: Player) {
        viewModelScope.launch {
            playerDao.deletePlayer(player)
        }
    }

    fun movePlayer(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val currentList = players.value.toMutableList()
            if (fromIndex in currentList.indices && toIndex in currentList.indices) {
                val moved = currentList.removeAt(fromIndex)
                currentList.add(toIndex, moved)
                currentList.forEachIndexed { index, player ->
                    playerDao.updatePlayer(player.copy(orderIndex = index))
                }
            }
        }
    }

    fun updateSettings(newSettings: GameSettings) {
        _settings.value = newSettings
    }

    fun toggleCategorySelection(categoryId: String) {
        _settings.update { current ->
            val set = current.selectedCategoryIds.toMutableSet()
            if (set.contains(categoryId)) {
                set.remove(categoryId)
            } else {
                set.add(categoryId)
            }
            current.copy(selectedCategoryIds = set)
        }
    }

    fun selectAllCategories() {
        val allIds = getAllAvailableCategories().map { it.id }.toSet()
        _settings.update { it.copy(selectedCategoryIds = allIds) }
    }

    fun clearAllCategories() {
        _settings.update { it.copy(selectedCategoryIds = emptySet()) }
    }

    fun addCustomCategoryWithWords(categoryName: String, wordsByDifficulty: Map<GameDifficulty, List<Pair<String, String>>>) {
        if (categoryName.isBlank() || wordsByDifficulty.values.all { it.isEmpty() }) return
        val catId = "custom_${System.currentTimeMillis()}"
        val newCategory = Category(catId, categoryName, categoryName, "star", isCustom = true)
        
        val wordItems = mutableListOf<WordItem>()
        var idx = 0
        wordsByDifficulty.forEach { (diff, list) ->
            list.forEach { (w, h) ->
                wordItems.add(WordItem("cw_${catId}_${idx++}", w, h, w, h, diff))
            }
        }

        _customCategories.update { it + newCategory }
        _customWordsMap.update { map ->
            val mutable = map.toMutableMap()
            mutable[catId] = wordItems
            mutable
        }

        saveCustomCategories()

        // Auto select the new custom category
        toggleCategorySelection(catId)
    }

    fun updateCustomCategoryWithWords(categoryId: String, categoryName: String, wordsByDifficulty: Map<GameDifficulty, List<Pair<String, String>>>) {
        if (categoryId.isBlank() || categoryName.isBlank() || wordsByDifficulty.values.all { it.isEmpty() }) return
        
        val wordItems = mutableListOf<WordItem>()
        var idx = 0
        wordsByDifficulty.forEach { (diff, list) ->
            list.forEach { (w, h) ->
                wordItems.add(WordItem("cw_${categoryId}_${idx++}", w, h, w, h, diff))
            }
        }

        _customCategories.update { list ->
            list.map { if (it.id == categoryId) it.copy(namePt = categoryName, nameEn = categoryName) else it }
        }
        _customWordsMap.update { map ->
            val mutable = map.toMutableMap()
            mutable[categoryId] = wordItems
            mutable
        }
        saveCustomCategories()
    }

    fun deleteCustomCategory(categoryId: String) {
        _customCategories.update { list -> list.filter { it.id != categoryId } }
        _customWordsMap.update { map ->
            val mutable = map.toMutableMap()
            mutable.remove(categoryId)
            mutable
        }
        _settings.update { current ->
            val set = current.selectedCategoryIds.toMutableSet()
            set.remove(categoryId)
            current.copy(selectedCategoryIds = set)
        }
        saveCustomCategories()
    }

    fun getAllAvailableCategories(): List<Category> {
        return standardCategories + _customCategories.value
    }

    fun getCategoryWords(categoryId: String): List<WordItem> {
        if (_customWordsMap.value.containsKey(categoryId)) {
            return _customWordsMap.value[categoryId] ?: emptyList()
        }
        return standardWordsMap[categoryId] ?: emptyList()
    }

    fun startNewGame(): Boolean {
        val activePlayers = players.value.filter { it.isSelected }
        if (activePlayers.size < 3) return false

        val availableCats = getAllAvailableCategories()
        val chosenCatIds = settings.value.selectedCategoryIds
        val poolCats = availableCats.filter { chosenCatIds.contains(it.id) }

        if (poolCats.isEmpty()) return false

        val randomCategory = gameEngine.selectRandomCategory(poolCats)
        val chosenCatId = randomCategory.id

        // Get words matching category AND difficulty
        val allCategoryWords = getCategoryWords(chosenCatId)
        val wordSubset = gameEngine.filterWordsByDifficulty(allCategoryWords, settings.value.difficulty)
        val randomWord = gameEngine.selectWordAvoidingRepeats(wordSubset)

        val roles = gameEngine.assignRoles(
            activePlayers = activePlayers,
            impostorCount = settings.value.impostorCount,
            word = randomWord,
            category = randomCategory,
            language = settings.value.language,
            giveHintToImpostor = settings.value.giveHintToImpostor
        )

        val startingPlayer = activePlayers.random()
        val allPlayerModels = roles.map { it.player }

        _activeGame.value = ActiveGame(
            secretCategory = randomCategory,
            secretWord = randomWord,
            roles = roles,
            currentRoleIndex = 0,
            currentRound = 1,
            startingPlayer = startingPlayer,
            secretVotes = emptyMap(),
            currentVoterIndex = 0,
            voteCandidates = allPlayerModels,
            tiebreakRound = 0,
            tieAlertInfo = null
        )

        _currentScreen.value = GameScreen.ROLE_REVEAL
        return true
    }

    fun advanceRoleCard() {
        val game = _activeGame.value ?: return
        if (game.currentRoleIndex + 1 < game.roles.size) {
            _activeGame.value = game.copy(currentRoleIndex = game.currentRoleIndex + 1)
        } else {
            _currentScreen.value = GameScreen.IN_GAME
        }
    }

    fun submitPlayerVote(voterId: Long, selectedSuspectIds: List<Long>) {
        val game = _activeGame.value ?: return
        val filteredSuspects = selectedSuspectIds.filter { it != voterId }
        val newVotes = game.secretVotes.toMutableMap()
        newVotes[voterId] = filteredSuspects

        if (game.currentVoterIndex + 1 < game.roles.size) {
            _activeGame.value = game.copy(
                secretVotes = newVotes,
                currentVoterIndex = game.currentVoterIndex + 1
            )
        } else {
            processVotingTally(game.copy(secretVotes = newVotes))
        }
    }

    private fun processVotingTally(game: ActiveGame) {
        val result = gameEngine.processVotingTally(game)
        _activeGame.value = result
        _currentScreen.value = GameScreen.RESULTS
    }

    fun dismissTieAlertAndStartRevote() {
        val game = _activeGame.value ?: return
        _activeGame.value = game.copy(
            tieAlertInfo = null,
            currentVoterIndex = 0,
            secretVotes = emptyMap()
        )
    }

    fun resetVotingForNewGame() {
        val game = _activeGame.value ?: return
        _activeGame.value = game.copy(
            secretVotes = emptyMap(),
            currentVoterIndex = 0,
            voteCandidates = game.roles.map { it.player },
            tiebreakRound = 0,
            tieAlertInfo = null,
            confirmedVoted = emptyList()
        )
    }

    fun cancelGame() {
        _activeGame.value = null
        _currentScreen.value = GameScreen.HOME
    }
}
