package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Category
import com.example.data.model.GameDifficulty
import com.example.data.model.GameScreen
import com.example.data.model.WordItem
import com.example.ui.viewmodel.GameViewModel


import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val lang = settings.language

    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }

    val allCategories = viewModel.getAllAvailableCategories()
    val filteredCategories = allCategories.filter {
        it.getName(lang).contains(searchQuery, ignoreCase = true)
    }

    val selectedCatIds = settings.selectedCategoryIds
    val activeCount = selectedCatIds.size
    val isCategorySelected = selectedCatIds.isNotEmpty()

    val nextButtonInteractionSource = remember { MutableInteractionSource() }
    val isNextPressed by nextButtonInteractionSource.collectIsPressedAsState()
    val nextScale by animateFloatAsState(
        targetValue = if (isNextPressed) 0.95f else 1f,
        animationSpec = spring(), label = ""
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "CATEGORIAS ($activeCount)" else "CATEGORIES ($activeCount)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(GameScreen.PLAYER_SETUP) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Category",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(GameScreen.GAME_SETTINGS) },
                    enabled = isCategorySelected,
                    interactionSource = nextButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .graphicsLayer {
                            scaleX = nextScale
                            scaleY = nextScale
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = if (isCategorySelected) {
                            if (lang == AppLanguage.PORTUGUESE) "PRÓXIMO: REGRAS E TIMER" else "NEXT: RULES & TIMER"
                        } else {
                            if (lang == AppLanguage.PORTUGUESE) "SELECIONE UMA CATEGORIA" else "SELECT A CATEGORY"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize()
        ) {
            // Search Bar & Quick Action Controls
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "Buscar categoria..." else "Search category...",
                        fontSize = 14.sp
                    )
                },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { viewModel.selectAllCategories() }) {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "Selecionar Todas" else "Select All",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }


                TextButton(onClick = { viewModel.clearAllCategories() }) {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "Limpar Seleção" else "Clear All",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grid of Categories
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCategories, key = { it.id }) { category ->
                    val isSelected = selectedCatIds.contains(category.id)
                    val wordCount = viewModel.getCategoryWords(category.id).size

                    CategoryGridCard(
                        category = category,
                        isSelected = isSelected,
                        wordCount = wordCount,
                        language = lang,
                        onClick = { viewModel.toggleCategorySelection(category.id) },
                        onEditClick = if (category.isCustom) {
                            { categoryToEdit = category }
                        } else null
                    )
                }
            }
        }
    }

    // Dialog for creating custom category & words
    if (showCreateDialog) {
        CustomCategoryDialog(
            language = lang,
            existingCategory = null,
            initialWords = emptyList(),
            onDismiss = { showCreateDialog = false },
            onSave = { name, wordsByDiff ->
                viewModel.addCustomCategoryWithWords(name, wordsByDiff)
                showCreateDialog = false
            }
        )
    }

    // Dialog for editing custom category
    categoryToEdit?.let { category ->
        val words = viewModel.getCategoryWords(category.id)
        CustomCategoryDialog(
            language = lang,
            existingCategory = category,
            initialWords = words,
            onDismiss = { categoryToEdit = null },
            onSave = { name, wordsByDiff ->
                viewModel.updateCustomCategoryWithWords(category.id, name, wordsByDiff)
                categoryToEdit = null
            },
            onDelete = {
                viewModel.deleteCustomCategory(category.id)
                categoryToEdit = null
            }
        )
    }
}

