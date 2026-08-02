package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories ORDER BY tag ASC, segmentIndex ASC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE tag = :tag ORDER BY segmentIndex ASC")
    fun getStoriesForTag(tag: String): Flow<List<StoryEntity>>

    @Query("SELECT DISTINCT tag FROM stories")
    fun getAllTags(): Flow<List<String>>

    @Query("SELECT * FROM stories WHERE category = :category ORDER BY id ASC")
    fun getStoriesByCategory(category: String): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE headline LIKE '%' || :query || '%' OR tag LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchStories(query: String): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<StoryEntity>)

    @Query("UPDATE stories SET likesCount = likesCount + :delta WHERE id = :storyId")
    suspend fun updateLikes(storyId: Long, delta: Int)

    @Query("UPDATE stories SET dislikesCount = dislikesCount + :delta WHERE id = :storyId")
    suspend fun updateDislikes(storyId: Long, delta: Int)

    @Query("UPDATE stories SET pollVotesCsv = :newVotesCsv, totalVotesCount = totalVotesCount + 1 WHERE id = :storyId")
    suspend fun updatePollVotes(storyId: Long, newVotesCsv: String)

    @Query("SELECT COUNT(*) FROM stories")
    suspend fun getCount(): Int
}

@Dao
interface UserInteractionDao {
    @Query("SELECT * FROM user_interactions WHERE storyId = :storyId")
    fun getInteraction(storyId: Long): Flow<UserInteractionEntity?>

    @Query("SELECT * FROM user_interactions")
    fun getAllInteractions(): Flow<List<UserInteractionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(interaction: UserInteractionEntity)

    @Query("SELECT * FROM tag_progress WHERE tag = :tag")
    suspend fun getTagProgress(tag: String): TagProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTagProgress(progress: TagProgressEntity)
}
