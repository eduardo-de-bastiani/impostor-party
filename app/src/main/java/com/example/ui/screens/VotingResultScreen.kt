package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
fun VotingResultScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val activeGame by viewModel.activeGame.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val lang = settings.language

    val game = activeGame ?: return
    val impostorRoles = game.roles.filter { it.isImpostor }
    val realImpostorIds = impostorRoles.map { it.player.id }.toSet()
    val impostorCount = impostorRoles.size
    val secretWord = game.secretWord.getWord(lang)

    // Check if secret individual voting is still in progress
    val isVotingInProgress = game.secretVotes.size < game.roles.size

    // Stage 1 Reveal State (Most Voted Players)
    var isStage1CountdownActive by remember { mutableStateOf(false) }
    var stage1CountdownValue by remember { mutableIntStateOf(3) }
    var isStage1Revealed by remember { mutableStateOf(false) }

    // Stage 2 Reveal State (Real Impostors)
    var isStage2CountdownActive by remember { mutableStateOf(false) }
    var stage2CountdownValue by remember { mutableIntStateOf(3) }
    var isFinalRevealed by remember { mutableStateOf(false) }

    val primaryButtonInteractionSource = remember { MutableInteractionSource() }
    val isPrimaryPressed by primaryButtonInteractionSource.collectIsPressedAsState()
    val primaryScale by animateFloatAsState(
        targetValue = if (isPrimaryPressed) 0.95f else 1f,
        animationSpec = spring(), label = ""
    )

    // Stage 1 Countdown Timer
    LaunchedEffect(isStage1CountdownActive) {
        if (isStage1CountdownActive) {
            stage1CountdownValue = 3
            delay(1000L)
            stage1CountdownValue = 2
            delay(1000L)
            stage1CountdownValue = 1
            delay(1000L)
            isStage1CountdownActive = false
            isStage1Revealed = true
        }
    }

    // Stage 2 Countdown Timer
    LaunchedEffect(isStage2CountdownActive) {
        if (isStage2CountdownActive) {
            stage2CountdownValue = 3
            delay(1000L)
            stage2CountdownValue = 2
            delay(1000L)
            stage2CountdownValue = 1
            delay(1000L)
            isStage2CountdownActive = false
            isFinalRevealed = true
        }
    }

    // Animated Scale for Countdown
    val countdownNumber = if (isStage1CountdownActive) stage1CountdownValue else stage2CountdownValue
    val isAnyCountdownActive = isStage1CountdownActive || isStage2CountdownActive

    val scaleAnim by animateFloatAsState(
        targetValue = if (isAnyCountdownActive) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "countdownScale"
    )

    // Calculate Top Voted Players across secret votes
    val candidatePool = if (game.voteCandidates.isNotEmpty()) game.voteCandidates else game.roles.map { it.player }
    val voteCounts = candidatePool.associateWith { candidate ->
        game.secretVotes.values.sumOf { votesList -> if (votesList.contains(candidate.id)) 1 else 0 }
    }
    val topVotedPlayers = if (game.confirmedVoted.isNotEmpty()) {
        val slotsRemaining = (impostorCount - game.confirmedVoted.size).coerceAtLeast(0)
        val tiebreakWinners = voteCounts.entries
            .sortedByDescending { it.value }
            .take(slotsRemaining)
            .map { it.key }
        game.confirmedVoted + tiebreakWinners
    } else {
        voteCounts.entries
            .sortedByDescending { it.value }
            .take(impostorCount)
            .map { it.key }
    }
    val topVotedIds = topVotedPlayers.map { it.id }.toSet()

    // Non-impostors win ONLY if ALL real impostors were discovered by top votes
    val isVictory = if (game.noConsensusVictory) false else topVotedIds.containsAll(realImpostorIds)

    val tieInfo = game.tieAlertInfo

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isVotingInProgress) {
                            if (lang == AppLanguage.PORTUGUESE) "VOTAÇÃO SECRETA" else "SECRET VOTING"
                        } else if (tieInfo != null && isStage1Revealed) {
                            if (lang == AppLanguage.PORTUGUESE) "EMPATE NA VOTAÇÃO" else "VOTE TIE"
                        } else {
                            if (lang == AppLanguage.PORTUGUESE) "REVELAÇÃO FINAL" else "FINAL REVEAL"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(GameScreen.HOME) }) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = "Home")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            if (isFinalRevealed) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val success = viewModel.startNewGame()
                            if (!success) viewModel.navigateTo(GameScreen.HOME)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE) "JOGAR NOVAMENTE" else "PLAY AGAIN",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.navigateTo(GameScreen.HOME) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "MENU PRINCIPAL" else "MAIN MENU",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DeveloperBadge(language = lang, compact = true, fontSize = 12.sp)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        if (isAnyCountdownActive) {
            // 3-SECOND COUNTDOWN DISPLAY
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "PREPAREM-SE..." else "GET READY...",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .scale(scaleAnim)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$countdownNumber",
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    Text(
                        text = if (isStage1CountdownActive) {
                            if (lang == AppLanguage.PORTUGUESE) "Contando os votos do grupo..." else "Tallying group votes..."
                        } else {
                            if (lang == AppLanguage.PORTUGUESE) "Revelando o Impostor verdadeiro..." else "Revealing the real Impostor..."
                        },
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (isVotingInProgress) {
            // SECRET PASS-THE-PHONE INDIVIDUAL VOTING PHASE
            val currentVoter = game.roles[game.currentVoterIndex].player
            var selectedSuspectIds by remember(game.currentVoterIndex, game.tiebreakRound) {
                mutableStateOf<Set<Long>>(emptySet())
            }

            val slotsToFill = if (game.tiebreakRound > 0 && game.confirmedVoted.isNotEmpty()) {
                (impostorCount - game.confirmedVoted.size).coerceAtLeast(1)
            } else {
                impostorCount
            }
            val isSelectionComplete = selectedSuspectIds.size == slotsToFill

            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE) "VOTAÇÃO DE:" else "VOTE BY:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentVoter.name.uppercase(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (slotsToFill > 1) {
                                    if (lang == AppLanguage.PORTUGUESE) "Selecione $slotsToFill suspeitos em segredo" else "Select $slotsToFill suspects in secret"
                                } else {
                                    if (lang == AppLanguage.PORTUGUESE) "Selecione 1 suspeito em segredo" else "Select 1 suspect in secret"
                                },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(candidatePool.filter { it.id != currentVoter.id }) { candidate ->
                    val isSelected = selectedSuspectIds.contains(candidate.id)
                    val canSelectMore = selectedSuspectIds.size < slotsToFill
                    val isEnabled = if (slotsToFill == 1) true else (isSelected || canSelectMore)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = isEnabled) {
                                if (slotsToFill == 1) {
                                    if (isSelected) {
                                        selectedSuspectIds = emptySet()
                                    } else {
                                        selectedSuspectIds = setOf(candidate.id)
                                    }
                                } else {
                                    if (isSelected) {
                                        selectedSuspectIds = selectedSuspectIds - candidate.id
                                    } else if (canSelectMore) {
                                        selectedSuspectIds = selectedSuspectIds + candidate.id
                                    }
                                }
                            }
                            .then(
                                if (isSelected) Modifier.border(
                                    width = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(16.dp)
                                ) else Modifier
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else if (!isEnabled)
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                            else
                                MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (isSelected)
                                        MaterialTheme.colorScheme.primary
                                    else if (!isEnabled)
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = candidate.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isEnabled && !isSelected)
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (slotsToFill > 1) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        if (checked && canSelectMore) {
                                            selectedSuspectIds = selectedSuspectIds + candidate.id
                                        } else if (!checked) {
                                            selectedSuspectIds = selectedSuspectIds - candidate.id
                                        }
                                    },
                                    enabled = isEnabled
                                )
                            } else {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) {
                                            selectedSuspectIds = emptySet()
                                        } else {
                                            selectedSuspectIds = setOf(candidate.id)
                                        }
                                    },
                                    enabled = true
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))

                    var isSubmitting by remember(game.currentVoterIndex, game.tiebreakRound) {
                        mutableStateOf(false)
                    }
                    val isLastVoter = game.currentVoterIndex + 1 == game.roles.size

                    Button(
                        onClick = {
                            if (!isSubmitting) {
                                isSubmitting = true
                                viewModel.submitPlayerVote(currentVoter.id, selectedSuspectIds.toList())
                            }
                        },
                        enabled = isSelectionComplete && !isSubmitting,
                        interactionSource = primaryButtonInteractionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .graphicsLayer {
                                scaleX = primaryScale
                                scaleY = primaryScale
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLastVoter) Icons.Default.CheckCircle else Icons.Default.ArrowForward,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isSelectionComplete) {
                                    if (isLastVoter) {
                                        if (lang == AppLanguage.PORTUGUESE) "APURAR VOTOS" else "TALLY VOTES"
                                    } else {
                                        if (lang == AppLanguage.PORTUGUESE) "PRÓXIMO JOGADOR" else "NEXT PLAYER"
                                    }
                                } else {
                                    if (lang == AppLanguage.PORTUGUESE) "SELECIONE OS SUSPEITOS" else "SELECT SUSPECTS"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

        } else if (tieInfo != null && isStage1Revealed) {
            // DEDICATED VOTE TIE SCREEN (Replaces Final Reveal on Tie)
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "EMPATE NA VOTAÇÃO!" else "VOTE TIE!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = when (tieInfo.tiebreakRound) {
                                1 -> if (lang == AppLanguage.PORTUGUESE) "1º desempate (2 desempates restantes)" else "1st revote (2 revotes remaining)"
                                2 -> if (lang == AppLanguage.PORTUGUESE) "2º desempate (último desempate!)" else "2nd revote (last revote!)"
                                else -> if (lang == AppLanguage.PORTUGUESE) "Tentativa final de desempate" else "Final revote attempt"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Houve um empate! ${tieInfo.countTiedPlayers} jogadores receberam ${tieInfo.votesEachCount} votos cada. Uma nova votação de desempate será realizada entre eles."
                        else
                            "There was a tie! ${tieInfo.countTiedPlayers} players received ${tieInfo.votesEachCount} votes each. A revote will be held between them.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        isStage1Revealed = false
                        isStage1CountdownActive = false
                        viewModel.dismissTieAlertAndStartRevote()
                    },
                    interactionSource = primaryButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = primaryScale
                            scaleY = primaryScale
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.HowToVote, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "INICIAR DESEMPATE" else "START REVOTE",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        } else if (!isStage1Revealed && !game.noConsensusVictory) {
            // STAGE 1 PRE-REVEAL SCREEN (All votes collected, ready for group reveal)
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.HowToVote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE) "TODOS OS VOTOS FORAM COLETADOS!" else "ALL VOTES COLLECTED!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (lang == AppLanguage.PORTUGUESE)
                            "Clique no botão abaixo para revelar qual foi o jogador mais votado pelo grupo."
                        else
                            "Click the button below to reveal the most voted player by the group.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { isStage1CountdownActive = true },
                    interactionSource = primaryButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = primaryScale
                            scaleY = primaryScale
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Visibility, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "REVELAR MAIS VOTADO(S)" else "REVEAL MOST VOTED",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        } else if (!isFinalRevealed && !game.noConsensusVictory) {
            // STAGE 1 REVEALED: SHOW MOST VOTED PLAYER(S) WITHOUT SAYING IF THEY ARE IMPOSTORS
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (impostorCount > 1) {
                                    if (lang == AppLanguage.PORTUGUESE) "MAIS VOTADOS PELO GRUPO:" else "MOST VOTED BY GROUP:"
                                } else {
                                    if (lang == AppLanguage.PORTUGUESE) "MAIS VOTADO PELO GRUPO:" else "MOST VOTED BY GROUP:"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = topVotedPlayers.joinToString(", ") { it.name },
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE)
                                    "Será que o grupo acertou? Descubra o verdadeiro impostor a seguir."
                                else
                                    "Did the group guess right? Reveal the real impostor next.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { isStage2CountdownActive = true },
                    interactionSource = primaryButtonInteractionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = primaryScale
                            scaleY = primaryScale
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (lang == AppLanguage.PORTUGUESE) "REVELAR IMPOSTOR VERDADEIRO" else "REVEAL REAL IMPOSTOR",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        } else {
            // STAGE 2 FINAL REVEAL: REAL IMPOSTORS & WIN/LOSS RESULT
            val greenColor = Color(0xFF2E7D32)
            val greenContainer = Color(0xFFE8F5E9)

            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))

                    // GAME OUTCOME CARD
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 3.dp,
                                color = if (isVictory) greenColor else MaterialTheme.colorScheme.error,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isVictory) greenContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isVictory) Icons.Default.Verified else Icons.Default.Block,
                                contentDescription = null,
                                tint = if (isVictory) greenColor else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(52.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (game.noConsensusVictory) {
                                    if (impostorCount > 1) {
                                        if (lang == AppLanguage.PORTUGUESE) "OS IMPOSTORES VENCERAM!" else "THE IMPOSTORS WON!"
                                    } else {
                                        if (lang == AppLanguage.PORTUGUESE) "O IMPOSTOR VENCEU!" else "THE IMPOSTOR WON!"
                                    }
                                } else if (isVictory) {
                                    if (impostorCount > 1) {
                                        if (lang == AppLanguage.PORTUGUESE) "OS IMPOSTORES FORAM DESCOBERTOS!" else "THE IMPOSTORS WERE DISCOVERED!"
                                    } else {
                                        if (lang == AppLanguage.PORTUGUESE) "O IMPOSTOR FOI DESCOBERTO!" else "THE IMPOSTOR WAS DISCOVERED!"
                                    }
                                } else {
                                    if (impostorCount > 1) {
                                        if (lang == AppLanguage.PORTUGUESE) "OS IMPOSTORES VENCERAM!" else "THE IMPOSTORS WON!"
                                    } else {
                                        if (lang == AppLanguage.PORTUGUESE) "O IMPOSTOR VENCEU!" else "THE IMPOSTOR WON!"
                                    }
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isVictory) greenColor else MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )

                            if (game.noConsensusVictory) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (lang == AppLanguage.PORTUGUESE)
                                        "VITÓRIA DOS IMPOSTORES POR FALTA DE CONSENSO DO GRUPO\n(3 empates consecutivos nas votações)"
                                    else
                                        "IMPOSTORS VICTORY DUE TO NO GROUP CONSENSUS\n(3 consecutive voting ties)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = if (isVictory) greenColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (impostorCount > 1) {
                                    if (lang == AppLanguage.PORTUGUESE) "OS IMPOSTORES ERAM:" else "THE IMPOSTORS WERE:"
                                } else {
                                    if (lang == AppLanguage.PORTUGUESE) "O IMPOSTOR ERA:" else "THE IMPOSTOR WAS:"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVictory) greenColor else MaterialTheme.colorScheme.error,
                                letterSpacing = 1.2.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = impostorRoles.joinToString(", ") { it.player.name },
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isVictory) greenColor else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                item {
                    // SECONDARY REVEAL CARD (SECRET WORD) - DE-EMPHASIZED
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VpnKey,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.PORTUGUESE)
                                    "Palavra Secreta: ${secretWord.uppercase()} (${game.secretCategory.getName(lang)})"
                                else
                                    "Secret Word: ${secretWord.uppercase()} (${game.secretCategory.getName(lang)})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