@Composable
private fun CategoryGridCard(
    category: Category,
    isSelected: Boolean,
    wordCount: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp)
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onEditClick != null) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Category",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onClick() }
                    )
                }
            }

            Column {
                Text(
                    text = category.getName(language),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = "$wordCount ${if (language == AppLanguage.PORTUGUESE) "palavras" else "words"}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CustomCategoryDialog(
    language: AppLanguage,
    existingCategory: Category? = null,
    initialWords: List<WordItem> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (String, Map<GameDifficulty, List<Pair<String, String>>>) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val isEditing = existingCategory != null
    var categoryName by remember { mutableStateOf(existingCategory?.getName(language) ?: "") }
    var wordsInputEasy by remember {
        mutableStateOf(
            initialWords.filter { it.difficulty == GameDifficulty.EASY }
                .joinToString("\n") { "${it.getWord(language)}, ${it.getHint(language)}" }
        )
    }
    var wordsInputMedium by remember {
        mutableStateOf(
            initialWords.filter { it.difficulty == GameDifficulty.MEDIUM }
                .joinToString("\n") { "${it.getWord(language)}, ${it.getHint(language)}" }
        )
    }
    var wordsInputHard by remember {
        mutableStateOf(
            initialWords.filter { it.difficulty == GameDifficulty.HARD }
                .joinToString("\n") { "${it.getWord(language)}, ${it.getHint(language)}" }
        )
    }
    var selectedTab by remember { mutableStateOf(GameDifficulty.MEDIUM) }

    val keyboardController = LocalSoftwareKeyboardController.current

    fun parseWords(input: String): List<Pair<String, String>> {
        return input.lines().mapNotNull { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) null
            else {
                val parts = trimmed.split(",")
                if (parts.size >= 2 && parts[0].trim().isNotBlank()) {
                    Pair(parts[0].trim(), parts[1].trim())
                } else if (parts.size == 1 && parts[0].trim().isNotBlank()) {
                    Pair(parts[0].trim(), parts[0].trim())
                } else null
            }
        }
    }

    val parsedEasy = remember(wordsInputEasy) { parseWords(wordsInputEasy) }
    val parsedMedium = remember(wordsInputMedium) { parseWords(wordsInputMedium) }
    val parsedHard = remember(wordsInputHard) { parseWords(wordsInputHard) }

    val totalWords = parsedEasy.size + parsedMedium.size + parsedHard.size
    val isValid = categoryName.isNotBlank() && totalWords >= 3

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) {
                    if (language == AppLanguage.PORTUGUESE) "Editar Categoria" else "Edit Category"
                } else {
                    if (language == AppLanguage.PORTUGUESE) "Criar Categoria" else "Create Category"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    label = { Text(if (language == AppLanguage.PORTUGUESE) "Nome da Categoria" else "Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        GameDifficulty.EASY to (if (language == AppLanguage.PORTUGUESE) "Fácil" else "Easy"),
                        GameDifficulty.MEDIUM to (if (language == AppLanguage.PORTUGUESE) "Médio" else "Medium"),
                        GameDifficulty.HARD to (if (language == AppLanguage.PORTUGUESE) "Difícil" else "Hard")
                    )
                    tabs.forEach { (diff, label) ->
                        val isSelected = selectedTab == diff
                        TextButton(
                            onClick = { selectedTab = diff },
                            modifier = Modifier.weight(1f).background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val currentInput = when (selectedTab) {
                    GameDifficulty.EASY -> wordsInputEasy
                    GameDifficulty.MEDIUM -> wordsInputMedium
                    GameDifficulty.HARD -> wordsInputHard
                }
                val onCurrentInputChange: (String) -> Unit = { newValue ->
                    when (selectedTab) {
                        GameDifficulty.EASY -> wordsInputEasy = newValue
                        GameDifficulty.MEDIUM -> wordsInputMedium = newValue
                        GameDifficulty.HARD -> wordsInputHard = newValue
                    }
                }

                OutlinedTextField(
                    value = currentInput,
                    onValueChange = onCurrentInputChange,
                    label = { Text(if (language == AppLanguage.PORTUGUESE) "Palavra, Dica (1 por linha)" else "Word, Hint (1 per line)") },
                    placeholder = {
                        Text(
                            text = if (language == AppLanguage.PORTUGUESE) "Pizza, Queijo\nHambúrguer, Carne" else "Pizza, Cheese\nBurger, Meat",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        keyboardController?.hide()
                        val result = mapOf(
                            GameDifficulty.EASY to parsedEasy,
                            GameDifficulty.MEDIUM to parsedMedium,
                            GameDifficulty.HARD to parsedHard
                        )
                        onSave(categoryName, result)
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(if (language == AppLanguage.PORTUGUESE) "Salvar" else "Save")
            }
        },
        dismissButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isEditing && onDelete != null) {
                    TextButton(
                        onClick = {
                            keyboardController?.hide()
                            onDelete()
                        }
                    ) {
                        Text(
                            text = if (language == AppLanguage.PORTUGUESE) "Deletar" else "Delete",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(if (language == AppLanguage.PORTUGUESE) "Cancelar" else "Cancel")
                }
            }
        }
    )
}
