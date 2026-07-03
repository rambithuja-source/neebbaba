package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val appDao: AppDao) {

    // Profiles
    fun getProfileFlow(id: String): Flow<UserProfile?> = appDao.getProfileFlow(id)
    suspend fun getProfileDirect(id: String): UserProfile? = appDao.getProfileDirect(id)
    suspend fun insertProfile(profile: UserProfile) = appDao.insertProfile(profile)

    // Posts
    val allPosts: Flow<List<UserPost>> = appDao.getAllPostsFlow()
    suspend fun insertPost(post: UserPost) = appDao.insertPost(post)
    suspend fun updatePost(post: UserPost) = appDao.updatePost(post)
    suspend fun deletePostById(id: Long) = appDao.deletePostById(id)

    // Comments
    fun getComments(postId: Long): Flow<List<PostComment>> = appDao.getCommentsFlow(postId)
    suspend fun insertComment(comment: PostComment) = appDao.insertComment(comment)

    // Stories
    val allStories: Flow<List<UserStory>> = appDao.getAllStoriesFlow()
    suspend fun insertStory(story: UserStory) = appDao.insertStory(story)
    suspend fun deleteStoryById(id: Long) = appDao.deleteStoryById(id)

    // Reels
    val allReels: Flow<List<UserReel>> = appDao.getAllReelsFlow()
    suspend fun insertReel(reel: UserReel) = appDao.insertReel(reel)
    suspend fun updateReel(reel: UserReel) = appDao.updateReel(reel)

    // Chat
    fun getChatMessages(chatRoomId: String): Flow<List<ChatMessage>> = appDao.getChatMessagesFlow(chatRoomId)
    suspend fun insertChatMessage(message: ChatMessage) = appDao.insertChatMessage(message)

    // Notifications
    val allNotifications: Flow<List<SocialNotification>> = appDao.getNotificationsFlow()
    suspend fun insertNotification(notification: SocialNotification) = appDao.insertNotification(notification)
    suspend fun markAllNotificationsAsRead() = appDao.markAllNotificationsAsRead()

    // Database pre-population
    suspend fun prepopulateIfEmpty() {
        val existingPosts = allPosts.first()
        if (existingPosts.isEmpty()) {
            // 1. Create default profile
            val defaultProfile = UserProfile(
                id = "current_user",
                username = "rambit_huja",
                displayName = "Rambit Huja",
                email = "rambithuja@gmail.com",
                phone = "+91 98765 43210",
                bio = "Tech entrepreneur & social architect | Building Neebbaba social platform. Let's connect!",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&q=80&w=600",
                followersCount = 4200,
                followingCount = 890,
                postsCount = 4
            )
            insertProfile(defaultProfile)

            // 2. Add some post data
            val initialPosts = listOf(
                UserPost(
                    authorId = "user_amit",
                    authorName = "Amit Sharma",
                    authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    contentUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&q=80&w=600",
                    caption = "Experiencing the absolute peace of the mountains! Unbelievable sunrise today. #MountainLife #Adventure #Sunrise #Peace",
                    tags = "#MountainLife #Adventure #Sunrise",
                    location = "Manali, Himachal Pradesh",
                    likesCount = 238,
                    isLiked = true,
                    isSaved = false
                ),
                UserPost(
                    authorId = "user_priya",
                    authorName = "Priya Patel",
                    authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200",
                    contentUrl = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&q=80&w=600",
                    caption = "Late night coding sessions with some hot green tea. Neebbaba UI is looking gorgeous in Android Compose! 💻🔥 #AndroidDev #JetpackCompose #Neebbaba #Tech",
                    tags = "#AndroidDev #JetpackCompose #Neebbaba",
                    location = "Pune, Maharashtra",
                    likesCount = 842,
                    isLiked = false,
                    isSaved = true
                ),
                UserPost(
                    authorId = "user_rahul",
                    authorName = "Rahul Verma",
                    authorAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200",
                    contentUrl = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=600",
                    caption = "Attending the Global Tech Summit 2026. Connecting with extraordinary visionaries and minds. #TechSummit #Networking #Future",
                    tags = "#TechSummit #Networking",
                    location = "BKC, Mumbai",
                    likesCount = 312,
                    isLiked = false,
                    isSaved = false
                ),
                UserPost(
                    authorId = "current_user",
                    authorName = "Rambit Huja",
                    authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                    contentUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&q=80&w=600",
                    caption = "Just launched the alpha build of Neebbaba on Android! Incredible performance, 60fps animations, fully responsive. Check it out and let me know your thoughts! 🎉🚀",
                    tags = "#Neebbaba #AndroidApp #KotlinCompose #Launch",
                    location = "San Francisco, CA",
                    likesCount = 1420,
                    isLiked = true,
                    isSaved = true
                )
            )
            for (post in initialPosts) {
                insertPost(post)
            }

            // 3. Add default comments
            val comments = listOf(
                PostComment(postId = 1, authorName = "Priya Patel", authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200", text = "This is absolutely breathtaking! Which peak is this?"),
                PostComment(postId = 1, authorName = "Rahul Verma", authorAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200", text = "Incredible photography skills, Amit!"),
                PostComment(postId = 2, authorName = "Rambit Huja", authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200", text = "Keep up the amazing work! Neebbaba is built for devs like you."),
                PostComment(postId = 4, authorName = "Amit Sharma", authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200", text = "Congratulations Rambit! The UI is slick, fluid, and extremely fast!")
            )
            for (comment in comments) {
                insertComment(comment)
            }

            // 4. Create some default stories
            val initialStories = listOf(
                UserStory(
                    authorName = "Amit S.",
                    authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    mediaUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&q=80&w=600"
                ),
                UserStory(
                    authorName = "Priya P.",
                    authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200",
                    mediaUrl = "https://images.unsplash.com/photo-1502082553048-f009c37129b9?auto=format&fit=crop&q=80&w=600"
                ),
                UserStory(
                    authorName = "Rahul V.",
                    authorAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200",
                    mediaUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=600"
                ),
                UserStory(
                    authorName = "You",
                    authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                    mediaUrl = "https://images.unsplash.com/photo-1504608524841-42fe6f032b4b?auto=format&fit=crop&q=80&w=600",
                    reactionEmoji = "🔥"
                )
            )
            for (story in initialStories) {
                insertStory(story)
            }

            // 5. Create some default reels
            val initialReels = listOf(
                UserReel(
                    authorName = "creative_mind",
                    authorAvatar = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&q=80&w=200",
                    videoUrl = "https://images.unsplash.com/photo-1536240478700-b869070f9279?auto=format&fit=crop&q=80&w=600",
                    caption = "Mind-bending 3D rendering of futuristic architecture! Built with Blender. 🎨✨ #Blender3D #TechArt #Reels",
                    musicTitle = "Future Bass - SynthWave",
                    likesCount = 14200,
                    commentsCount = 289,
                    isLiked = true
                ),
                UserReel(
                    authorName = "nature_loops",
                    authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    videoUrl = "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&q=80&w=600",
                    caption = "Perfect loop of a flowing mountain stream. Absolute tranquility. ⛰️🍃 #Nature #Calm #Tranquil #ReelsInd",
                    musicTitle = "Serenity - Ambient Sound",
                    likesCount = 8900,
                    commentsCount = 104,
                    isLiked = false
                ),
                UserReel(
                    authorName = "rambit_huja",
                    authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                    videoUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=600",
                    caption = "Building a professional social network from scratch is a journey! Check out our new database schema! 💾🖥️ #SocialMedia #IndieHacker #Startups",
                    musicTitle = "Cyberpunk Beats 2026",
                    likesCount = 5600,
                    commentsCount = 92,
                    isLiked = true
                )
            )
            for (reel in initialReels) {
                insertReel(reel)
            }

            // 6. Pre-populate some messages
            val initialMessages = listOf(
                ChatMessage(
                    chatRoomId = "direct_user_amit",
                    senderId = "user_amit",
                    senderName = "Amit Sharma",
                    senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    messageText = "Hey Rambit! Loved the Neebbaba app layout. Are you planning to add multi-language support?"
                ),
                ChatMessage(
                    chatRoomId = "direct_user_amit",
                    senderId = "current_user",
                    senderName = "Rambit Huja",
                    senderAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
                    messageText = "Hi Amit! Yes, absolutely. We have built-in support for English, Hindi, and Marathi in the Settings menu!"
                ),
                ChatMessage(
                    chatRoomId = "direct_user_amit",
                    senderId = "user_amit",
                    senderName = "Amit Sharma",
                    senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    messageText = "That's fantastic. That will make it accessible to over a billion users. Keep pushing! 👍"
                ),
                ChatMessage(
                    chatRoomId = "group_general",
                    senderId = "user_priya",
                    senderName = "Priya Patel",
                    senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200",
                    messageText = "Hello everyone! Welcome to Neebbaba Global Developer Group chatroom! 🚀"
                ),
                ChatMessage(
                    chatRoomId = "group_general",
                    senderId = "user_rahul",
                    senderName = "Rahul Verma",
                    senderAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200",
                    messageText = "Awesome! This real-time group chat is working incredibly fast."
                )
            )
            for (msg in initialMessages) {
                insertChatMessage(msg)
            }

            // 7. Initial notifications
            val notifications = listOf(
                SocialNotification(type = "like", title = "New Like", description = "Amit Sharma and 4 others liked your recent post."),
                SocialNotification(type = "comment", title = "New Comment", description = "Priya Patel commented on your post: 'So excited to try!'"),
                SocialNotification(type = "follow", title = "New Follower", description = "Rahul Verma started following you."),
                SocialNotification(type = "admin", title = "Admin Announcement", description = "Welcome to Neebbaba! Enjoy the high-performance social networking experience.")
            )
            for (notif in notifications) {
                insertNotification(notif)
            }
        }
    }
}
