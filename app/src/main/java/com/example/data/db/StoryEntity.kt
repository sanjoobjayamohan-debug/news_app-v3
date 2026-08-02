package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SlideType {
    STORY,
    POLL,
    MOVIE_RATING
}

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tag: String, // e.g. "#Bramayugam", "#IPL2026", "#CinemaUpdates"
    val category: String, // e.g. "Movie", "Sports", "Poll", "Movie Ratings", "Songs", "OTT"
    val segmentIndex: Int, // 0-based order within tag deck
    val slideType: String = SlideType.STORY.name, // STORY, POLL, MOVIE_RATING
    val headline: String,
    val summary: String,
    val fullArticle: String = "",
    val mediaDrawableName: String = "", // e.g., "img_bramayugam_1785687813987"
    val mediaUrl: String = "",
    
    // Poll specific fields
    val pollQuestion: String = "",
    val pollOptionsCsv: String = "", // e.g. "Yes, masterwork|Good but niche|Awaiting sequel"
    val pollVotesCsv: String = "",   // e.g. "14200|3100|1100"
    val totalVotesCount: Int = 0,
    
    // Movie Rating specific fields
    val movieTitle: String = "",
    val movieGenres: String = "", // e.g. "Dark Fantasy • Thriller"
    val starRating: Float = 0f, // e.g. 4.8
    val maxRating: Float = 5.0f,
    val quickTake: String = "",
    
    // Engagement
    val likesCount: Int = 1200,
    val dislikesCount: Int = 45,
    val audioSummaryText: String = ""
)
