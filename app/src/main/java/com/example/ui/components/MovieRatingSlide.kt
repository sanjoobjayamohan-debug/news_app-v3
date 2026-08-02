package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.StoryEntity
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.VibrantYellow
import java.util.Locale

@Composable
fun MovieRatingSlide(
    story: StoryEntity,
    onReadFullReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rating = if (story.starRating > 0) story.starRating else 4.5f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Category Badge Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(VibrantYellow)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = CharcoalDark,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "CRITIC REVIEW & RATING",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = CharcoalDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Movie Title
        Text(
            text = if (story.movieTitle.isNotBlank()) story.movieTitle else story.headline,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = CharcoalDark,
            lineHeight = 30.sp
        )

        if (story.movieGenres.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = story.movieGenres,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Star Rating Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 5 Stars
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val fullStars = rating.toInt()
                    val hasHalf = (rating - fullStars) >= 0.5f

                    for (i in 1..5) {
                        when {
                            i <= fullStars -> {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = VibrantYellow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            i == fullStars + 1 && hasHalf -> {
                                Icon(
                                    imageVector = Icons.Default.StarHalf,
                                    contentDescription = null,
                                    tint = VibrantYellow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                // Numeric Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VibrantYellow
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f / 5.0", rating),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CharcoalDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Take Summary
        Text(
            text = "QUICK TAKE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (story.quickTake.isNotBlank()) story.quickTake else story.summary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = CharcoalDark,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Call to Action
        Button(
            onClick = onReadFullReview,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("read_full_review_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VibrantYellow,
                contentColor = CharcoalDark
            )
        ) {
            Text(
                text = "Read Full Review",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
