package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AgreementEntity
import com.example.data.CampaignEntity
import com.example.data.MessageEntity
import com.example.data.UserEntity
import java.text.SimpleDateFormat
import java.util.*

// ==========================================
// 1. Color Palette Definitions
// ==========================================
object CollabXColors {
    val SlateObsidian = Color(0xFF0F172A)
    val SlateCard = Color(0xFF1E293B)
    val SlateAccent = Color(0xFF334155)
    val PrimaryGreen = Color(0xFF10B981)
    val PrimaryIndigo = Color(0xFF6366F1)
    val WarningYellow = Color(0xFFF59E0B)
    val ErrorRed = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF64748B)

    val GradientBG = Brush.verticalGradient(
        colors = listOf(SlateObsidian, Color(0xFF090D16))
    )
    val GradientGreen = Brush.horizontalGradient(
        colors = listOf(Color(0xFF059669), PrimaryGreen)
    )
    val GradientIndigo = Brush.horizontalGradient(
        colors = listOf(Color(0xFF4F46E5), PrimaryIndigo)
    )
}

// ==========================================
// 2. Main Entry Point Shell
// ==========================================
@Composable
fun CollabXApp(viewModel: CollabXViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.users.collectAsStateWithLifecycle()

    var showPersonaSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG),
        bottomBar = {
            CollabXBottomNavigation(
                currentScreen = currentScreen,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top App Bar
            CollabXTopBar(
                currentUser = currentUser,
                onSwitchPersonaClick = { showPersonaSheet = true }
            )

            // Screen Content Routing
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentScreen) {
                    "discover" -> DiscoverScreen(viewModel)
                    "campaign_detail" -> CampaignDetailScreen(viewModel)
                    "agreements" -> AgreementsScreen(viewModel)
                    "agreement_detail" -> AgreementDetailScreen(viewModel)
                    "chat_list" -> ChatListScreen(viewModel)
                    "chat_room" -> ChatRoomScreen(viewModel)
                    "analytics" -> AnalyticsScreen(viewModel)
                    "profile" -> ProfileScreen(viewModel)
                    else -> DiscoverScreen(viewModel)
                }
            }
        }
    }

    if (showPersonaSheet) {
        PersonaSelectionDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            onDismiss = { showPersonaSheet = false },
            onSelectPersona = {
                viewModel.switchPersona(it.id)
                showPersonaSheet = false
            }
        )
    }
}

// ==========================================
// 3. App Bar & Navigation Components
// ==========================================
@Composable
fun CollabXTopBar(
    currentUser: UserEntity?,
    onSwitchPersonaClick: () -> Unit
) {
    Surface(
        color = CollabXColors.SlateObsidian,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "CollabX",
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = CollabXColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Trusted Creator Marketplace",
                    fontSize = 11.sp,
                    color = CollabXColors.PrimaryGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            // Persona Quick Switcher
            Card(
                onClick = onSwitchPersonaClick,
                colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.testTag("switch_persona_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = currentUser?.avatarUrl,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(CollabXColors.SlateAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.widthIn(max = 100.dp)) {
                        Text(
                            text = currentUser?.name ?: "Guest",
                            color = CollabXColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (currentUser?.role == "BRAND") "Brand 🏢" else "Creator 🎬",
                            color = CollabXColors.TextSecondary,
                            fontSize = 9.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch",
                        tint = CollabXColors.PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CollabXBottomNavigation(
    currentScreen: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = CollabXColors.SlateObsidian,
        tonalElevation = 12.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val navItems = listOf(
            Triple("discover", "Discover", Icons.Default.Storefront),
            Triple("agreements", "Contracts", Icons.Default.Gavel),
            Triple("chat_list", "Chats", Icons.Default.Chat),
            Triple("analytics", "Analytics", Icons.Default.BarChart),
            Triple("profile", "Profile", Icons.Default.Person)
        )

        navItems.forEach { (route, label, icon) ->
            val isSelected = currentScreen == route || 
                             (route == "discover" && currentScreen == "campaign_detail") ||
                             (route == "agreements" && currentScreen == "agreement_detail") ||
                             (route == "chat_list" && currentScreen == "chat_room")
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(route) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(text = label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CollabXColors.SlateObsidian,
                    selectedTextColor = CollabXColors.PrimaryGreen,
                    indicatorColor = CollabXColors.PrimaryGreen,
                    unselectedIconColor = CollabXColors.TextMuted,
                    unselectedTextColor = CollabXColors.TextMuted
                ),
                modifier = Modifier.testTag("nav_item_$route")
            )
        }
    }
}

// ==========================================
// 4. Discover Screen (Marketplace & Campaign Creation)
// ==========================================
@Composable
fun DiscoverScreen(viewModel: CollabXViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val creators by viewModel.users.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Explore, 1: Launch (Brands only)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        if (currentUser?.role == "BRAND") {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = CollabXColors.SlateObsidian,
                contentColor = CollabXColors.PrimaryGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = CollabXColors.PrimaryGreen
                    )
                }
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Find Creators", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("find_creators_tab")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Launch Campaign 🚀", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("launch_campaign_tab")
                )
            }
        } else {
            Surface(
                color = CollabXColors.SlateObsidian,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Open Brand Campaigns Opportunity",
                    color = CollabXColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            activeTab = 0
        }

        Box(modifier = Modifier.weight(1f)) {
            if (activeTab == 0) {
                if (currentUser?.role == "BRAND") {
                    val creatorUsers = creators.filter { it.role == "CREATOR" }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(creatorUsers) { creator ->
                            CreatorCard(user = creator, onProposeClick = {
                                val brandCampaign = campaigns.firstOrNull { it.brandId == currentUser?.id }
                                if (brandCampaign != null) {
                                    viewModel.startDealNegotiation(brandCampaign, creator)
                                } else {
                                    // Create a quick starting campaign if brand has nothing
                                    viewModel.createCampaign(
                                        title = "${creator.niche} Content Boost",
                                        description = "Collaborative advertising and visual promotion.",
                                        niche = creator.niche,
                                        budget = 1200.0,
                                        deliverables = "1 Dedicated Video/Post and Social Share"
                                    )
                                }
                            })
                        }
                    }
                } else {
                    val openCampaigns = campaigns.filter { it.status == "OPEN" || it.status == "IN_NEGOTIATION" }
                    if (openCampaigns.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.Campaign,
                            title = "No campaigns open",
                            subtitle = "Check back soon for new opportunities."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(openCampaigns) { campaign ->
                                CampaignCard(campaign = campaign, onSelect = {
                                    viewModel.selectCampaign(campaign.id)
                                })
                            }
                        }
                    }
                }
            } else {
                LaunchCampaignForm(onLaunch = { title, desc, niche, budget, deliverables ->
                    viewModel.createCampaign(title, desc, niche, budget, deliverables)
                    activeTab = 0
                })
            }
        }
    }
}

