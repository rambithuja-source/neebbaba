package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import android.os.Environment
import android.content.ContentValues
import android.provider.MediaStore
import android.os.Build

@Composable
fun AppContent(viewModel: AppViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val activeScreen by viewModel.activeScreen.collectAsState()

    MyApplicationTheme {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (activeScreen) {
                "splash" -> SplashScreen(onFinished = {
                    if (isLoggedIn) {
                        viewModel.navigateTo("home_feed")
                    } else {
                        viewModel.navigateTo("auth")
                    }
                })
                "auth" -> AuthScreen(viewModel)
                "chat_detail" -> ChatDetailScreen(viewModel)
                "live" -> LiveStreamScreen(viewModel)
                "admin" -> AdminPanelScreen(viewModel)
                else -> MainContainer(viewModel, activeScreen)
            }
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1.1f else 0.8f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "LogoScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "LogoAlpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, Color(0xFF001133), DarkBackground)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha)
        ) {
            // High fidelity vector drawn logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SecondaryBlue, PrimaryBlue)
                        ),
                        CircleShape
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "N",
                        color = Color.White,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Neebbaba",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "The Professional Social Platform",
                color = TextSecondaryDark,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun AuthScreen(viewModel: AppViewModel) {
    var authMode by remember { mutableStateOf("login") } // "login", "signup", "forgot"
    var loginMethod by remember { mutableStateOf("email") } // "email", "otp"

    // Inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Branding header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(PrimaryBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("N", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Neebbaba",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = viewModel.translate("login_subtitle"),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(28.dp))

            when (authMode) {
                "login" -> {
                    // Login Methods Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.background,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(4.dp)
                    ) {
                        TabButton(
                            text = viewModel.translate("email_login"),
                            selected = loginMethod == "email",
                            onClick = { loginMethod = "email" },
                            modifier = Modifier.weight(1f)
                        )
                        TabButton(
                            text = viewModel.translate("phone_login"),
                            selected = loginMethod == "otp",
                            onClick = { loginMethod = "otp" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    if (loginMethod == "email") {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(viewModel.translate("email_placeholder")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(viewModel.translate("password_placeholder")) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text(viewModel.translate("phone_placeholder")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (otpSent) {
                            OutlinedTextField(
                                value = otp,
                                onValueChange = { otp = it },
                                label = { Text(viewModel.translate("otp_placeholder")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            Button(
                                onClick = {
                                    if (phone.isNotEmpty()) {
                                        otpSent = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.translate("send_otp"))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = { authMode = "forgot" },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(viewModel.translate("forgot_password"), color = PrimaryBlue)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            isSubmitting = true
                            scope.launch {
                                delay(800)
                                isSubmitting = false
                                if (loginMethod == "email") {
                                    viewModel.loginWithEmail()
                                } else {
                                    viewModel.loginWithPhone()
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(viewModel.translate("login_btn"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
                "signup" -> {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text(viewModel.translate("display_name")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(viewModel.translate("email_placeholder")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(viewModel.translate("password_placeholder")) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            isSubmitting = true
                            scope.launch {
                                delay(800)
                                isSubmitting = false
                                viewModel.loginWithEmail()
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(viewModel.translate("signup_btn"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
                "forgot" -> {
                    Text(
                        text = viewModel.translate("reset_password"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(viewModel.translate("email_placeholder")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            authMode = "login"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(viewModel.translate("reset_password"))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            // Social Google Auth Integration Button
            if (authMode == "login") {
                OutlinedButton(
                    onClick = {
                        viewModel.loginWithGoogle()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBox,
                        contentDescription = "Google Icon",
                        tint = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(viewModel.translate("google_login"), fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(14.dp))

            TextButton(
                onClick = {
                    if (authMode == "login") {
                        authMode = "signup"
                    } else {
                        authMode = "login"
                    }
                }
            ) {
                Text(
                    text = if (authMode == "login") viewModel.translate("switch_to_signup") else viewModel.translate("switch_to_login"),
                    color = PrimaryBlue,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        label = "TabBg"
    )
    val textColor = if (selected) PrimaryBlue else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(viewModel: AppViewModel, activeScreen: String) {
    var showCreatePostDialog by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val navSelectedIconColor = if (isDark) Color.White else DeepBlue
    val navSelectedTextColor = if (isDark) Color.White else DeepBlue
    val navIndicatorColor = if (isDark) PrimaryBlue.copy(alpha = 0.35f) else NavSelectionBg
    val navUnselectedColor = if (isDark) TextSecondaryDark else TextSecondaryLight

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Neebbaba",
                            color = PrimaryBlue,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo("admin") }) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = PrimaryBlue
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo("live") }) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Go Live",
                            tint = AlertRed
                        )
                    }
                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(onClick = { expanded = true }) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = "Languages")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(
                                text = { Text("English") },
                                onClick = { viewModel.changeLanguage("en"); expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("हिंदी (Hindi)") },
                                onClick = { viewModel.changeLanguage("hi"); expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("मराठी (Marathi)") },
                                onClick = { viewModel.changeLanguage("mr"); expanded = false }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = PrimaryBlue
                ),
                modifier = Modifier.border(0.dp, MaterialTheme.colorScheme.outline)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = activeScreen == "home_feed",
                    onClick = { viewModel.navigateTo("home_feed") },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == "home_feed") Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text(viewModel.translate("home"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIconColor,
                        selectedTextColor = navSelectedTextColor,
                        unselectedIconColor = navUnselectedColor,
                        unselectedTextColor = navUnselectedColor,
                        indicatorColor = navIndicatorColor
                    )
                )
                NavigationBarItem(
                    selected = activeScreen == "explore",
                    onClick = { viewModel.navigateTo("explore") },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == "explore") Icons.Filled.Search else Icons.Outlined.Search,
                            contentDescription = "Explore"
                        )
                    },
                    label = { Text(viewModel.translate("explore"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIconColor,
                        selectedTextColor = navSelectedTextColor,
                        unselectedIconColor = navUnselectedColor,
                        unselectedTextColor = navUnselectedColor,
                        indicatorColor = navIndicatorColor
                    )
                )
                NavigationBarItem(
                    selected = activeScreen == "reels",
                    onClick = { viewModel.navigateTo("reels") },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == "reels") Icons.Filled.Movie else Icons.Outlined.Movie,
                            contentDescription = "Reels"
                        )
                    },
                    label = { Text(viewModel.translate("reels"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIconColor,
                        selectedTextColor = navSelectedTextColor,
                        unselectedIconColor = navUnselectedColor,
                        unselectedTextColor = navUnselectedColor,
                        indicatorColor = navIndicatorColor
                    )
                )
                NavigationBarItem(
                    selected = activeScreen == "messaging",
                    onClick = { viewModel.navigateTo("messaging") },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == "messaging") Icons.AutoMirrored.Filled.Send else Icons.Outlined.Message,
                            contentDescription = "Messages"
                        )
                    },
                    label = { Text(viewModel.translate("messages"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIconColor,
                        selectedTextColor = navSelectedTextColor,
                        unselectedIconColor = navUnselectedColor,
                        unselectedTextColor = navUnselectedColor,
                        indicatorColor = navIndicatorColor
                    )
                )
                NavigationBarItem(
                    selected = activeScreen == "profile",
                    onClick = { viewModel.navigateTo("profile") },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == "profile") Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text(viewModel.translate("profile"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIconColor,
                        selectedTextColor = navSelectedTextColor,
                        unselectedIconColor = navUnselectedColor,
                        unselectedTextColor = navUnselectedColor,
                        indicatorColor = navIndicatorColor
                    )
                )
            }
        },
        floatingActionButton = {
            if (activeScreen == "home_feed") {
                FloatingActionButton(
                    onClick = { showCreatePostDialog = true },
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create Post")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeScreen) {
                "home_feed" -> HomeFeedScreen(viewModel)
                "explore" -> ExploreScreen(viewModel)
                "reels" -> ReelsScreen(viewModel)
                "messaging" -> MessagingScreen(viewModel)
                "profile" -> ProfileScreen(viewModel)
                else -> HomeFeedScreen(viewModel)
            }
        }
    }

    if (showCreatePostDialog) {
        CreatePostDialog(
            viewModel = viewModel,
            onDismiss = { showCreatePostDialog = false }
        )
    }
}

@Composable
fun HomeFeedScreen(viewModel: AppViewModel) {
    val posts by viewModel.posts.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val commentsPostId by viewModel.activeCommentsPostId.collectAsState()

    var activeStoryViewerUrl by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Stories Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Create Story Node
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { viewModel.addStory() }
                            .padding(horizontal = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(MaterialTheme.colorScheme.outline, CircleShape)
                                .border(
                                    2.5.dp,
                                    Brush.linearGradient(listOf(AccentGold, PrimaryBlue)),
                                    CircleShape
                                )
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(NavSelectionBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Story",
                                    tint = DeepBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(viewModel.translate("upload_story"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Active Stories Row
                    LazyRow(
                        contentPadding = PaddingValues(end = 16.dp)
                    ) {
                        items(stories) { story ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { activeStoryViewerUrl = story.mediaUrl }
                                    .padding(horizontal = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(MaterialTheme.colorScheme.outline, CircleShape)
                                        .border(
                                            2.5.dp,
                                            Brush.linearGradient(listOf(AccentGold, PrimaryBlue)),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = story.authorAvatar,
                                        contentDescription = story.authorName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(story.authorName, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }

            // Suggested Creators Block
            item {
                SuggestedCreatorsBlock(viewModel)
            }

            // User Posts Infinite List
            items(posts) { post ->
                PostItemCard(post = post, viewModel = viewModel)
            }
        }

        // Story Viewer Modal Overlay
        if (activeStoryViewerUrl != null) {
            StoryViewerModal(
                mediaUrl = activeStoryViewerUrl!!,
                onDismiss = { activeStoryViewerUrl = null }
            )
        }

        // Comments Bottom Modal / Dialog
        if (commentsPostId != null) {
            CommentsDialog(viewModel = viewModel)
        }
    }
}

@Composable
fun SuggestedCreatorsBlock(viewModel: AppViewModel) {
    val creators = listOf(
        Pair("tech_architect", "Priya Patel"),
        Pair("ux_master", "Amit Sharma"),
        Pair("ai_innovator", "Sneha Rao")
    )
    var followedCreators by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = viewModel.translate("suggested_users"),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow {
            items(creators) { creator ->
                val isFollowing = followedCreators.contains(creator.first)
                Column(
                    modifier = Modifier
                        .width(130.dp)
                        .padding(horizontal = 6.dp)
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            creator.second.take(1),
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        creator.second,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("@${creator.first}", fontSize = 10.sp, color = TextSecondaryDark, maxLines = 1)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            followedCreators = if (isFollowing) {
                                followedCreators - creator.first
                            } else {
                                followedCreators + creator.first
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) MaterialTheme.colorScheme.outline else PrimaryBlue
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            if (isFollowing) "Following" else "Follow",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PostItemCard(post: UserPost, viewModel: AppViewModel) {
    var showMenu by remember { mutableStateOf(false) }
    var scaleHeartAnimation by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (scaleHeartAnimation) 1.5f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "HeartSpring"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            // Post User Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.authorAvatar,
                    contentDescription = post.authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (post.location.isNotEmpty()) {
                        Text(post.location, fontSize = 11.sp, color = TextSecondaryDark)
                    }
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu Options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Report Content", color = AlertRed) },
                            onClick = { showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Mute @${post.authorName}") },
                            onClick = { showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Block User") },
                            onClick = { showMenu = false }
                        )
                        if (post.authorId == "current_user") {
                            DropdownMenuItem(
                                text = { Text("Delete Post", color = AlertRed) },
                                onClick = { viewModel.deletePost(post.id); showMenu = false }
                            )
                        }
                    }
                }
            }

            // Post Content Image / Simulated Video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color.Black)
                    .combinedClickable(
                        onDoubleClick = {
                            scaleHeartAnimation = true
                            viewModel.likePost(post)
                        },
                        onClick = {}
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = post.contentUrl,
                    contentDescription = "Post content",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Double tap like popup animation
                if (scaleHeartAnimation) {
                    LaunchedEffect(key1 = true) {
                        delay(600)
                        scaleHeartAnimation = false
                    }
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Liked Pop",
                        tint = Color.White,
                        modifier = Modifier
                            .size(100.dp)
                            .graphicsLayer(scaleX = heartScale, scaleY = heartScale)
                    )
                }
            }

            // Post Controls Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.likePost(post) }) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) AlertRed else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(onClick = { viewModel.openCommentsForPost(post.id) }) {
                    Icon(
                        imageVector = Icons.Default.ModeComment,
                        contentDescription = "Comment",
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = { /* Simulated Share */ }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { viewModel.savePost(post) }) {
                    Icon(
                        imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (post.isSaved) SecondaryBlue else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Likes & Caption Text
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${post.likesCount} likes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.caption,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                if (post.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = post.tags,
                        fontSize = 12.sp,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun StoryViewerModal(mediaUrl: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = mediaUrl,
                    contentDescription = "Story View",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(550.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(modifier = Modifier.height(20.dp))
                // Story reaction bar
                Row(
                    modifier = Modifier
                        .background(Color.DarkGray.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val emojis = listOf("🔥", "❤️", "😂", "😮", "😢")
                    for (emoji in emojis) {
                        Text(
                            text = emoji,
                            fontSize = 28.sp,
                            modifier = Modifier
                                .clickable { onDismiss() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommentsDialog(viewModel: AppViewModel) {
    val comments by viewModel.comments.collectAsState()
    var text by remember { mutableStateOf("") }

    Dialog(onDismissRequest = { viewModel.openCommentsForPost(null) }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = viewModel.translate("comment_title"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { viewModel.openCommentsForPost(null) }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline)

                // Comments List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    items(comments) { comment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = comment.authorAvatar,
                                contentDescription = comment.authorName,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    comment.authorName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(comment.text, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline)

                // Input Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text(viewModel.translate("comment_placeholder"), fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (text.isNotEmpty()) {
                                viewModel.addPostComment(text)
                                text = ""
                            }
                        },
                        enabled = text.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (text.isNotEmpty()) PrimaryBlue else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePostDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var caption by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = viewModel.translate("upload_post"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text(viewModel.translate("caption_placeholder")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    placeholder = { Text(viewModel.translate("tags_placeholder")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text(viewModel.translate("location_placeholder")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            viewModel.createPost(caption, tags, location)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(viewModel.translate("post_btn"))
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(viewModel: AppViewModel) {
    var searchKeyword by remember { mutableStateOf("") }
    val posts by viewModel.posts.collectAsState()

    val filteredPosts = if (searchKeyword.isEmpty()) {
        posts
    } else {
        posts.filter {
            it.caption.contains(searchKeyword, ignoreCase = true) ||
                    it.tags.contains(searchKeyword, ignoreCase = true) ||
                    it.authorName.contains(searchKeyword, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Box
        OutlinedTextField(
            value = searchKeyword,
            onValueChange = { searchKeyword = it },
            placeholder = { Text(viewModel.translate("search_placeholder"), fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
            singleLine = true
        )

        // Explore Content Grid
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        viewModel.translate("popular_creators"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Horizontal featured creator list
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                    val suggested = listOf("Sneha Rao", "Rohan Das", "Karina Singh")
                    items(suggested) { name ->
                        Row(
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(PrimaryBlue, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            item {
                Text(
                    text = viewModel.translate("trending_reels"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Staggered search list of matching posts
            items(filteredPosts) { post ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { viewModel.navigateTo("reels") },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = post.contentUrl,
                            contentDescription = "Search match",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                post.caption,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (post.tags.isNotEmpty()) {
                                Text(post.tags, fontSize = 11.sp, color = PrimaryBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReelsScreen(viewModel: AppViewModel) {
    val reels by viewModel.reels.collectAsState()
    var isUploadingReel by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (reels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            // Full Screen Vertical Scrolling simulated Reels
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true
            ) {
                items(reels) { reel ->
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .background(Color.Black)
                    ) {
                        // Blurred colored backdrop simulating video
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    drawRect(
                                        Brush.radialGradient(
                                            colors = listOf(DeepBlue.copy(alpha = 0.5f), Color.Black),
                                            center = Offset(size.width / 2, size.height / 2)
                                        )
                                    )
                                }
                        )

                        // Mock Reel Video Image
                        AsyncImage(
                            model = reel.videoUrl,
                            contentDescription = "Reel video",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Right Sidebar Control Column
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 80.dp, end = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.likeReel(reel) },
                                modifier = Modifier.background(Color.DarkGray.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Like",
                                    tint = if (reel.isLiked) AlertRed else Color.White
                                )
                            }
                            Text("${reel.likesCount}", color = Color.White, fontSize = 12.sp)

                            IconButton(
                                onClick = { /* View Comments */ },
                                modifier = Modifier.background(Color.DarkGray.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.ModeComment, contentDescription = "Comments", tint = Color.White)
                            }
                            Text("${reel.commentsCount}", color = Color.White, fontSize = 12.sp)

                            IconButton(
                                onClick = { /* Share */ },
                                modifier = Modifier.background(Color.DarkGray.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                            }

                            // Rotating Music vinyl indicator
                            var angle by remember { mutableStateOf(0f) }
                            LaunchedEffect(key1 = true) {
                                while (true) {
                                    angle += 2f
                                    delay(16)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .rotate(angle)
                                    .background(Color.Black, CircleShape)
                                    .border(1.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = "Music",
                                    tint = SecondaryBlue
                                )
                            }
                        }

                        // Reel bottom info block
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 24.dp, end = 80.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = reel.authorAvatar,
                                    contentDescription = "avatar",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "@${reel.authorName}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = reel.caption,
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = "Music",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = reel.musicTitle,
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Add Reel trigger
        FloatingActionButton(
            onClick = { isUploadingReel = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            containerColor = PrimaryBlue,
            contentColor = Color.White
        ) {
            Icon(imageVector = Icons.Default.VideoCall, contentDescription = "Add Reel")
        }
    }

    if (isUploadingReel) {
        UploadReelDialog(viewModel, onDismiss = { isUploadingReel = false })
    }
}

@Composable
fun UploadReelDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var caption by remember { mutableStateOf("") }
    var music by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = viewModel.translate("upload_reel"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text(viewModel.translate("caption_placeholder")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = music,
                    onValueChange = { music = it },
                    placeholder = { Text(viewModel.translate("music_placeholder")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.addReel(caption, music)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Post Reel")
                    }
                }
            }
        }
    }
}

@Composable
fun MessagingScreen(viewModel: AppViewModel) {
    val rooms = listOf(
        Triple("group_general", "Neebbaba Developers Group", "Priya: Welcome to Neebbaba Global chat!"),
        Triple("direct_user_amit", "Amit Sharma", "That's fantastic. Let's do a sync up.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = viewModel.translate("messages"),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue,
            modifier = Modifier.padding(16.dp)
        )

        Divider(color = MaterialTheme.colorScheme.outline)

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(rooms) { room ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectChatRoom(room.first) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (room.first.startsWith("group")) Icons.Default.Group else Icons.Default.Person,
                            contentDescription = "room",
                            tint = PrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.second,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = room.third,
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(AccentGreen, CircleShape)
                    )
                }
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(viewModel: AppViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val activeRoomId by viewModel.activeChatRoomId.collectAsState()
    var textInput by remember { mutableStateOf("") }

    val roomTitle = if (activeRoomId == "group_general") "Neebbaba Dev Group" else "Amit Sharma"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = "chat", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(roomTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(viewModel.translate("online_status"), fontSize = 10.sp, color = AccentGreen)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("messaging") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatMessages) { message ->
                    val isCurrentUser = message.senderId == "current_user"
                    val arrangement = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart
                    val bubbleColor = if (isCurrentUser) PrimaryBlue else MaterialTheme.colorScheme.surface
                    val textColor = if (isCurrentUser) Color.White else MaterialTheme.colorScheme.onSurface

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = arrangement
                    ) {
                        Column(horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start) {
                            Text(message.senderName, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 4.dp))
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = bubbleColor,
                                        shape = RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isCurrentUser) 16.dp else 2.dp,
                                            bottomEnd = if (isCurrentUser) 2.dp else 16.dp
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        if (isCurrentUser) Color.Transparent else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isCurrentUser) 16.dp else 2.dp,
                                            bottomEnd = if (isCurrentUser) 2.dp else 16.dp
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(message.messageText, color = textColor, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Secure Typing bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* simulated image share */ }) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = "Image Share", tint = PrimaryBlue)
                }
                IconButton(onClick = { /* simulated voice share */ }) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice Share", tint = PrimaryBlue)
                }
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text(viewModel.translate("send_msg_placeholder"), fontSize = 12.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendChatMessage(textInput)
                            textInput = ""
                        }
                    },
                    enabled = textInput.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (textInput.isNotEmpty()) PrimaryBlue else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    val profile by viewModel.currentUserProfile.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }

    profile?.let { activeProfile ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Cover Photo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(PrimaryBlue, Color.Black)
                            )
                        )
                ) {
                    AsyncImage(
                        model = activeProfile.coverUrl,
                        contentDescription = "Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Avatar & Profile Info
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile picture overlapping cover photo
                    Box(
                        modifier = Modifier
                            .offset(y = (-50).dp)
                            .size(100.dp)
                            .background(MaterialTheme.colorScheme.background, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = activeProfile.avatarUrl,
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Column(
                        modifier = Modifier.offset(y = (-40).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeProfile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${activeProfile.username}",
                            fontSize = 13.sp,
                            color = TextSecondaryDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = activeProfile.bio,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatItem(activeProfile.postsCount.toString(), viewModel.translate("posts"))
                            StatItem(activeProfile.followersCount.toString(), viewModel.translate("followers"))
                            StatItem(activeProfile.followingCount.toString(), viewModel.translate("following"))
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showEditDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(viewModel.translate("edit_profile"), maxLines = 1, fontSize = 12.sp)
                            }

                            val context = LocalContext.current
                            val dashboardData = remember {
                                listOf(
                                    EngagementMetric("Mon", 1200, 320),
                                    EngagementMetric("Tue", 1500, 410),
                                    EngagementMetric("Wed", 1800, 540),
                                    EngagementMetric("Thu", 1400, 380),
                                    EngagementMetric("Fri", 2200, 680),
                                    EngagementMetric("Sat", 2800, 810),
                                    EngagementMetric("Sun", 2500, 750)
                                )
                            }
                            Button(
                                onClick = {
                                    exportPdfReport(context, dashboardData, viewModel)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, PrimaryBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("export_analytics_button")
                            ) {
                                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(viewModel.translate("export_analytics"), color = PrimaryBlue, maxLines = 1, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Professional Engagement Dashboard Card
            item {
                EngagementDashboardCard(viewModel = viewModel)
            }

            // User Privacy Panel
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        "Privacy & Settings",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(viewModel.translate("private_account"), fontSize = 13.sp)
                        Switch(
                            checked = activeProfile.isPrivate,
                            onCheckedChange = { viewModel.togglePrivateAccount(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                        )
                    }
                    Divider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(viewModel.translate("two_factor"), fontSize = 13.sp)
                        Switch(
                            checked = activeProfile.isTwoFactorEnabled,
                            onCheckedChange = { viewModel.toggleTwoFactor(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                        )
                    }
                    Divider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo("admin") },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin Panel", tint = PrimaryBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(viewModel.translate("admin_panel"), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                    }
                    Divider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.logout() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "logout", tint = AlertRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Sign Out / Logout", color = AlertRed, fontSize = 13.sp)
                    }
                }
            }

            // Notifications Hub
            item {
                Text(
                    text = viewModel.translate("notifications"),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 16.sp
                )
            }

            if (notifications.isEmpty()) {
                item {
                    Text(
                        viewModel.translate("no_notifications"),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(notifications) { notification ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (notification.type) {
                                "like" -> Icons.Default.Favorite
                                "comment" -> Icons.Default.ModeComment
                                "follow" -> Icons.Default.PersonAdd
                                "admin" -> Icons.Default.Announcement
                                else -> Icons.Default.Notifications
                            },
                            contentDescription = "notif",
                            tint = if (notification.type == "like") AlertRed else PrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(notification.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(notification.description, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(viewModel, onDismiss = { showEditDialog = false })
    }
}

@Composable
fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun EditProfileDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    val profile by viewModel.currentUserProfile.collectAsState()
    var name by remember { mutableStateOf(profile?.displayName ?: "") }
    var username by remember { mutableStateOf(profile?.username ?: "") }
    var bio by remember { mutableStateOf(profile?.bio ?: "") }
    var phone by remember { mutableStateOf(profile?.phone ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = viewModel.translate("edit_profile"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(viewModel.translate("display_name")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(viewModel.translate("username")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(viewModel.translate("bio")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(viewModel.translate("phone")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.updateProfile(name, username, bio, phone)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(viewModel.translate("save_changes"))
                    }
                }
            }
        }
    }
}

@Composable
fun LiveStreamScreen(viewModel: AppViewModel) {
    var viewersCount by remember { mutableStateOf(142) }
    var showGiftFlying by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = true) {
        while (true) {
            delay(3000)
            viewersCount += (-10..15).random()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Red Live Indicator
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(AlertRed, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("LIVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Visibility, contentDescription = "viewers", tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$viewersCount", color = Color.White, fontSize = 11.sp)
            }
        }

        IconButton(
            onClick = { viewModel.navigateTo("home_feed") },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }

        // Live streaming camera layout simulator
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Default.PhotoCameraFront, contentDescription = "Live camera", tint = SecondaryBlue.copy(alpha = 0.3f), modifier = Modifier.size(100.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("Simulating High-Definition Camera Stream...", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
            }
        }

        // Flying gift animation overlay
        if (showGiftFlying != null) {
            LaunchedEffect(key1 = showGiftFlying) {
                delay(1200)
                showGiftFlying = null
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .animateContentSize()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(showGiftFlying!!, fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Sent Virtual Gift!", color = SecondaryBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        // Virtual Gift Selection Panel (Red rose, golden crown, chocolate box, diamond ring)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .fillMaxWidth()
        ) {
            Text(
                "Send Virtual Support Gift",
                color = Color.White,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                GiftButton("🌹", "Rose", onClick = { showGiftFlying = "🌹" })
                GiftButton("👑", "Crown", onClick = { showGiftFlying = "👑" })
                GiftButton("🍫", "Choco", onClick = { showGiftFlying = "🍫" })
                GiftButton("💎", "Diamond", onClick = { showGiftFlying = "💎" })
            }
        }
    }
}

@Composable
fun GiftButton(emoji: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 10.sp)
    }
}

@Composable
fun AdminPanelScreen(viewModel: AppViewModel) {
    var bTitle by remember { mutableStateOf("") }
    var bDesc by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo("profile") }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = viewModel.translate("admin_panel"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }
            Divider(color = MaterialTheme.colorScheme.outline)
        }

        // KPI stats cards
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard("Total Users", "4,200", Icons.Default.People, modifier = Modifier.weight(1f))
                    KpiCard("Active Posts", "182", Icons.Default.Article, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard("Pending Reports", "3", Icons.Default.Report, modifier = Modifier.weight(1f), isAlert = true)
                    KpiCard("Platform Reach", "125.4k", Icons.Default.TrendingUp, modifier = Modifier.weight(1f))
                }
            }
        }

        // Custom Analytics Growth Chart Drawn on Canvas
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = viewModel.translate("analytics") + " - User Growth (2026)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(18.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    // Drawing dynamic bar graphs using blue accent colors
                    val data = listOf(20f, 45f, 35f, 75f, 90f, 65f)
                    val barWidth = size.width / (data.size * 2)
                    for (i in data.indices) {
                        val barHeight = (data[i] / 100f) * size.height
                        val left = (i * barWidth * 2) + (barWidth / 2)
                        val top = size.height - barHeight
                        drawRect(
                            color = if (i == 4) SecondaryBlue else PrimaryBlue,
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            topLeft = Offset(left, top)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
                    for (m in months) {
                        Text(m, fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Broadcast announcements sender
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = viewModel.translate("broadcast_notif"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = bTitle,
                    onValueChange = { bTitle = it },
                    placeholder = { Text(viewModel.translate("broadcast_title")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = bDesc,
                    onValueChange = { bDesc = it },
                    placeholder = { Text(viewModel.translate("broadcast_desc")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (bTitle.isNotEmpty() && bDesc.isNotEmpty()) {
                            viewModel.sendAdminBroadcast(bTitle, bDesc)
                            bTitle = ""
                            bDesc = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(viewModel.translate("send_broadcast"))
                }
            }
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier, isAlert: Boolean = false) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isAlert) AlertRed else PrimaryBlue)
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isAlert) AlertRed else PrimaryBlue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class EngagementMetric(
    val label: String,
    val reach: Int,
    val profileVisits: Int
)

@Composable
fun EngagementDashboardCard(viewModel: AppViewModel) {
    var selectedMetric by remember { mutableStateOf("reach") } // "reach" or "visits"
    var selectedDayIndex by remember { mutableStateOf(4) } // Default to Fri index

    val isDark = isSystemInDarkTheme()
    val borderColor = if (isDark) DarkBorder else LightBorder
    val surfaceColor = if (isDark) DarkSurface else LightSurface
    val primaryText = if (isDark) TextPrimaryDark else TextPrimaryLight
    val secondaryText = if (isDark) TextSecondaryDark else TextSecondaryLight

    val data = remember {
        listOf(
            EngagementMetric("Mon", 1200, 320),
            EngagementMetric("Tue", 1500, 410),
            EngagementMetric("Wed", 1800, 540),
            EngagementMetric("Thu", 1400, 380),
            EngagementMetric("Fri", 2200, 680),
            EngagementMetric("Sat", 2800, 810),
            EngagementMetric("Sun", 2500, 750)
        )
    }

    val totalReach = data.sumOf { it.reach }
    val totalVisits = data.sumOf { it.profileVisits }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(PrimaryBlue.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Analytics",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = viewModel.translate("engagement_dashboard"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = primaryText
                    )
                    Text(
                        text = viewModel.translate("weekly_overview"),
                        fontSize = 11.sp,
                        color = secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Two Quick Interactive KPI Highlight Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Post Reach Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selectedMetric == "reach") PrimaryBlue.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.background
                        )
                        .border(
                            width = 1.dp,
                            color = if (selectedMetric == "reach") PrimaryBlue else borderColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedMetric = "reach" }
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = viewModel.translate("reach"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%,d", totalReach),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Up",
                                tint = AccentGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "+15.4%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                        }
                    }
                }

                // Profile Visits Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selectedMetric == "visits") PrimaryBlue.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.background
                        )
                        .border(
                            width = 1.dp,
                            color = if (selectedMetric == "visits") PrimaryBlue else borderColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedMetric = "visits" }
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = viewModel.translate("profile_visits"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%,d", totalVisits),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Up",
                                tint = AccentGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "+9.8%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Canvas Line Chart (Modern Area Spline chart)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val chartValues = data.map { if (selectedMetric == "reach") it.reach.toFloat() else it.profileVisits.toFloat() }
                val maxVal = (chartValues.maxOrNull() ?: 100f) * 1.15f
                val minVal = 0f

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedMetric) {
                            detectTapGestures { offset ->
                                val w = size.width
                                val paddingLeft = 10f
                                val paddingRight = 10f
                                val xStep = (w - paddingLeft - paddingRight) / (data.size - 1)
                                val closestIndex = data.indices.minByOrNull { idx ->
                                    val ptX = paddingLeft + idx * xStep
                                    kotlin.math.abs(ptX - offset.x)
                                } ?: 0
                                selectedDayIndex = closestIndex
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val paddingLeft = 10f
                    val paddingRight = 10f
                    val paddingTop = 15f
                    val paddingBottom = 25f

                    val chartWidth = w - paddingLeft - paddingRight
                    val chartHeight = h - paddingTop - paddingBottom
                    val xStep = chartWidth / (data.size - 1)

                    // Helper to get coordinates
                    fun getX(index: Int): Float = paddingLeft + index * xStep
                    fun getY(value: Float): Float {
                        val ratio = (value - minVal) / (maxVal - minVal)
                        return paddingTop + (1f - ratio) * chartHeight
                    }

                    // 1. Draw horizontal grid dashed lines
                    val gridLines = 3
                    val gridColor = if (isDark) Color(0xFF262C3A) else Color(0xFFE2E8F0)
                    for (i in 0..gridLines) {
                        val y = paddingTop + (i.toFloat() / gridLines) * chartHeight
                        drawLine(
                            color = gridColor,
                            start = Offset(paddingLeft, y),
                            end = Offset(w - paddingRight, y),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // 2. Generate smooth curve paths
                    val linePath = Path()
                    val areaPath = Path()

                    if (chartValues.isNotEmpty()) {
                        val p0X = getX(0)
                        val p0Y = getY(chartValues[0])
                        linePath.moveTo(p0X, p0Y)
                        areaPath.moveTo(p0X, h - paddingBottom)
                        areaPath.lineTo(p0X, p0Y)

                        for (i in 1 until chartValues.size) {
                            val prevX = getX(i - 1)
                            val prevY = getY(chartValues[i - 1])
                            val currentX = getX(i)
                            val currentY = getY(chartValues[i])

                            // Draw a smooth cubic bezier spline curve
                            val controlX1 = prevX + (currentX - prevX) / 2f
                            val controlY1 = prevY
                            val controlX2 = prevX + (currentX - prevX) / 2f
                            val controlY2 = currentY

                            linePath.cubicTo(
                                controlX1, controlY1,
                                controlX2, controlY2,
                                currentX, currentY
                            )
                        }

                        // Complete area path for gradient filling below curve
                        for (i in 1 until chartValues.size) {
                            val prevX = getX(i - 1)
                            val prevY = getY(chartValues[i - 1])
                            val currentX = getX(i)
                            val currentY = getY(chartValues[i])

                            val controlX1 = prevX + (currentX - prevX) / 2f
                            val controlY1 = prevY
                            val controlX2 = prevX + (currentX - prevX) / 2f
                            val controlY2 = currentY

                            areaPath.cubicTo(
                                controlX1, controlY1,
                                controlX2, controlY2,
                                currentX, currentY
                            )
                        }
                        areaPath.lineTo(getX(chartValues.size - 1), h - paddingBottom)
                        areaPath.close()
                    }

                    // 3. Draw area filled gradient
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimaryBlue.copy(alpha = 0.35f), Color.Transparent),
                            startY = paddingTop,
                            endY = h - paddingBottom
                        )
                    )

                    // 4. Draw main line curve
                    drawPath(
                        path = linePath,
                        color = PrimaryBlue,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // 5. Draw interactive dotted vertical line for selected day
                    val selX = getX(selectedDayIndex)
                    val selY = getY(chartValues[selectedDayIndex])
                    drawLine(
                        color = PrimaryBlue.copy(alpha = 0.5f),
                        start = Offset(selX, paddingTop),
                        end = Offset(selX, h - paddingBottom),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )

                    // 6. Draw dots at each day point
                    chartValues.forEachIndexed { idx, valY ->
                        val ptX = getX(idx)
                        val ptY = getY(valY)
                        val isSelected = idx == selectedDayIndex

                        // Outer glowing circle
                        drawCircle(
                            color = if (isSelected) PrimaryBlue else PrimaryBlue.copy(alpha = 0.3f),
                            radius = if (isSelected) 7.dp.toPx() else 4.dp.toPx(),
                            center = Offset(ptX, ptY)
                        )
                        // Inner core white circle
                        drawCircle(
                            color = if (isSelected) Color.White else PrimaryBlue,
                            radius = if (isSelected) 3.5.dp.toPx() else 2.dp.toPx(),
                            center = Offset(ptX, ptY)
                        )
                    }
                }

                // Selected Day Floating Interactive Tooltip overlapping the Canvas
                val selXFraction = selectedDayIndex.toFloat() / (data.size - 1)
                val activeMetricValue = if (selectedMetric == "reach") data[selectedDayIndex].reach else data[selectedDayIndex].profileVisits

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                ) {
                    // Tooltip box positioned dynamically above the selected day coordinate
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val maxW = maxWidth
                        val tooltipXOffset = (maxW * selXFraction) - 50.dp
                        val clampedOffset = tooltipXOffset.coerceIn(0.dp, maxW - 100.dp)

                        Box(
                            modifier = Modifier
                                .offset(x = clampedOffset, y = 4.dp)
                                .background(DeepBlue, RoundedCornerShape(8.dp))
                                .border(1.dp, PrimaryBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = data[selectedDayIndex].label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = String.format("%,d", activeMetricValue),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SecondaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // Days of Week labels below the chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                data.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedDayIndex
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) PrimaryBlue else secondaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedDayIndex = idx }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val context = LocalContext.current
            Button(
                onClick = {
                    exportPdfReport(context, data, viewModel)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("export_analytics_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Export PDF",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.translate("export_analytics"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

fun exportPdfReport(context: Context, data: List<EngagementMetric>, viewModel: AppViewModel) {
    try {
        val pdfDocument = PdfDocument()
        // A4 page: width = 595, height = 842
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        
        val paint = Paint()
        
        // Background color
        paint.color = AndroidColor.WHITE
        canvas.drawRect(0f, 0f, 595f, 842f, paint)
        
        // Primary title - Neebbaba
        paint.color = AndroidColor.parseColor("#005FB0") // PrimaryBlue
        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Neebbaba", 40f, 60f, paint)
        
        // Report Subtitle
        paint.color = AndroidColor.parseColor("#44474E")
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Professional Portfolio Analytics Report", 40f, 85f, paint)
        
        // Divider line
        paint.color = AndroidColor.parseColor("#DEE2F1")
        paint.strokeWidth = 2f
        canvas.drawLine(40f, 105f, 555f, 105f, paint)
        
        // Metadata (Date / Author)
        paint.color = AndroidColor.parseColor("#94A3B8")
        paint.textSize = 10f
        val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        canvas.drawText("Generated on: $timestamp", 40f, 125f, paint)
        canvas.drawText("Secure Professional Portfolio", 400f, 125f, paint)
        
        // KPI block backgrounds
        paint.color = AndroidColor.parseColor("#F3F7FC")
        // Post Reach KPI Card
        canvas.drawRoundRect(40f, 150f, 280f, 230f, 12f, 12f, paint)
        // Profile Visits KPI Card
        canvas.drawRoundRect(315f, 150f, 555f, 230f, 12f, 12f, paint)
        
        // Post Reach text
        paint.color = AndroidColor.parseColor("#44474E")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TOTAL POST REACH", 60f, 180f, paint)
        
        paint.color = AndroidColor.parseColor("#001D34") // DeepBlue
        paint.textSize = 24f
        val totalReach = data.sumOf { it.reach }
        canvas.drawText(String.format("%,d", totalReach), 60f, 210f, paint)
        
        // Profile Visits text
        paint.color = AndroidColor.parseColor("#44474E")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TOTAL PROFILE VISITS", 335f, 180f, paint)
        
        paint.color = AndroidColor.parseColor("#001D34") // DeepBlue
        paint.textSize = 24f
        val totalVisits = data.sumOf { it.profileVisits }
        canvas.drawText(String.format("%,d", totalVisits), 335f, 210f, paint)
        
        // Weekly Data Table Header
        paint.color = AndroidColor.parseColor("#005FB0") // Header row bg
        canvas.drawRect(40f, 260f, 555f, 290f, paint)
        
        paint.color = AndroidColor.WHITE
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DAY", 60f, 278f, paint)
        canvas.drawText("POST REACH", 200f, 278f, paint)
        canvas.drawText("PROFILE VISITS", 380f, 278f, paint)
        
        // Table Data rows
        var currentY = 320f
        val rowHeight = 35f
        
        data.forEachIndexed { index, metric ->
            // Zebra striping background
            if (index % 2 == 0) {
                paint.color = AndroidColor.parseColor("#FAFAFA")
                canvas.drawRect(40f, currentY - 20f, 555f, currentY + 15f, paint)
            }
            
            // Text values
            paint.color = AndroidColor.parseColor("#001D34")
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(metric.label, 60f, currentY, paint)
            canvas.drawText(String.format("%,d", metric.reach), 200f, currentY, paint)
            canvas.drawText(String.format("%,d", metric.profileVisits), 380f, currentY, paint)
            
            // Draw a subtle line between rows
            paint.color = AndroidColor.parseColor("#F1F5F9")
            paint.strokeWidth = 1f
            canvas.drawLine(40f, currentY + 15f, 555f, currentY + 15f, paint)
            
            currentY += rowHeight
        }
        
        // Professional Footer / Signature
        paint.color = AndroidColor.parseColor("#94A3B8")
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText("This report is generated securely from your professional profile. Use it for your portfolio representation.", 40f, 780f, paint)
        
        // Complete current page
        pdfDocument.finishPage(page)
        
        // Write file
        val fileName = "Neebbaba_Analytics_Report_${System.currentTimeMillis()}.pdf"
        var pdfFile: File? = null
        
        // First try to save to Public Downloads via MediaStore if SDK >= 29
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
            }
        }
        
        // Also save to app cache directory to support immediate sharing via Intent
        val cacheFile = File(context.cacheDir, fileName)
        FileOutputStream(cacheFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfFile = cacheFile
        
        pdfDocument.close()
        
        // Notify success
        Toast.makeText(context, viewModel.translate("export_success"), Toast.LENGTH_LONG).show()
        
        // Share Intent
        if (pdfFile != null && pdfFile.exists()) {
            val contentUri = FileProvider.getUriForFile(
                context,
                "com.example.fileprovider",
                pdfFile
            )
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Neebbaba Engagement Analytics Report")
                putExtra(Intent.EXTRA_TEXT, "Here is my professional engagement analytics report from Neebbaba.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(shareIntent, "Share Portfolio Report"))
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, viewModel.translate("export_error") + ": " + e.localizedMessage, Toast.LENGTH_LONG).show()
    }
}
