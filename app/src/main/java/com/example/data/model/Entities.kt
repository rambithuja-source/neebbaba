package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val email: String,
    val phone: String,
    val bio: String,
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val followersCount: Int = 1250,
    val followingCount: Int = 480,
    val postsCount: Int = 18,
    val isTwoFactorEnabled: Boolean = false,
    val isPrivate: Boolean = false,
    val language: String = "en" // "en", "hi", "mr"
)

@Entity(tableName = "user_posts")
data class UserPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val contentUrl: String,
    val isVideo: Boolean = false,
    val caption: String,
    val tags: String = "",
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false
)

@Entity(tableName = "post_comments")
data class PostComment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorName: String,
    val authorAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stories")
data class UserStory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorAvatar: String,
    val mediaUrl: String,
    val isVideo: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val reactionEmoji: String = ""
)

@Entity(tableName = "user_reels")
data class UserReel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorAvatar: String,
    val videoUrl: String,
    val caption: String,
    val musicTitle: String = "Original Audio",
    val likesCount: Int = 142,
    val commentsCount: Int = 18,
    val isLiked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatRoomId: String, // "direct_xxx" or "group_general"
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val messageText: String,
    val mediaUrl: String = "",
    val mediaType: String = "", // "image", "video", "voice", ""
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "notifications")
data class SocialNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "like", "comment", "follow", "message", "admin"
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
