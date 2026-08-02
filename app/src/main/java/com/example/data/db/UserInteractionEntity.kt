package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_interactions")
data class UserInteractionEntity(
    @PrimaryKey val storyId: Long,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val selectedPollOptionIndex: Int = -1, // -1 if not voted
    val isBookmarked: Boolean = false
)

@Entity(tableName = "tag_progress")
data class TagProgressEntity(
    @PrimaryKey val tag: String,
    val lastSegmentIndex: Int = 0
)
