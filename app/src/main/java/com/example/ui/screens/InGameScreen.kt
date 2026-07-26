package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.GameScreen
import com.example.ui.components.DeveloperBadge
import com.example.ui.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InGameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val activeGame by viewModel.activeGame.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val lang = settings.language

    val game = activeGame ?: return

    var showRulesModal by remember { mutableStateOf(false) }

    // Discussion Timer
    var secondsElapsed by remember { mutableIntStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(true) }

    val endButtonInteractionSource = remember { MutableInteractionSource() }
    val isEndPressed by endButtonInteractionSource.collectIsPressedAsState()
    val endScale by animateFloatAsState(
        targetValue = if (isEndPressed) 0.95f else 1f,
        animationSpec = spring(), label = ""
    )

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000L)
            secondsElapsed += 1
        }
    }

    val minutes = secondsElapsed / 60
    val secs = secondsElapsed % 60
    val timeFormatted = String.format("%02d:%02d", minutes, secs)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "EM JOGO" else "IN GAME",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(onClick = { showRulesModal = true }) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Rules")
                    }
                    IconButton(onClick = { viewModel.cancelGame() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Central Single "Fim de Jogo" Button
                Button(
                    onClick = {
                        viewModel.resetVotingForNewGame()
                        viewModel.navigateTo(GameScreen.VOTING)
                    },
                    interactionSource = endButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = endScale
                            scaleY = endScale
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HowToVote,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "FIM DE JOGO / IR PARA VOTAÇÃO" else "END GAME / GO TO VOTING",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                DeveloperBadge(language = lang, compact = true, fontSize = 12.sp)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Secret Category Badge
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "CATEGORIA DA RODADA:" else "ROUND CATEGORY:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = game.secretCategory.getName(lang).uppercase(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Highlighted First Speaker Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(38.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "QUEM COMEÇA A DICA:" else "FIRST TO GIVE HINT:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = game.startingPlayer.name,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Siga no sentido horário dando 1 dica por pessoa sem ser óbvio demais!"
                        else
                            "Go clockwise giving 1 hint per person without being too obvious!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Round Discussion Timer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeFormatted,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (lang == AppLanguage.PORTUGUESE) "Tempo de Discussão" else "Discussion Time",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    // Rules Help Dialog
    if (showRulesModal) {
        AlertDialog(
            onDismissRequest = { showRulesModal = false },
            title = {
                Text(if (lang == AppLanguage.PORTUGUESE) "Como Jogar?" else "How to Play?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    if (lang == AppLanguage.PORTUGUESE)
                        "1. Cada jogador fala UMA palavra/dica sobre a palavra secreta.\n\n" +
                        "2. Civis: dê dicas sutis para o impostor não descobrir a palavra!\n\n" +
                        "3. Impostor: finja que sabe a palavra e invente uma dica convincente!"
                    else
                        "1. Each player says ONE word/hint related to the secret word.\n\n" +
                        "2. Civilians: give subtle hints so the impostor won't guess the word!\n\n" +
                        "3. Impostor: pretend you know the word and give a believable hint!"
                )
            },
            confirmButton = {
                TextButton(onClick = { showRulesModal = false }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

