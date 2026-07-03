package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    // Session states
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _activeScreen = MutableStateFlow("splash")
    val activeScreen: StateFlow<String> = _activeScreen.asStateFlow()

    private val _activeChatRoomId = MutableStateFlow<String?>("group_general")
    val activeChatRoomId: StateFlow<String?> = _activeChatRoomId.asStateFlow()

    private val _activeCommentsPostId = MutableStateFlow<Long?>(null)
    val activeCommentsPostId: StateFlow<Long?> = _activeCommentsPostId.asStateFlow()

    // Database Flows
    val currentUserProfile: StateFlow<UserProfile?>
    val posts: StateFlow<List<UserPost>>
    val stories: StateFlow<List<UserStory>>
    val reels: StateFlow<List<UserReel>>
    val notifications: StateFlow<List<SocialNotification>>

    val comments: StateFlow<List<PostComment>> = _activeCommentsPostId
        .flatMapLatest { postId ->
            if (postId != null) repository.getComments(postId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = _activeChatRoomId
        .flatMapLatest { roomId ->
            if (roomId != null) repository.getChatMessages(roomId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())

        // Collect flows
        currentUserProfile = repository.getProfileFlow("current_user")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        posts = repository.allPosts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        stories = repository.allStories
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        reels = repository.allReels
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        notifications = repository.allNotifications
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        viewModelScope.launch {
            // Pre-populate DB if empty
            repository.prepopulateIfEmpty()
            // Observe profile for language sync
            currentUserProfile.collect { profile ->
                profile?.let {
                    _currentLanguage.value = it.language
                }
            }
        }
    }

    // Navigation
    fun navigateTo(screen: String) {
        _activeScreen.value = screen
    }

    fun selectChatRoom(roomId: String?) {
        _activeChatRoomId.value = roomId
        if (roomId != null) {
            _activeScreen.value = "chat_detail"
        }
    }

    fun openCommentsForPost(postId: Long?) {
        _activeCommentsPostId.value = postId
    }

    // Local Translations helper
    fun translate(key: String): String {
        return Translations.translate(key, _currentLanguage.value)
    }

    // AUTH ACTIONS
    fun loginWithEmail() {
        _isLoggedIn.value = true
        _activeScreen.value = "home_feed"
    }

    fun loginWithPhone() {
        _isLoggedIn.value = true
        _activeScreen.value = "home_feed"
    }

    fun loginWithGoogle() {
        _isLoggedIn.value = true
        _activeScreen.value = "home_feed"
    }

    fun logout() {
        _isLoggedIn.value = false
        _activeScreen.value = "auth"
    }

    // SOCIAL ACTIONS
    fun likePost(post: UserPost) {
        viewModelScope.launch {
            val updated = post.copy(
                likesCount = if (post.isLiked) post.likesCount - 1 else post.likesCount + 1,
                isLiked = !post.isLiked
            )
            repository.updatePost(updated)

            // Trigger random comment or notification if liked
            if (updated.isLiked) {
                repository.insertNotification(
                    SocialNotification(
                        type = "like",
                        title = "Post Liked",
                        description = "Someone liked your post: '${post.caption.take(20)}...'"
                    )
                )
            }
        }
    }

    fun savePost(post: UserPost) {
        viewModelScope.launch {
            val updated = post.copy(isSaved = !post.isSaved)
            repository.updatePost(updated)
        }
    }

    fun createPost(caption: String, tags: String, location: String) {
        viewModelScope.launch {
            val defaultPostImage = listOf(
                "https://images.unsplash.com/photo-1579202673506-ca3ce28943ef?auto=format&fit=crop&q=80&w=600",
                "https://images.unsplash.com/photo-1472289065668-ce650ac443d2?auto=format&fit=crop&q=80&w=600",
                "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=600",
                "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&q=80&w=600"
            ).random()

            val profile = currentUserProfile.value
            val newPost = UserPost(
                authorId = "current_user",
                authorName = profile?.displayName ?: "Rambit Huja",
                authorAvatar = profile?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                contentUrl = defaultPostImage,
                caption = caption,
                tags = tags,
                location = location,
                likesCount = 0,
                isLiked = false,
                isSaved = false
            )
            repository.insertPost(newPost)

            // Increment profile post count
            profile?.let {
                repository.insertProfile(it.copy(postsCount = it.postsCount + 1))
            }
        }
    }

    fun addPostComment(text: String) {
        val postId = _activeCommentsPostId.value ?: return
        viewModelScope.launch {
            val profile = currentUserProfile.value
            val comment = PostComment(
                postId = postId,
                authorName = profile?.displayName ?: "Rambit Huja",
                authorAvatar = profile?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                text = text
            )
            repository.insertComment(comment)

            // Trigger notification
            repository.insertNotification(
                SocialNotification(
                    type = "comment",
                    title = "New Comment Added",
                    description = "${comment.authorName} commented: '$text'"
                )
            )
        }
    }

    fun addStory() {
        viewModelScope.launch {
            val randomStoryUrl = listOf(
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&q=80&w=600",
                "https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&q=80&w=600",
                "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&q=80&w=600"
            ).random()

            val story = UserStory(
                authorName = "You",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                mediaUrl = randomStoryUrl,
                reactionEmoji = "🔥"
            )
            repository.insertStory(story)
        }
    }

    fun addReel(caption: String, music: String) {
        viewModelScope.launch {
            val randomReelVideoUrl = "https://images.unsplash.com/photo-1536240478700-b869070f9279?auto=format&fit=crop&q=80&w=600"
            val reel = UserReel(
                authorName = "rambit_huja",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                videoUrl = randomReelVideoUrl,
                caption = caption,
                musicTitle = if (music.isNotEmpty()) music else "Original Audio",
                likesCount = 0,
                commentsCount = 0,
                isLiked = false
            )
            repository.insertReel(reel)
        }
    }

    fun likeReel(reel: UserReel) {
        viewModelScope.launch {
            val updated = reel.copy(
                likesCount = if (reel.isLiked) reel.likesCount - 1 else reel.likesCount + 1,
                isLiked = !reel.isLiked
            )
            repository.updateReel(updated)
        }
    }

    // CHAT ACTIONS
    fun sendChatMessage(text: String, mediaUrl: String = "", mediaType: String = "") {
        val roomId = _activeChatRoomId.value ?: return
        viewModelScope.launch {
            val profile = currentUserProfile.value
            val message = ChatMessage(
                chatRoomId = roomId,
                senderId = "current_user",
                senderName = profile?.displayName ?: "Rambit Huja",
                senderAvatar = profile?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                messageText = text,
                mediaUrl = mediaUrl,
                mediaType = mediaType
            )
            repository.insertChatMessage(message)

            // Trigger simulated typing indicator and responsive replies after 1.5 seconds!
            if (roomId == "direct_user_amit") {
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1200)
                    val replyText = when {
                        text.contains("hello", ignoreCase = true) || text.contains("hi", ignoreCase = true) -> {
                            "Hey Rambit! How is the Neebbaba app dev coming along?"
                        }
                        text.contains("language", ignoreCase = true) || text.contains("hindi", ignoreCase = true) -> {
                            "That's great! Hindi and Marathi support will definitely help onboard regional users."
                        }
                        else -> {
                            "Awesome! Neebbaba is super smooth and reactive. Love the white, black, and blue theme!"
                        }
                    }
                    repository.insertChatMessage(
                        ChatMessage(
                            chatRoomId = roomId,
                            senderId = "user_amit",
                            senderName = "Amit Sharma",
                            senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                            messageText = replyText
                        )
                    )
                    // Trigger a notification for Amit's reply
                    repository.insertNotification(
                        SocialNotification(
                            type = "message",
                            title = "New Message from Amit Sharma",
                            description = replyText
                        )
                    )
                }
            } else if (roomId == "group_general") {
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1500)
                    repository.insertChatMessage(
                        ChatMessage(
                            chatRoomId = roomId,
                            senderId = "user_priya",
                            senderName = "Priya Patel",
                            senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200",
                            messageText = "Great point @rambit_huja! Let's schedule a tech sync next week."
                        )
                    )
                }
            }
        }
    }

    // PROFILE ACTIONS
    fun updateProfile(name: String, username: String, bio: String, phone: String) {
        viewModelScope.launch {
            currentUserProfile.value?.let {
                val updated = it.copy(
                    displayName = name,
                    username = username,
                    bio = bio,
                    phone = phone
                )
                repository.insertProfile(updated)
            }
        }
    }

    fun toggleTwoFactor(enabled: Boolean) {
        viewModelScope.launch {
            currentUserProfile.value?.let {
                repository.insertProfile(it.copy(isTwoFactorEnabled = enabled))
            }
        }
    }

    fun togglePrivateAccount(enabled: Boolean) {
        viewModelScope.launch {
            currentUserProfile.value?.let {
                repository.insertProfile(it.copy(isPrivate = enabled))
            }
        }
    }

    fun changeLanguage(lang: String) {
        viewModelScope.launch {
            currentUserProfile.value?.let {
                repository.insertProfile(it.copy(language = lang))
                _currentLanguage.value = lang
            }
        }
    }

    // ADMIN ACTIONS
    fun sendAdminBroadcast(title: String, desc: String) {
        viewModelScope.launch {
            repository.insertNotification(
                SocialNotification(
                    type = "admin",
                    title = title,
                    description = desc
                )
            )
        }
    }

    fun deletePost(id: Long) {
        viewModelScope.launch {
            repository.deletePostById(id)
            currentUserProfile.value?.let {
                repository.insertProfile(it.copy(postsCount = maxOf(0, it.postsCount - 1)))
            }
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }
}
