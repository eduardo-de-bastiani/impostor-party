package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.components.DeveloperBadge
import com.example.ui.components.HoldToRevealCard
import com.example.ui.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleRevealScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val activeGame by viewModel.activeGame.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val lang = settings.language

    val game = activeGame ?: return
    val currentRole = game.roles.getOrNull(game.currentRoleIndex) ?: return
    val totalPlayers = game.roles.size
    val isLastPlayer = game.currentRoleIndex == totalPlayers - 1

    var showExitDialog by remember { mutableStateOf(false) }

    // Button interaction source and scale for press feedback
    val buttonInteractionSource = remember { MutableInteractionSource() }
    val isButtonPressed by buttonInteractionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nextButtonPressScale"
    )

    // Equalizer Timer State - EXPLICITLY KEYED to game.currentRoleIndex
    val equalizerSeconds = settings.timerDurationSeconds
    var isHoldingCard by remember { mutableStateOf(false) }
    var holdProgress by remember(game.currentRoleIndex) { mutableFloatStateOf(if (equalizerSeconds <= 0) 1f else 0f) }
    var timerCompleted by remember(game.currentRoleIndex) { mutableStateOf(equalizerSeconds <= 0) }


    // Increment progress while holding card
    LaunchedEffect(isHoldingCard, game.currentRoleIndex) {
        if (isHoldingCard && !timerCompleted && equalizerSeconds > 0) {
            val totalSteps = equalizerSeconds * 20 // 20 updates per sec
            val stepTime = 1000L / 20
            while (holdProgress < 1f && isHoldingCard) {
                delay(stepTime)
                holdProgress = (holdProgress + (1f / totalSteps)).coerceAtMost(1f)
            }
            if (holdProgress >= 1f) {
                timerCompleted = true
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = holdProgress,
        label = "timerProgressAnimation"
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
                        text = "${game.currentRoleIndex + 1} / $totalPlayers",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                actions = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Game",
                            tint = MaterialTheme.colorScheme.error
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Button with internal horizontal progress bar fill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Internal Progress Fill Bar
                    if (!timerCompleted && animatedProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        )
                    } else if (timerCompleted) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    // Clickable Button Surface
                    Button(
                        onClick = {
                            if (timerCompleted) {
                                viewModel.advanceRoleCard()
                            }
                        },
                        enabled = timerCompleted,
                        interactionSource = buttonInteractionSource,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = buttonScale
                                scaleY = buttonScale
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        elevation = null
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isLastPlayer) {
                                    if (lang == AppLanguage.PORTUGUESE) "INICIAR RODADA" else "START ROUND"
                                } else {
                                    if (lang == AppLanguage.PORTUGUESE) "PRÓXIMO JOGADOR" else "NEXT PLAYER"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isLastPlayer) Icons.Default.PlayArrow else Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                        }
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
            // Target Player Header near top
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.PORTUGUESE) "VEZ DE:" else "TURN OF:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = currentRole.player.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Interactive Card perfectly centered in remaining middle space
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                HoldToRevealCard(
                    role = currentRole,
                    language = lang,
                    onHoldingChanged = { holding ->
                        isHoldingCard = holding
                    }
                )
            }
        }
    }

    // Exit Game Modal
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = if (lang == AppLanguage.PORTUGUESE) "Cancelar Rodada?" else "Cancel Round?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (lang == AppLanguage.PORTUGUESE)
                        "Deseja realmente voltar ao menu principal?"
                    else
                        "Are you sure you want to return to main menu?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    viewModel.cancelGame()
                }) {
                    Text(
                        if (lang == AppLanguage.PORTUGUESE) "Sair" else "Exit",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(if (lang == AppLanguage.PORTUGUESE) "Continuar" else "Continue")
                }
            }
        )
    }
}

