package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Friend
import com.example.data.model.LiveStream
import com.example.ui.components.coverDrawableFor
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

/**
 * TikTok-style Friends tab ("الأصدقاء") showing LIVE seller stories, user's friends,
 * and suggested Moroccan merchants to follow / add.
 */
@Composable
fun TikTokFriendsTab(
    friends: List<Friend>,
    streams: List<LiveStream>,
    friendIds: Set<String>,
    isSignedIn: Boolean,
    onAddFriend: (LiveStream) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onOpenStream: (LiveStream) -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(TikTokSurfaceWhite)
                .statusBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "الأصدقاء والمتاجر المتابَعة",
                    color = TikTokInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // LIVE Stories Row
                item {
                    Text(
                        text = "متاجر مباشرة الآن",
                        color = TikTokInkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(streams, key = { "story_${it.id}" }) { st ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { onOpenStream(st) },
                            ) {
                                Box(contentAlignment = Alignment.BottomCenter) {
                                    Image(
                                        painter = painterResource(coverDrawableFor(st.coverKey)),
                                        contentDescription = st.sellerName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .border(2.5.dp, TikTokPink, CircleShape)
                                            .padding(3.dp)
                                            .clip(CircleShape),
                                    )
                                    Surface(
                                        color = TikTokPink,
                                        shape = RoundedCornerShape(4.dp),
                                    ) {
                                        Text(
                                            text = "مباشر",
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = st.sellerName,
                                    color = TikTokInk,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (!isSignedIn) {
                    item {
                        Surface(
                            color = TikTokInputBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "سجّل الدخول لإضافة أصدقائك ومشاركة المنتجات معهم",
                                    color = TikTokInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Button(
                                    onClick = onSignInClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp).testTag("friends_signin_btn"),
                                ) {
                                    Text("تسجيل الدخول", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (friends.isNotEmpty()) {
                    item {
                        Text(
                            text = "أصدقاؤك (${friends.size})",
                            color = TikTokInkMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                        )
                    }
                    items(friends, key = { "fr_${it.friendId}" }) { fr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(TikTokCyan.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = fr.friendName.take(1).ifBlank { "ص" },
                                    color = TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fr.friendName, color = TikTokInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(fr.friendCity.ifBlank { "المغرب" }, color = TikTokInkMuted, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onRemoveFriend(fr.friendId) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "إزالة الصديق", tint = TikTokInkMuted)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "حسابات مقترحة لك",
                        color = TikTokInkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                    )
                }

                items(streams, key = { "sug_${it.id}" }) { st ->
                    val isAdded = st.sellerId in friendIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenStream(st) }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(coverDrawableFor(st.coverKey)),
                            contentDescription = st.sellerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(52.dp).clip(CircleShape),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = st.sellerName,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TikTokInkMuted, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${st.sellerCity} • ${st.category}",
                                    color = TikTokInkMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (isAdded) {
                            OutlinedButton(
                                onClick = { onRemoveFriend(st.sellerId) },
                                border = BorderStroke(1.dp, TikTokDivider),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = TikTokInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("أصدقاء", color = TikTokInk, fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = { onAddFriend(st) },
                                colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("متابعة", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
