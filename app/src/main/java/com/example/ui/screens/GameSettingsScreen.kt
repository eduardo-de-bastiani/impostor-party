package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.GameDifficulty
import com.example.data.model.GameScreen
import com.example.ui.viewmodel.GameViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSettingsScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val players by viewModel.players.collectAsState()
    val lang = settings.language

    val activePlayersCount = players.count { it.isSelected }

    // Impostor limits logic
    val maxImpostorsAllowed = when {
        activePlayersCount <= 5 -> 1
        activePlayersCount in 6..8 -> 2
        else -> 3
    }

    // BUG 3 FIX: Sanitize impostorCount when player count changes
    LaunchedEffect(maxImpostorsAllowed) {
        if (settings.impostorCount > maxImpostorsAllowed) {
            viewModel.updateSettings(settings.copy(impostorCount = maxImpostorsAllowed))
        }
    }

    val startButtonInteractionSource = remember { MutableInteractionSource() }
    val isStartPressed by startButtonInteractionSource.collectIsPressedAsState()
    val startScale by animateFloatAsState(
        targetValue = if (isStartPressed) 0.95f else 1f,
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
                        text = if (lang == AppLanguage.PORTUGUESE) "REGRAS DA RODADA" else "ROUND RULES",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(GameScreen.CATEGORY_SELECT) }) {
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
                    onClick = {
                        val success = viewModel.startNewGame()
                        if (!success) {
                            // If invalid player or category count
                            viewModel.navigateTo(GameScreen.PLAYER_SETUP)
                        }
                    },
                    interactionSource = startButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .graphicsLayer {
                            scaleX = startScale
                            scaleY = startScale
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "COMEÇAR O JOGO!" else "START GAME!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Game Difficulty Option
            SettingCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SignalCellularAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "Dificuldade das Palavras" else "Words Difficulty",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val difficulties = listOf(
                            GameDifficulty.EASY to (if (lang == AppLanguage.PORTUGUESE) "Fácil" else "Easy"),
                            GameDifficulty.MEDIUM to (if (lang == AppLanguage.PORTUGUESE) "Médio" else "Medium"),
                            GameDifficulty.HARD to (if (lang == AppLanguage.PORTUGUESE) "Difícil" else "Hard")
                        )

                        difficulties.forEach { (diff, text) ->
                            val isSelected = settings.difficulty == diff
                            val containerColor = if (isSelected) {
                                when (diff) {
                                    GameDifficulty.EASY -> Color(0xFF388E3C)
                                    GameDifficulty.MEDIUM -> Color(0xFFF57C00)
                                    GameDifficulty.HARD -> Color(0xFFD32F2F)
                                }
                            } else MaterialTheme.colorScheme.surfaceVariant

                            val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                            Button(
                                onClick = { viewModel.updateSettings(settings.copy(difficulty = diff)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = containerColor,
                                    contentColor = contentColor
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = text,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Number of Impostors Option
            SettingCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Masks,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE) "Número de Impostores" else "Number of Impostors",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${settings.impostorCount}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Com $activePlayersCount jogadores selecionados, o máximo permitido é $maxImpostorsAllowed impostor(es)."
                        else
                            "With $activePlayersCount selected players, max allowed is $maxImpostorsAllowed impostor(s).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (count in 1..maxImpostorsAllowed) {
                            val isSelected = settings.impostorCount == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.updateSettings(settings.copy(impostorCount = count)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$count ${if (lang == AppLanguage.PORTUGUESE) "Impostor" else "Impostor"}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Impostor Hint Option
            SettingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE) "Dica para o Impostor" else "Hint for Impostor",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE)
                                    "O impostor recebe uma dica sobre a palavra secreta."
                                else
                                    "Impostor gets a hint about the secret word.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = settings.giveHintToImpostor,
                        onCheckedChange = { viewModel.updateSettings(settings.copy(giveHintToImpostor = it)) }
                    )
                }
            }

            // Equalizer Timer Option
            SettingCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE) "Timer de Igualdade" else "Equality Timer",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (settings.timerDurationSeconds > 0) "${settings.timerDurationSeconds}s" else "OFF",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }


                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Força todos a ficarem com o celular no mesmo tempo para ninguém adivinhar o impostor pelo tempo de leitura!"
                        else
                            "Forces everyone to hold the phone for the exact same duration so reading time won't betray the impostor!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val timerOptions = listOf(0, 3, 5, 8, 10)
                        timerOptions.forEach { duration ->
                            val isSelected = settings.timerDurationSeconds == duration
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.updateSettings(settings.copy(timerDurationSeconds = duration)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (duration == 0) "OFF" else "${duration}s",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}
