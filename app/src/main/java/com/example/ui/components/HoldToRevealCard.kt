package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.PlayerRole

@Composable
fun HoldToRevealCard(
    role: PlayerRole,
    language: AppLanguage,
    onHoldingChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isHolding by remember { mutableStateOf(false) }

    // Notify parent about holding state
    LaunchedEffect(isHolding) {
        onHoldingChanged(isHolding)
    }

    // 3D Card Flip rotation around Y axis
    val rotationY by animateFloatAsState(
        targetValue = if (isHolding) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "cardFlipRotation"
    )

    val cardBackground = MaterialTheme.colorScheme.surface
    val cardBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .fillMaxWidth(0.85f)
            .aspectRatio(2.5f / 4f)
            .graphicsLayer {
                this.rotationY = rotationY
                this.cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(24.dp))
            .background(cardBackground)
            .border(
                width = 2.dp,
                color = cardBorder,
                shape = RoundedCornerShape(24.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        tryAwaitRelease()
                        isHolding = false
                    }
                )
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (rotationY <= 90f) {
            // FRONT SIDE (UNREVEALED)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.PORTUGUESE) "CARD SECRETO" else "SECRET CARD",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (language == AppLanguage.PORTUGUESE) "PRESSIONE E SEGURE" else "PRESS AND HOLD",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (language == AppLanguage.PORTUGUESE)
                            "Mantenha pressionado para virar o card e ver seu papel"
                        else
                            "Keep pressed to flip the card and reveal your role",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Touch/Hand Icon at Bottom-Right Corner (Clean icon, no button container)
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Press and hold here",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp)
                        .size(38.dp)
                )
            }
        } else {
            // BACK SIDE (REVEALED - Corrected horizontal mirroring)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.rotationY = 180f },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Category Header (Smaller font to avoid confusion with secret word)
                    Text(
                        text = if (language == AppLanguage.PORTUGUESE) "CATEGORIA:" else "CATEGORY:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = role.categoryName.uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (role.isImpostor) {
                        // Impostor Role (NO EMOJIS)
                        Text(
                            text = if (language == AppLanguage.PORTUGUESE) "SEU PAPEL:" else "YOUR ROLE:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.PORTUGUESE) "VOCÊ É O IMPOSTOR" else "YOU ARE THE IMPOSTOR",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (!role.hint.isNullOrBlank()) {
                            Text(
                                text = if (language == AppLanguage.PORTUGUESE) "DICA:" else "HINT:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = role.hint.orEmpty().uppercase(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Civilian Role
                        Text(
                            text = if (language == AppLanguage.PORTUGUESE) "PALAVRA SECRETA:" else "SECRET WORD:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = role.secretWord.uppercase(),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = if (language == AppLanguage.PORTUGUESE) "Solte para esconder" else "Release to hide",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

