package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.SlideType
import com.example.data.db.StoryEntity
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.InactiveSegment
import com.example.ui.theme.VibrantYellow

@Composable
fun StoryDeckView(
    activeTag: String,
    tagStories: List<StoryEntity>,
    currentSegmentIndex: Int,
    selectedPollOptionIndex: Int,
    isPaused: Boolean,
    onTapNextSegment: () -> Unit,
    onTapPreviousSegment: () -> Unit,
    onHoldPauseChanged: (Boolean) -> Unit,
    onSwipeDownForDetails: () -> Unit,
    onPollOptionSelected: (Int) -> Unit,
    onMovieReadReview: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentStory = tagStories.getOrNull(currentSegmentIndex) ?: tagStories.firstOrNull()

    // Context drawable identifier
    val drawableId = remember(currentStory?.mediaDrawableName) {
        val name = currentStory?.mediaDrawableName ?: ""
        if (name.isNotBlank()) {
            val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
            if (resId != 0) resId else R.drawable.ic_launcher_foreground
        } else {
            R.drawable.ic_launcher_foreground
        }
    }

    // Down arrow bouncing animation
    val infiniteTransition = rememberInfiniteTransition(label = "arrow_bounce")
    val arrowOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (currentStory != null) {
            when (currentStory.slideType) {
                SlideType.POLL.name -> {
                    PollSlide(
                        story = currentStory,
                        selectedOptionIndex = selectedPollOptionIndex,
                        onOptionSelected = onPollOptionSelected,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                SlideType.MOVIE_RATING.name -> {
                    MovieRatingSlide(
                        story = currentStory,
                        onReadFullReview = onMovieReadReview,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    // Standard Visual Story Card
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = drawableId),
                            contentDescription = currentStory.headline,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Top & Bottom Gradient Overlay for readabilty
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.6f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )

                        // Bottom Preview Overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = currentStory.headline,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 26.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Swipe Down Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .clickable { onSwipeDownForDetails() }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("swipe_down_prompt")
                            ) {
                                Text(
                                    text = "Swipe down for details",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = VibrantYellow
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Swipe Down",
                                    tint = VibrantYellow,
                                    modifier = Modifier
                                        .offset(y = arrowOffsetY.dp)
                                        .size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gesture Overlay Detector for Tap Left/Right & Hold
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { offset ->
                            onHoldPauseChanged(true)
                            tryAwaitRelease()
                            onHoldPauseChanged(false)
                        },
                        onTap = { offset ->
                            val width = size.width
                            if (offset.x > width / 2) {
                                onTapNextSegment()
                            } else {
                                onTapPreviousSegment()
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        if (dragAmount > 30) { // Swipe down detected
                            onSwipeDownForDetails()
                        }
                    }
                }
        )

        // Top Control Overlay (Segmented Progress Bar + Tag Badge + Drawer Toggle)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Segmented Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tagStories.forEachIndexed { idx, _ ->
                    val segmentColor = when {
                        idx < currentSegmentIndex -> VibrantYellow
                        idx == currentSegmentIndex -> VibrantYellow
                        else -> InactiveSegment
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(segmentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tag Header Badge & Drawer Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalDark.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, VibrantYellow.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = activeTag,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = VibrantYellow
                    )
                }

                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CharcoalDark.copy(alpha = 0.7f))
                        .testTag("open_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open Drawer",
                        tint = VibrantYellow
                    )
                }
            }
        }
    }
}
