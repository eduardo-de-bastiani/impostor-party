package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.data.model.AppLanguage
import com.example.data.model.GameScreen
import com.example.data.model.Player
import com.example.ui.viewmodel.GameViewModel
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.ExperimentalFoundationApi
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyColumnState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PlayerSetupScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val players by viewModel.players.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val lang = settings.language
    val keyboardController = LocalSoftwareKeyboardController.current

    var newPlayerName by remember { mutableStateOf("") }
    val activePlayers = players.filter { it.isSelected }
    val isEnoughPlayers = activePlayers.size >= 3

    var localPlayers by remember { mutableStateOf(players) }

    LaunchedEffect(players) {
        val sizeChanged = players.size != localPlayers.size
        val selectionChanged = players.map { it.id to it.isSelected }.toSet() != localPlayers.map { it.id to it.isSelected }.toSet()
        val idsChanged = players.map { it.id }.toSet() != localPlayers.map { it.id }.toSet()

        if (sizeChanged || selectionChanged || idsChanged) {
            localPlayers = players
        }
    }

    val listState = rememberLazyListState()
    val reorderableState = rememberReorderableLazyColumnState(listState) { from, to ->
        localPlayers = localPlayers.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        viewModel.movePlayer(from.index, to.index)
    }

    val nextButtonInteractionSource = remember { MutableInteractionSource() }
    val isNextPressed by nextButtonInteractionSource.collectIsPressedAsState()
    val nextScale by animateFloatAsState(
        targetValue = if (isNextPressed) 0.95f else 1f,
        animationSpec = spring(), label = ""
    )

    val addButtonInteractionSource = remember { MutableInteractionSource() }
    val isAddPressed by addButtonInteractionSource.collectIsPressedAsState()
    val addScale by animateFloatAsState(
        targetValue = if (isAddPressed) 0.9f else 1f,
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
                        text = if (lang == AppLanguage.PORTUGUESE) "ADICIONAR JOGADORES" else "ADD PLAYERS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(GameScreen.HOME) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
                    onClick = { viewModel.navigateTo(GameScreen.CATEGORY_SELECT) },
                    enabled = isEnoughPlayers,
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
                        text = if (isEnoughPlayers) {
                            if (lang == AppLanguage.PORTUGUESE)
                                "PRÓXIMO: SELECIONAR CATEGORIAS"
                            else
                                "NEXT: SELECT CATEGORIES"
                        } else {
                            if (lang == AppLanguage.PORTUGUESE) "MÍNIMO DE 3 JOGADORES" else "MINIMUM 3 PLAYERS"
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
            // Information Banner on Pass-Phone Order
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhonelinkLock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "O celular passará na mão dos jogadores na exata ordem desta lista."
                        else
                            "The phone will be passed in the exact order of this list.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Add Player Text Field + Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newPlayerName,
                    onValueChange = { newPlayerName = it },
                    placeholder = {
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "Nome do jogador..." else "Player name...",
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words
                    )
                )

                Button(
                    onClick = {
                        if (newPlayerName.isNotBlank()) {
                            viewModel.addPlayer(newPlayerName)
                            newPlayerName = ""
                            keyboardController?.hide()
                        }
                    },
                    interactionSource = addButtonInteractionSource,
                    modifier = Modifier
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = addScale
                            scaleY = addScale
                        },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Players List
            if (localPlayers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Nenhum jogador adicionado ainda."
                        else
                            "No players added yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(localPlayers.size, key = { localPlayers[it].id }) { index ->
                        val player = localPlayers[index]
                        ReorderableItem(
                            state = reorderableState,
                            key = player.id
                        ) { isDragging ->
                            val zIndex = if (isDragging) 1f else 0f
                            PlayerRowItem(
                                player = player,
                                modifier = Modifier
                                    .zIndex(zIndex)
                                    .longPressDraggableHandle(),
                                isDragging = isDragging,
                                onToggleSelection = { viewModel.togglePlayerSelection(player.id) },
                                onDelete = { viewModel.deletePlayer(player) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRowItem(
    player: Player,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false,
    onToggleSelection: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggleSelection() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging) MaterialTheme.colorScheme.primaryContainer
            else if (player.isSelected) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag to reorder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(end = 8.dp)
                )
                Checkbox(
                    checked = player.isSelected,
                    onCheckedChange = { onToggleSelection() }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = player.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (player.isSelected)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}
