package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.StoryEntity
import com.example.ui.theme.BorderGray
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.VibrantYellow
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedStoryOverlay(
    story: StoryEntity,
    totalSegments: Int,
    currentSegmentIndex: Int,
    isLiked: Boolean,
    isDisliked: Boolean,
    isPlayingAudio: Boolean,
    onLikeToggle: () -> Unit,
    onDislikeToggle: () -> Unit,
    onAudioToggle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Context drawable helper
    val drawableId = remember(story.mediaDrawableName) {
        if (story.mediaDrawableName.isNotBlank()) {
            val resId = context.resources.getIdentifier(story.mediaDrawableName, "drawable", context.packageName)
            if (resId != 0) resId else R.drawable.ic_launcher_foreground
        } else {
            R.drawable.ic_launcher_foreground
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = null
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(bottom = 90.dp) // Space for fixed action dock
            ) {
                // Cropped Header Media Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = story.headline,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.5f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )

                    // Close Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .testTag("close_detail_overlay")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }

                    // Active Segment Badge Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VibrantYellow,
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "Update ${currentSegmentIndex + 1} of $totalSegments",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CharcoalDark
                        )
                    }

                    // Tag Badge on Media
                    Text(
                        text = story.tag,
                        color = VibrantYellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }

                // Article Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Headline
                    Text(
                        text = story.headline,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = BorderGray, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Article Full Text
                    Text(
                        text = if (story.fullArticle.isNotBlank()) story.fullArticle else story.summary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF333333),
                        lineHeight = 26.sp
                    )
                }
            }

            // Fixed Action Dock at Bottom
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = Color.White,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Like Action
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isLiked) VibrantYellow else Color(0xFFF3F4F6))
                            .clickable { onLikeToggle() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("like_button")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = "Like",
                            tint = CharcoalDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, "%.1fK", (story.likesCount + if (isLiked) 1 else 0) / 1000f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CharcoalDark
                        )
                    }

                    // Dislike Action
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isDisliked) VibrantYellow else Color(0xFFF3F4F6))
                            .clickable { onDislikeToggle() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("dislike_button")
                    ) {
                        Icon(
                            imageVector = if (isDisliked) Icons.Default.ThumbDown else Icons.Outlined.ThumbDown,
                            contentDescription = "Dislike",
                            tint = CharcoalDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, "%d", story.dislikesCount + if (isDisliked) 1 else 0),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CharcoalDark
                        )
                    }

                    // Audio Narration Button
                    IconButton(
                        onClick = onAudioToggle,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isPlayingAudio) VibrantYellow else Color(0xFFF3F4F6))
                            .testTag("audio_narrate_button")
                    ) {
                        Icon(
                            imageVector = if (isPlayingAudio) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                            contentDescription = "Listen",
                            tint = CharcoalDark
                        )
                    }

                    // Share Action
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, story.headline)
                                putExtra(Intent.EXTRA_TEXT, "${story.tag}: ${story.headline}\nRead more on Short News Deck!")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share story"))
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFF3F4F6))
                            .testTag("share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = CharcoalDark
                        )
                    }
                }
            }
        }
    }
}