@Composable
fun CreatorCard(user: UserEntity, onProposeClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(CollabXColors.SlateAccent)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name,
                        color = CollabXColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${user.username} • ${user.socialPlatform}",
                        color = CollabXColors.PrimaryGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = CollabXColors.PrimaryIndigo.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = user.niche,
                        color = CollabXColors.PrimaryIndigo,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = user.bio,
                color = CollabXColors.TextSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = CollabXColors.SlateAccent)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Followers", color = CollabXColors.TextMuted, fontSize = 11.sp)
                    Text(
                        text = formatFollowers(user.followersCount),
                        color = CollabXColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Column {
                    Text(text = "Est. Rate", color = CollabXColors.TextMuted, fontSize = 11.sp)
                    Text(
                        text = "\$${user.rate.toInt()}/Post",
                        color = CollabXColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Button(
                    onClick = onProposeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("propose_button_${user.id}")
                ) {
                    Icon(imageVector = Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Propose Deal", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CampaignCard(campaign: CampaignEntity, onSelect: () -> Unit) {
    Card(
        onClick = onSelect,
        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_card_${campaign.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = campaign.brandAvatar,
                    contentDescription = campaign.brandName,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CollabXColors.SlateAccent)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = campaign.brandName,
                        color = CollabXColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = campaign.title,
                        color = CollabXColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Surface(
                    color = CollabXColors.WarningYellow.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = campaign.niche,
                        color = CollabXColors.WarningYellow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = campaign.description,
                color = CollabXColors.TextSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = CollabXColors.SlateAccent)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = "Budget",
                        tint = CollabXColors.PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "\$${campaign.budget.toInt()}",
                        color = CollabXColors.PrimaryGreen,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Surface(
                    color = CollabXColors.PrimaryIndigo.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = campaign.status,
                        color = CollabXColors.PrimaryIndigo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LaunchCampaignForm(
    onLaunch: (String, String, String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf("Tech & Gadgets") }
    var budget by remember { mutableStateOf("") }
    var deliverables by remember { mutableStateOf("") }

    val niches = listOf("Tech & Gadgets", "Fashion & Lifestyle", "Gaming", "Health & Wellness")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Launch a New Campaign",
                color = CollabXColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Specify deliverables, niche requirements, and secure escrow budget.",
                color = CollabXColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Campaign Title") },
                textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CollabXColors.PrimaryGreen,
                    unfocusedBorderColor = CollabXColors.SlateAccent,
                    focusedLabelColor = CollabXColors.PrimaryGreen,
                    unfocusedLabelColor = CollabXColors.TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_title_input")
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Detailed Campaign Brief") },
                textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CollabXColors.PrimaryGreen,
                    unfocusedBorderColor = CollabXColors.SlateAccent,
                    focusedLabelColor = CollabXColors.PrimaryGreen,
                    unfocusedLabelColor = CollabXColors.TextSecondary
                ),
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_desc_input")
            )
        }

        item {
            Text("Campaign Niche", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                niches.forEach { n ->
                    val isSel = niche == n
                    Surface(
                        color = if (isSel) CollabXColors.PrimaryGreen.copy(alpha = 0.25f) else CollabXColors.SlateCard,
                        border = if (isSel) BorderStroke(1.dp, CollabXColors.PrimaryGreen) else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { niche = n }
                    ) {
                        Text(
                            text = n.substringBefore(" &"),
                            color = if (isSel) CollabXColors.PrimaryGreen else CollabXColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it },
                label = { Text("Escrow Budget ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CollabXColors.PrimaryGreen,
                    unfocusedBorderColor = CollabXColors.SlateAccent,
                    focusedLabelColor = CollabXColors.PrimaryGreen,
                    unfocusedLabelColor = CollabXColors.TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_budget_input")
            )
        }

        item {
            OutlinedTextField(
                value = deliverables,
                onValueChange = { deliverables = it },
                label = { Text("Exact Deliverables") },
                placeholder = { Text("e.g. 1 Instagram Reel, 2 Stories") },
                textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CollabXColors.PrimaryGreen,
                    unfocusedBorderColor = CollabXColors.SlateAccent,
                    focusedLabelColor = CollabXColors.PrimaryGreen,
                    unfocusedLabelColor = CollabXColors.TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_deliverables_input")
            )
        }

        item {
            Button(
                onClick = {
                    val bVal = budget.toDoubleOrNull() ?: 500.0
                    onLaunch(title, description, niche, bVal, deliverables)
                },
                enabled = title.isNotBlank() && description.isNotBlank() && budget.isNotBlank() && deliverables.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("launch_submit_button")
            ) {
                Icon(imageVector = Icons.Default.RocketLaunch, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch Campaign to Marketplace", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// ==========================================
// 5. Campaign Detail Screen (For Creators to Apply)
// ==========================================
@Composable
fun CampaignDetailScreen(viewModel: CollabXViewModel) {
    val campaign by viewModel.selectedCampaign.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val creators by viewModel.users.collectAsStateWithLifecycle()

    if (campaign == null) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.navigateTo("discover") },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CollabXColors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Campaign Opportunity Detail",
                    color = CollabXColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = campaign!!.brandAvatar,
                                contentDescription = campaign!!.brandName,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(CollabXColors.SlateAccent)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = campaign!!.brandName,
                                    color = CollabXColors.TextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = campaign!!.title,
                                    color = CollabXColors.TextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    item { Divider(color = CollabXColors.SlateAccent) }

                    item {
                        Column {
                            Text("The Campaign Brief", color = CollabXColors.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = campaign!!.description,
                                color = CollabXColors.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    item {
                        Column {
                            Text("Campaign Requirements", color = CollabXColors.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    color = CollabXColors.PrimaryGreen.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Escrow Budget", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                        Text(
                                            text = "\$${campaign!!.budget.toInt()}",
                                            color = CollabXColors.PrimaryGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp
                                        )
                                    }
                                }

                                Surface(
                                    color = CollabXColors.PrimaryIndigo.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Niche Target", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                        Text(
                                            text = campaign!!.niche,
                                            color = CollabXColors.PrimaryIndigo,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = CollabXColors.WarningYellow)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Campaign Deliverables", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = campaign!!.deliverables,
                                    color = CollabXColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = CollabXColors.PrimaryGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Protected by CollabX Smart Escrow Agreements.",
                                color = CollabXColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    item {
                        if (currentUser?.role == "CREATOR") {
                            Button(
                                onClick = {
                                    val creatorUser = creators.firstOrNull { it.id == currentUser?.id }
                                    if (creatorUser != null) {
                                        viewModel.startDealNegotiation(campaign!!, creatorUser)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("apply_and_negotiate_button")
                            ) {
                                Icon(imageVector = Icons.Default.Handshake, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apply & Start Negotiation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        } else {
                            Surface(
                                color = CollabXColors.SlateAccent,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "This campaign is published. Creators can find this campaign and apply to negotiate contracts.",
                                    color = CollabXColors.TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. Smart Contracts / Agreements Screen
// ==========================================
@Composable
fun AgreementsScreen(viewModel: CollabXViewModel) {
    val agreements by viewModel.userAgreements.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Surface(
            color = CollabXColors.SlateObsidian,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Smart Contracts & Escrow",
                    color = CollabXColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    text = "Track your active partnerships, digital signatures, and secure escrow.",
                    color = CollabXColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        if (agreements.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Handshake,
                title = "No contracts found",
                subtitle = "Active negotiations, deals, and agreement state will appear here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(agreements) { agreement ->
                    val isBrand = currentUser?.role == "BRAND"
                    val counterPartyName = if (isBrand) agreement.creatorName else agreement.brandName
                    val statusColor = when (agreement.status) {
                        "PENDING" -> CollabXColors.WarningYellow
                        "ACTIVE" -> CollabXColors.PrimaryIndigo
                        "COMPLETED" -> CollabXColors.PrimaryGreen
                        else -> CollabXColors.TextMuted
                    }

                    Card(
                        onClick = { viewModel.selectAgreement(agreement.id) },
                        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("agreement_card_${agreement.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CONTRACT #${1000 + agreement.id}",
                                    color = CollabXColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Surface(
                                    color = statusColor.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = agreement.status,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = agreement.campaignTitle,
                                color = CollabXColors.TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isBrand) Icons.Default.Person else Icons.Default.Business,
                                    contentDescription = null,
                                    tint = CollabXColors.TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "With $counterPartyName",
                                    color = CollabXColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = CollabXColors.SlateAccent)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Contract Rate", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = "\$${agreement.agreedRate.toInt()}",
                                        color = CollabXColors.PrimaryGreen,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Escrow Protection", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (agreement.escrowStatus == "ESCROWED" || agreement.escrowStatus == "RELEASED") CollabXColors.PrimaryGreen else CollabXColors.TextMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = agreement.escrowStatus,
                                            color = if (agreement.escrowStatus == "ESCROWED" || agreement.escrowStatus == "RELEASED") CollabXColors.PrimaryGreen else CollabXColors.TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. Agreement Detail (Escrow & Signing Workflow)
// ==========================================
@Composable
fun AgreementDetailScreen(viewModel: CollabXViewModel) {
    val agreement by viewModel.selectedAgreement.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    if (agreement == null) return

    var signatureInput by remember { mutableStateOf("") }
    var showPaymentSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            IconButton(
                onClick = { viewModel.navigateTo("agreements") },
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CollabXColors.TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Escrow Agreement Details",
                color = CollabXColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "SECURE CONTRACT #${1000 + agreement!!.id}",
                                color = CollabXColors.PrimaryGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = agreement!!.status,
                                color = when (agreement!!.status) {
                                    "PENDING" -> CollabXColors.WarningYellow
                                    "ACTIVE" -> CollabXColors.PrimaryIndigo
                                    "COMPLETED" -> CollabXColors.PrimaryGreen
                                    else -> CollabXColors.TextMuted
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = agreement!!.campaignTitle,
                            color = CollabXColors.TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BRAND", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                Text(agreement!!.brandName, color = CollabXColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CREATOR", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                Text(agreement!!.creatorName, color = CollabXColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = CollabXColors.SlateAccent)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Agreed Budget", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                Text("\$${agreement!!.agreedRate.toInt()}", color = CollabXColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Escrow Status", color = CollabXColors.TextMuted, fontSize = 10.sp)
                                Surface(
                                    color = if (agreement!!.escrowStatus == "UNPAID") CollabXColors.ErrorRed.copy(alpha = 0.15f) else CollabXColors.PrimaryGreen.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = agreement!!.escrowStatus,
                                        color = if (agreement!!.escrowStatus == "UNPAID") CollabXColors.ErrorRed else CollabXColors.PrimaryGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val recipientId = if (currentUser?.role == "BRAND") agreement!!.creatorId else agreement!!.brandId
                        viewModel.openChatRoom(recipientId, agreement!!.campaignId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.SlateCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = CollabXColors.PrimaryGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Chat Securely with Partner", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Contract Agreement Terms",
                            color = CollabXColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = agreement!!.terms,
                            color = CollabXColors.TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Escrow Contract Progress Tracker",
                            color = CollabXColors.TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        ContractStepItem(
                            number = "1",
                            title = "Digital Signatures",
                            description = "Both parties must digitally sign to authorize the contract.",
                            isDone = agreement!!.isSignedByBrand && agreement!!.isSignedByCreator
                        ) {
                            Column(modifier = Modifier.padding(start = 12.dp, top = 6.dp)) {
                                SignStatusRow(name = agreement!!.brandName, isSigned = agreement!!.isSignedByBrand, signatureText = agreement!!.signatureBrand)
                                Spacer(modifier = Modifier.height(4.dp))
                                SignStatusRow(name = agreement!!.creatorName, isSigned = agreement!!.isSignedByCreator, signatureText = agreement!!.signatureCreator)

                                val isMyRoleBrand = currentUser?.role == "BRAND"
                                val haveISigned = if (isMyRoleBrand) agreement!!.isSignedByBrand else agreement!!.isSignedByCreator

                                if (!haveISigned) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = signatureInput,
                                        onValueChange = { signatureInput = it },
                                        label = { Text("Type full name to sign") },
                                        textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CollabXColors.PrimaryGreen,
                                            unfocusedBorderColor = CollabXColors.SlateAccent,
                                            focusedLabelColor = CollabXColors.PrimaryGreen,
                                            unfocusedLabelColor = CollabXColors.TextSecondary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signature_input")
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.signAgreement(agreement!!, signatureInput)
                                            signatureInput = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                                        enabled = signatureInput.isNotBlank(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sign_button")
                                    ) {
                                        Text("Authorize & Sign Contract", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        val signaturesComplete = agreement!!.isSignedByBrand && agreement!!.isSignedByCreator
                        ContractStepItem(
                            number = "2",
                            title = "Fund Multi-Sig Escrow",
                            description = "The brand locks campaign funds in multi-sig escrow contract.",
                            isDone = agreement!!.escrowStatus == "ESCROWED" || agreement!!.escrowStatus == "RELEASED",
                            isEnabled = signaturesComplete
                        ) {
                            if (signaturesComplete && agreement!!.escrowStatus == "UNPAID") {
                                if (currentUser?.role == "BRAND") {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { showPaymentSheet = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryIndigo),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("fund_escrow_trigger")
                                    ) {
                                        Icon(imageVector = Icons.Default.CreditCard, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Fund Escrow Wallet (\$${agreement!!.agreedRate.toInt()})", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Awaiting Brand to fund the escrow with \$${agreement!!.agreedRate.toInt()}.",
                                        color = CollabXColors.WarningYellow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else if (agreement!!.escrowStatus == "ESCROWED" || agreement!!.escrowStatus == "RELEASED") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = CollabXColors.PrimaryGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Funds are securely held in Escrow contract.", color = CollabXColors.PrimaryGreen, fontSize = 12.sp)
                                }
                            }
                        }

                        val escrowFunded = agreement!!.escrowStatus == "ESCROWED" || agreement!!.escrowStatus == "RELEASED"
                        var deliverableLinkInput by remember { mutableStateOf("") }
                        ContractStepItem(
                            number = "3",
                            title = "Submit Campaign Deliverables",
                            description = "Creator uploads deliverable links for verification.",
                            isDone = agreement!!.status == "COMPLETED" || (agreement!!.escrowStatus == "ESCROWED" && agreement!!.status == "ACTIVE" && deliverableLinkInput.isEmpty() && agreement!!.isSignedByCreator),
                            isEnabled = escrowFunded
                        ) {
                            if (escrowFunded && agreement!!.status == "ACTIVE") {
                                if (currentUser?.role == "CREATOR") {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = deliverableLinkInput,
                                        onValueChange = { deliverableLinkInput = it },
                                        label = { Text("Paste Deliverable URL (e.g. Instagram Link)") },
                                        textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CollabXColors.PrimaryGreen,
                                            unfocusedBorderColor = CollabXColors.SlateAccent,
                                            focusedLabelColor = CollabXColors.PrimaryGreen,
                                            unfocusedLabelColor = CollabXColors.TextSecondary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("deliverable_url_input")
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.submitDeliverables(agreement!!, deliverableLinkInput)
                                            deliverableLinkInput = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                                        enabled = deliverableLinkInput.isNotBlank(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("submit_deliverable_button")
                                    ) {
                                        Text("Submit Deliverable URL", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Awaiting creator to upload and complete deliverables.",
                                        color = CollabXColors.TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        val deliverablesSubmitted = escrowFunded
                        ContractStepItem(
                            number = "4",
                            title = "Release Escrow Funds",
                            description = "Brand reviews the deliverables and authorizes direct payment release.",
                            isDone = agreement!!.status == "COMPLETED",
                            isEnabled = deliverablesSubmitted
                        ) {
                            if (deliverablesSubmitted && agreement!!.status == "ACTIVE") {
                                if (currentUser?.role == "BRAND") {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { viewModel.releaseEscrowPayment(agreement!!) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("release_payment_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Release Escrow Funds to Creator", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Awaiting Brand review and payment authorization.",
                                        color = CollabXColors.WarningYellow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else if (agreement!!.status == "COMPLETED") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Payment successfully released! Funds credited to creator wallet.",
                                    color = CollabXColors.PrimaryGreen,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentSheet) {
        SimulatedPaymentDialog(
            amount = agreement!!.agreedRate,
            onDismiss = { showPaymentSheet = false },
            onPaymentSuccess = {
                viewModel.fundEscrow(agreement!!)
                showPaymentSheet = false
            }
        )
    }
}

@Composable
fun ContractStepItem(
    number: String,
    title: String,
    description: String,
    isDone: Boolean,
    isEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> CollabXColors.PrimaryGreen
                            !isEnabled -> CollabXColors.SlateAccent
                            else -> CollabXColors.PrimaryIndigo
                        }
                    )
            ) {
                if (isDone) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = CollabXColors.SlateObsidian, modifier = Modifier.size(16.dp))
                } else {
                    Text(text = number, color = CollabXColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isEnabled) CollabXColors.TextPrimary else CollabXColors.TextMuted,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = description,
                color = CollabXColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            if (isEnabled) {
                content()
            }
        }
    }
}

@Composable
fun SignStatusRow(name: String, isSigned: Boolean, signatureText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, color = CollabXColors.TextSecondary, fontSize = 12.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isSigned) Icons.Default.Verified else Icons.Default.HourglassEmpty,
                contentDescription = null,
                tint = if (isSigned) CollabXColors.PrimaryGreen else CollabXColors.WarningYellow,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isSigned) "Signed" else "Pending",
                color = if (isSigned) CollabXColors.PrimaryGreen else CollabXColors.WarningYellow,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
    if (isSigned && signatureText.isNotBlank()) {
        Text(
            text = signatureText,
            color = CollabXColors.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 6.dp, top = 2.dp)
        )
    }
}

// ==========================================
// 8. Chat & Encrypted Messaging Screen
// ==========================================
@Composable
fun ChatListScreen(viewModel: CollabXViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val agreements by viewModel.userAgreements.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Surface(
            color = CollabXColors.SlateObsidian,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Encrypted Communication",
                    color = CollabXColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    text = "All messages are end-to-end encrypted on-device via AES-256 GCM.",
                    color = CollabXColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        if (agreements.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Chat,
                title = "No active discussions",
                subtitle = "Initiate negotiations with Brands/Creators to start secure encrypted chats."
            )
        } else {
            val distinctContacts = agreements.distinctBy { 
                if (currentUser?.role == "BRAND") it.creatorId else it.brandId 
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(distinctContacts) { agreement ->
                    val isBrand = currentUser?.role == "BRAND"
                    val partnerId = if (isBrand) agreement.creatorId else agreement.brandId
                    val partnerName = if (isBrand) agreement.creatorName else agreement.brandName
                    val partnerAvatar = if (isBrand) "https://images.unsplash.com/photo-1531427186611-ecfd6d936c79?w=150" else "https://images.unsplash.com/photo-1563206767-5b18f218e8de?w=150"

                    Card(
                        onClick = { viewModel.openChatRoom(partnerId, agreement.campaignId) },
                        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("chat_recipient_card_$partnerId")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = partnerAvatar,
                                contentDescription = partnerName,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CollabXColors.SlateAccent)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = partnerName,
                                    color = CollabXColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = CollabXColors.PrimaryGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Secure E2E Link Active",
                                        color = CollabXColors.PrimaryGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = CollabXColors.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatRoomScreen(viewModel: CollabXViewModel) {
    val recipient by viewModel.chatRecipient.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val revealCiphertext by viewModel.revealCiphertext.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }

    if (recipient == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Surface(
            color = CollabXColors.SlateObsidian,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo("chat_list") },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CollabXColors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                AsyncImage(
                    model = recipient!!.avatarUrl,
                    contentDescription = recipient!!.name,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CollabXColors.SlateAccent)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipient!!.name,
                        color = CollabXColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CollabXColors.PrimaryGreen)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AES-256 Connection Secured",
                            color = CollabXColors.PrimaryGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.toggleRevealCiphertext() },
                    modifier = Modifier.testTag("reveal_encryption_toggle")
                ) {
                    Icon(
                        imageVector = if (revealCiphertext) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Inspect encryption",
                        tint = if (revealCiphertext) CollabXColors.WarningYellow else CollabXColors.PrimaryGreen
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateAccent.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = CollabXColors.PrimaryGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (revealCiphertext) "Viewing RAW AES-256 database payloads." else "Decrypted on-device utilizing private key cryptography.",
                    fontSize = 10.sp,
                    color = CollabXColors.TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
        ) {
            items(messages) { message ->
                val isMyMessage = message.senderId == currentUser?.id
                ChatBubble(
                    message = message,
                    isMyMessage = isMyMessage,
                    showCiphertext = revealCiphertext,
                    onDecrypt = { viewModel.decryptMessage(it) }
                )
            }
        }

        Surface(
            color = CollabXColors.SlateObsidian,
            tonalElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Send encrypted message...", color = CollabXColors.TextMuted, fontSize = 13.sp) },
                    textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CollabXColors.PrimaryGreen,
                        unfocusedBorderColor = CollabXColors.SlateAccent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendEncryptedMessage(textInput)
                            textInput = ""
                        }
                    },
                    containerColor = CollabXColors.PrimaryGreen,
                    contentColor = CollabXColors.SlateObsidian,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("chat_send_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: MessageEntity,
    isMyMessage: Boolean,
    showCiphertext: Boolean,
    onDecrypt: (String) -> String
) {
    val alignment = if (isMyMessage) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (isMyMessage) CollabXColors.PrimaryIndigo else CollabXColors.SlateCard
    val shape = if (isMyMessage) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(horizontalAlignment = if (isMyMessage) Alignment.End else Alignment.Start) {
            Surface(
                color = bubbleColor,
                shape = shape,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    val displayText = if (showCiphertext) {
                        message.encryptedContent
                    } else {
                        onDecrypt(message.encryptedContent)
                    }

                    Text(
                        text = displayText,
                        color = CollabXColors.TextPrimary,
                        fontSize = 13.sp,
                        fontFamily = if (showCiphertext) FontFamily.Monospace else FontFamily.Default,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isMyMessage) Color.White.copy(alpha = 0.5f) else CollabXColors.PrimaryGreen,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (showCiphertext) "RAW CIPHER" else "AES E2E",
                            fontSize = 8.sp,
                            color = if (isMyMessage) Color.White.copy(alpha = 0.5f) else CollabXColors.TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatTime(message.timestamp),
                            fontSize = 8.sp,
                            color = if (isMyMessage) Color.White.copy(alpha = 0.6f) else CollabXColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. Analytics Screen (Custom Gradient Charts)
// ==========================================
@Composable
fun AnalyticsScreen(viewModel: CollabXViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allMetrics by viewModel.allMetrics.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
    ) {
        Surface(
            color = CollabXColors.SlateObsidian,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${currentUser?.name ?: "Brand"} Analytics Dashboard",
                    color = CollabXColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    text = "Real-time transaction volumes, views, ROI metrics, and campaigns.",
                    color = CollabXColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        val isBrand = currentUser?.role == "BRAND"
        val userMetrics = if (isBrand) {
            allMetrics
        } else {
            allMetrics.filter { it.creatorId == currentUser?.id }
        }

        if (userMetrics.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.BarChart,
                title = "No analytics data yet",
                subtitle = "Complete campaign smart contracts and escrow payments to generate real-time visual charts."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(text = "Summary Performance Statistics", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isBrand) {
                            val totalSpent = userMetrics.sumOf { it.spent }
                            val totalRev = userMetrics.sumOf { it.revenue }
                            val roi = if (totalSpent > 0) totalRev / totalSpent else 0.0

                            AnalyticsGridItem(title = "Total Ad Spent", value = "\$${totalSpent.toInt()}", modifier = Modifier.weight(1f))
                            AnalyticsGridItem(title = "Total ROI", value = String.format("%.1fx", roi), subtitle = "Return multiplier", modifier = Modifier.weight(1f))
                        } else {
                            val earnings = userMetrics.sumOf { it.spent }
                            val avgEngagement = userMetrics.map { it.engagementRate }.average()

                            AnalyticsGridItem(title = "Total Earnings", value = "\$${earnings.toInt()}", modifier = Modifier.weight(1f))
                            AnalyticsGridItem(title = "Avg Engagement", value = String.format("%.1f%%", if (avgEngagement.isNaN()) 0.0 else avgEngagement), modifier = Modifier.weight(1f))
                        }
                    }
                }

                item {
                    val viewsList = userMetrics.map { it.views.toFloat() }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Impressions & Viewership Reach",
                                color = CollabXColors.TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Track campaign audience reach growth trends.", color = CollabXColors.TextMuted, fontSize = 10.sp)

                            Spacer(modifier = Modifier.height(20.dp))
                            CustomLineChart(data = viewsList)
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isBrand) "Spent vs Revenue Generation" else "Earnings Breakdown by Campaign",
                                color = CollabXColors.TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            if (isBrand) {
                                val spents = userMetrics.map { it.spent.toFloat() }
                                val revenues = userMetrics.map { it.revenue.toFloat() }
                                CustomDoubleBarChart(spents = spents, revenues = revenues)
                            } else {
                                val earnings = userMetrics.map { it.spent.toFloat() }
                                CustomBarChart(data = earnings)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsGridItem(
    title: String,
    value: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = CollabXColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = CollabXColors.PrimaryGreen, fontSize = 22.sp, fontWeight = FontWeight.Black)
            if (subtitle != null) {
                Text(text = subtitle, color = CollabXColors.TextSecondary, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun CustomLineChart(data: List<Float>) {
    val chartData = if (data.isEmpty()) listOf(0f, 0f) else data
    val maxVal = (chartData.maxOrNull() ?: 100f).coerceAtLeast(100f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val width = size.width
        val height = size.height
        val stepX = width / (chartData.size - 1).coerceAtLeast(1)

        val points = chartData.mapIndexed { i, valY ->
            val fraction = valY / maxVal
            Offset(i * stepX, height - (fraction * height * 0.8f))
        }

        val gridLines = 4
        val gridStep = height / gridLines
        for (grid in 0..gridLines) {
            drawLine(
                color = CollabXColors.SlateAccent.copy(alpha = 0.4f),
                start = Offset(0f, grid * gridStep),
                end = Offset(width, grid * gridStep),
                strokeWidth = 1.dp.toPx()
            )
        }

        val pathArea = Path().apply {
            moveTo(0f, height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(width, height)
            close()
        }

        drawPath(
            path = pathArea,
            brush = Brush.verticalGradient(
                colors = listOf(CollabXColors.PrimaryGreen.copy(alpha = 0.4f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        val pathLine = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.forEach { lineTo(it.x, it.y) }
        }

        drawPath(
            path = pathLine,
            color = CollabXColors.PrimaryGreen,
            style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        points.forEach { point ->
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = point
            )
            drawCircle(
                color = CollabXColors.PrimaryGreen,
                radius = 2.dp.toPx(),
                center = point
            )
        }
    }
}

@Composable
fun CustomDoubleBarChart(spents: List<Float>, revenues: List<Float>) {
    val maxVal = (spents.plus(revenues).maxOrNull() ?: 100f).coerceAtLeast(100f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val width = size.width
        val height = size.height
        val barGroupCount = spents.size.coerceAtLeast(1)
        val groupWidth = width / barGroupCount
        val barWidth = groupWidth * 0.3f
        val gap = groupWidth * 0.05f

        for (i in 0 until barGroupCount) {
            val spentVal = spents.getOrNull(i) ?: 0f
            val revVal = revenues.getOrNull(i) ?: 0f

            val spentHeight = (spentVal / maxVal) * height * 0.8f
            val revHeight = (revVal / maxVal) * height * 0.8f

            val startX = i * groupWidth + (groupWidth - barWidth * 2 - gap) / 2

            drawRect(
                brush = CollabXColors.GradientIndigo,
                topLeft = Offset(startX, height - spentHeight),
                size = Size(barWidth, spentHeight)
            )

            drawRect(
                brush = CollabXColors.GradientGreen,
                topLeft = Offset(startX + barWidth + gap, height - revHeight),
                size = Size(barWidth, revHeight)
            )
        }

        drawLine(
            color = CollabXColors.SlateAccent,
            start = Offset(0f, height),
            end = Offset(width, height),
            strokeWidth = 2.dp.toPx()
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(CollabXColors.PrimaryIndigo))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Budget Invested", color = CollabXColors.TextSecondary, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.width(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(CollabXColors.PrimaryGreen))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Campaign Returns", color = CollabXColors.TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
fun CustomBarChart(data: List<Float>) {
    val maxVal = (data.maxOrNull() ?: 100f).coerceAtLeast(100f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val width = size.width
        val height = size.height
        val barCount = data.size.coerceAtLeast(1)
        val barWidth = (width / barCount) * 0.5f
        val stepX = width / barCount

        data.forEachIndexed { i, valY ->
            val barHeight = (valY / maxVal) * height * 0.8f
            val startX = i * stepX + (stepX - barWidth) / 2

            drawRoundRect(
                brush = CollabXColors.GradientGreen,
                topLeft = Offset(startX, height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }

        drawLine(
            color = CollabXColors.SlateAccent,
            start = Offset(0f, height),
            end = Offset(width, height),
            strokeWidth = 2.dp.toPx()
        )
    }
}

// ==========================================
// 10. Profile Screen
// ==========================================
@Composable
fun ProfileScreen(viewModel: CollabXViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    if (currentUser == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CollabXColors.GradientBG)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Your Profile",
            color = CollabXColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = currentUser!!.avatarUrl,
                    contentDescription = currentUser!!.name,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(CollabXColors.SlateAccent)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = currentUser!!.name,
                    color = CollabXColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = currentUser!!.username,
                    color = CollabXColors.PrimaryGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = CollabXColors.PrimaryIndigo.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = currentUser!!.role,
                        color = CollabXColors.PrimaryIndigo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = currentUser!!.bio,
                    color = CollabXColors.TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentUser!!.role == "CREATOR") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("FOLLOWERS", color = CollabXColors.TextMuted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatFollowers(currentUser!!.followersCount), color = CollabXColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("NICHE", color = CollabXColors.TextMuted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(currentUser!!.niche, color = CollabXColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CollabXColors.SlateCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("BRAND REACH", color = CollabXColors.TextMuted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatFollowers(currentUser!!.followersCount), color = CollabXColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        
        Text(
            text = "CollabX Blockchain Multi-Sig Escrow v1.02",
            color = CollabXColors.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ==========================================
// 11. Custom Dialog Sheets & Helper Views
// ==========================================
@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CollabXColors.SlateAccent,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = CollabXColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = CollabXColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PersonaSelectionDialog(
    currentUser: UserEntity?,
    allUsers: List<UserEntity>,
    onDismiss: () -> Unit,
    onSelectPersona: (UserEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Simulation Persona", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Black) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(300.dp)
            ) {
                items(allUsers) { user ->
                    val isCurrent = user.id == currentUser?.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) CollabXColors.PrimaryGreen.copy(alpha = 0.15f) else CollabXColors.SlateCard
                        ),
                        border = if (isCurrent) BorderStroke(1.dp, CollabXColors.PrimaryGreen) else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPersona(user) }
                            .testTag("persona_option_${user.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = user.avatarUrl,
                                contentDescription = user.name,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CollabXColors.SlateAccent)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    color = CollabXColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${user.role} • ${user.niche}",
                                    color = CollabXColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Current",
                                    tint = CollabXColors.PrimaryGreen
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CollabXColors.PrimaryGreen)
            }
        },
        containerColor = CollabXColors.SlateObsidian
    )
}

@Composable
fun SimulatedPaymentDialog(
    amount: Double,
    onDismiss: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    var cardNum by remember { mutableStateOf("4000 1234 5678 9010") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var cardCvv by remember { mutableStateOf("123") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = CollabXColors.PrimaryGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure Escrow Checkout", color = CollabXColors.TextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "You are funding \$${amount.toInt()} into CollabX decentralized Escrow smart contract. Funds will be locked securely until you release them.",
                    color = CollabXColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                OutlinedTextField(
                    value = cardNum,
                    onValueChange = { cardNum = it },
                    label = { Text("Credit Card Number") },
                    textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CollabXColors.PrimaryGreen,
                        unfocusedBorderColor = CollabXColors.SlateAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cardExpiry,
                        onValueChange = { cardExpiry = it },
                        label = { Text("Expiry Date") },
                        textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CollabXColors.PrimaryGreen,
                            unfocusedBorderColor = CollabXColors.SlateAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = cardCvv,
                        onValueChange = { cardCvv = it },
                        label = { Text("CVV") },
                        textStyle = LocalTextStyle.current.copy(color = CollabXColors.TextPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CollabXColors.PrimaryGreen,
                            unfocusedBorderColor = CollabXColors.SlateAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = CollabXColors.PrimaryGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PCI-DSS Compliant • 256-bit SSL Escrow Layer", color = CollabXColors.TextMuted, fontSize = 10.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPaymentSuccess,
                colors = ButtonDefaults.buttonColors(containerColor = CollabXColors.PrimaryGreen),
                modifier = Modifier.testTag("confirm_payment_button")
            ) {
                Text("Lock \$${amount.toInt()} in Escrow", fontWeight = FontWeight.Bold, color = CollabXColors.SlateObsidian)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CollabXColors.ErrorRed)
            }
        },
        containerColor = CollabXColors.SlateObsidian
    )
}

// ==========================================
// 12. Utility Formatters
// ==========================================
fun formatFollowers(count: Int): String {
    return when {
        count >= 1000000 -> String.format("%.1fM", count / 1000000f)
        count >= 1000 -> String.format("%.1fK", count / 1000f)
        else -> count.toString()
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
