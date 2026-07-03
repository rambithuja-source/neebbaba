package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // User Profile
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun getProfileFlow(id: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileDirect(id: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    // User Posts
    @Query("SELECT * FROM user_posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<UserPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: UserPost)

    @Update
    suspend fun updatePost(post: UserPost)

    @Query("DELETE FROM user_posts WHERE id = :id")
    suspend fun deletePostById(id: Long)

    // Comments
    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsFlow(postId: Long): Flow<List<PostComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: PostComment)

    // Stories
    @Query("SELECT * FROM user_stories ORDER BY timestamp DESC")
    fun getAllStoriesFlow(): Flow<List<UserStory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: UserStory)

    @Query("DELETE FROM user_stories WHERE id = :id")
    suspend fun deleteStoryById(id: Long)

    // Reels
    @Query("SELECT * FROM user_reels ORDER BY timestamp DESC")
    fun getAllReelsFlow(): Flow<List<UserReel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: UserReel)

    @Update
    suspend fun updateReel(reel: UserReel)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE chatRoomId = :chatRoomId ORDER BY timestamp ASC")
    fun getChatMessagesFlow(chatRoomId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotificationsFlow(): Flow<List<SocialNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: SocialNotification)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()
}
