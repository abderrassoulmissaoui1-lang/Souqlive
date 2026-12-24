package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkBar
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

enum class MainNavTab {
    HOME,
    FRIENDS,
    INBOX,
    PROFILE,
}

enum class HomeTopFeedTab(val labelAr: String) {
    FOR_YOU("لك"),
    FOLLOWING("أتابعه"),
    EXPLORE("المنتجات"),
}

/**
 * Exact TikTok-matching 5-slot bottom navigation bar (RTL Arabic order:
 * الرئيسية | الأصدقاء | + (Create/Live) | صندوق الوارد | الملف الشخصي).
 */
@Composable
fun TikTokBottomNavBar(
    selectedTab: MainNavTab,
    isDarkSurface: Boolean,
    showFriendsDot: Boolean = false,
    inboxBadgeCount: Int = 0,
    onSelectTab: (MainNavTab) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isDarkSurface) TikTokDarkBar.copy(alpha = 0.94f) else TikTokSurfaceWhite,
        label = "tiktok_nav_bg",
    )
    val dividerColor = if (isDarkSurface) Color.White.copy(alpha = 0.12f) else TikTokDivider
    val activeColor = if (isDarkSurface) Color.White else TikTokInk
    val inactiveColor = if (isDarkSurface) Color.White.copy(alpha = 0.64f) else TikTokInkMuted

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(bgColor)
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                TikTokNavItem(
                    label = "الصفحة الرئيسية",
                    selected = selectedTab == MainNavTab.HOME,
                    activeIcon = Icons.Filled.Home,
                    inactiveIcon = Icons.Outlined.Home,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    onClick = { onSelectTab(MainNavTab.HOME) },
                    testTag = "nav_home_tab",
                    modifier = Modifier.weight(1f),
                )
                TikTokNavItem(
                    label = "الأصدقاء",
                    selected = selectedTab == MainNavTab.FRIENDS,
                    activeIcon = Icons.Filled.Group,
                    inactiveIcon = Icons.Outlined.Group,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    showRedDot = showFriendsDot,
                    onClick = { onSelectTab(MainNavTab.FRIENDS) },
                    testTag = "nav_friends_tab",
                    modifier = Modifier.weight(1f),
                )

                // Center TikTok Glowing Cyan/Pink Create / Go-Live "+" button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clickable(onClick = onCreateClick)
                        .testTag("nav_create_live_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(width = 48.dp, height = 30.dp)) {
                        // Cyan offset pill (left in visual coordinates)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 38.dp, height = 28.dp)
                                .offset(x = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TikTokCyan),
                        )
                        // Pink offset pill (right in visual coordinates)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(width = 38.dp, height = 28.dp)
                                .offset(x = (-3).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TikTokPink),
                        )
                        // Solid center pill with crisp "+" icon
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 38.dp, height = 28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDarkSurface) Color.White else TikTokInk),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "إنشاء بث مباشر أو إضافة منتج",
                                tint = if (isDarkSurface) TikTokInk else Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                TikTokNavItem(
                    label = "صندوق الوارد",
                    selected = selectedTab == MainNavTab.INBOX,
                    activeIcon = Icons.Filled.ChatBubble,
                    inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    badgeCount = inboxBadgeCount,
                    onClick = { onSelectTab(MainNavTab.INBOX) },
                    testTag = "nav_inbox_tab",
                    modifier = Modifier.weight(1f),
                )
                TikTokNavItem(
                    label = "الملف الشخصي",
                    selected = selectedTab == MainNavTab.PROFILE,
                    activeIcon = Icons.Filled.Person,
                    inactiveIcon = Icons.Outlined.Person,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    onClick = { onSelectTab(MainNavTab.PROFILE) },
                    testTag = "nav_profile_tab",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TikTokNavItem(
    label: String,
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    activeColor: Color,
    inactiveColor: Color,
    showRedDot: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) activeColor else inactiveColor
    Column(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (selected) activeIcon else inactiveIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 6.dp, y = (-3).dp)
                        .clip(CircleShape)
                        .background(TikTokPink)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (showRedDot) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-1).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TikTokPink),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Exact TikTok-matching top tabs header: Search (left) | لك • أتابعه • استكشف (center) | LIVE TV (right).
 */
@Composable
fun TikTokHomeTopTabsBar(
    selectedTab: HomeTopFeedTab,
    isLightTheme: Boolean,
    onSelectTab: (HomeTopFeedTab) -> Unit,
    onSearchClick: () -> Unit,
    onLiveTvClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColor = if (isLightTheme) TikTokInk else Color.White
    val inactiveColor = if (isLightTheme) TikTokInkMuted else Color.White.copy(alpha = 0.70f)
    val shadow = if (isLightTheme) null else Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 6f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Search Icon
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("tiktok_top_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "بحث",
                    tint = activeColor,
                    modifier = Modifier.size(26.dp),
                )
            }

            // Center: لك | أتابعه | استكشف (RTL order right-to-left: استكشف ← أتابعه ← لك OR exact screenshot order!)
            // Matching Screenshot 020834 & 021544 left-to-right visual order: لك  أتابعه  استكشف
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                HomeTopFeedTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                                onClick = { onSelectTab(tab) },
                            )
                            .padding(vertical = 6.dp)
                            .testTag("home_top_tab_${tab.name}"),
                    ) {
                        Text(
                            text = tab.labelAr,
                            style = TextStyle(
                                color = if (isSelected) activeColor else inactiveColor,
                                fontSize = if (isSelected) 17.sp else 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                shadow = shadow,
                            ),
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isSelected) activeColor else Color.Transparent),
                        )
                    }
                }
            }

            // Right: LIVE TV Icon (opens Go Live or jumps to live broadcasts!)
            IconButton(
                onClick = onLiveTvClick,
                modifier = Modifier.testTag("tiktok_top_live_button"),
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = "البث المباشر",
                            tint = activeColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "مباشر",
                            color = activeColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}
