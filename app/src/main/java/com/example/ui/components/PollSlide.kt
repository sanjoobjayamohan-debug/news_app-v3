package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.StoryEntity
import com.example.ui.theme.BorderGray
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.VibrantYellow
import java.util.Locale

@Composable
fun PollSlide(
    story: StoryEntity,
    selectedOptionIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = remember(story.pollOptionsCsv) {
        story.pollOptionsCsv.split("|").filter { it.isNotBlank() }
    }
    val votes = remember(story.pollVotesCsv) {
        story.pollVotesCsv.split("|").map { it.toIntOrNull() ?: 0 }
    }
    val totalVotes = remember(votes) {
        val sum = votes.sum()
        if (sum > 0) sum else story.totalVotesCount
    }

    val isVoted = selectedOptionIndex >= 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Tag & Header Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(VibrantYellow)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Poll,
                contentDescription = null,
                tint = CharcoalDark,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "INTERACTIVE POLL",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = CharcoalDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Question Header
        Text(
            text = if (story.pollQuestion.isNotBlank()) story.pollQuestion else story.headline,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CharcoalDark,
            lineHeight = 28.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Options List
        options.forEachIndexed { index, optionText ->
            val optionVotes = votes.getOrElse(index) { 0 }
            val percentage = if (totalVotes > 0) (optionVotes.toFloat() / totalVotes * 100) else 0f
            val isSelected = selectedOptionIndex == index

            val animatedProgress by animateFloatAsState(
                targetValue = if (isVoted) (percentage / 100f) else 0f,
                animationSpec = tween(durationMillis = 600),
                label = "poll_progress"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) VibrantYellow else Color(0xFFF3F4F6))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) CharcoalDark else BorderGray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = !isVoted) {
                        onOptionSelected(index)
                    }
                    .testTag("poll_option_$index")
            ) {
                // Animated Progress Fill (for non-selected voted items)
                if (isVoted && !isSelected && animatedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .background(Color(0xFFE2E8F0))
                    )
                }

                // Row content
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CharcoalDark,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = 8.dp)
                            )
                        }
                        Text(
                            text = optionText,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = CharcoalDark
                        )
                    }

                    if (isVoted) {
                        Text(
                            text = String.format(Locale.US, "%.0f%%", percentage),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Total Votes Subtext
        Text(
            text = if (totalVotes > 1000) {
                String.format(Locale.US, "%.1fK Votes • Tap an option to vote", totalVotes / 1000f)
            } else {
                "$totalVotes Votes • Tap an option to vote"
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
    }
}
