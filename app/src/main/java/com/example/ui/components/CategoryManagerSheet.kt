package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProductCategory
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import java.util.UUID

/**
 * Hierarchical Category Management Sheet supporting parent_id relationships:
 * - Main categories (parent_id = null)
 * - Subcategories (parent_id = parent.id)
 * Users can add, edit, reassign parent_id, delete, or restore default Moroccan categories.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryManagerBottomSheet(
    categories: List<ProductCategory>,
    onUpsertCategory: (ProductCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onResetDefaults: () -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mainCategories = remember(categories) { categories.filter { it.parent_id.isNullOrBlank() } }

    var editingId by remember { mutableStateOf<String?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var selectedParentId by remember { mutableStateOf<String?>(null) }

    val resetForm = {
        editingId = null
        nameInput = ""
        selectedParentId = null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 650.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Category, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(22.dp))
                        Text(
                            text = "إدارة التصنيفات (رئيسي / فرعي)",
                            fontFamily = CairoFontFamily,
                            color = TikTokInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(
                        onClick = {
                            onResetDefaults()
                            resetForm()
                            onNotify("تم استرجاع التصنيفات الافتراضية.")
                        },
                        modifier = Modifier.testTag("cat_manager_reset_btn"),
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = "استعادة الافتراضي", tint = TikTokInkMuted)
                    }
                }

                // Add / Edit Form Card
                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, TikTokDivider),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (editingId != null) "تعديل التصنيف" else "إضافة تصنيف جديد",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TikTokInk,
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 28) nameInput = it },
                            placeholder = { Text("اسم التصنيف (مثال: ملابس أو سراويل)") },
                            singleLine = true,
                            colors = tikTokTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cat_manager_name_input"),
                        )

                        Text(
                            text = "التصنيف الأب (parent_id):",
                            color = TikTokInkMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            FilterChip(
                                selected = selectedParentId == null,
                                onClick = { selectedParentId = null },
                                label = { Text("تصنيف رئيسي", fontSize = 11.5.sp) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                            mainCategories.filter { it.id != editingId }.forEach { parent ->
                                FilterChip(
                                    selected = selectedParentId == parent.id,
                                    onClick = { selectedParentId = parent.id },
                                    label = { Text(parent.name, fontSize = 11.5.sp) },
                                    colors = tikTokFilterChipColors(),
                                    border = null,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val clean = nameInput.trim()
                                    if (clean.length < 2) {
                                        onNotify("أدخل اسماً لا يقل عن حرفين.")
                                        return@Button
                                    }
                                    val id = editingId ?: if (selectedParentId == null) {
                                        "cat_${UUID.randomUUID().toString().replace("-", "").take(8)}"
                                    } else {
                                        "sub_${UUID.randomUUID().toString().replace("-", "").take(8)}"
                                    }
                                    onUpsertCategory(
                                        ProductCategory(
                                            id = id,
                                            name = clean,
                                            parent_id = selectedParentId,
                                        )
                                    )
                                    onNotify(if (editingId != null) "تم تعديل التصنيف بنجاح." else "تم إضافة التصنيف بنجاح.")
                                    resetForm()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cat_manager_save_btn"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (editingId != null) "حفظ التعديل" else "إضافة التصنيف", fontWeight = FontWeight.Bold)
                            }
                            if (editingId != null) {
                                OutlinedButton(
                                    onClick = resetForm,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("إلغاء")
                                }
                            }
                        }
                    }
                }

                // Existing Hierarchical Category Tree
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(mainCategories, key = { it.id }) { parent ->
                        val children = categories.filter { it.parent_id == parent.id }
                        Surface(
                            color = TikTokSurfaceWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.9.dp, TikTokDivider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(TikTokPink),
                                    )
                                    Text(
                                        text = parent.name,
                                        fontFamily = CairoFontFamily,
                                        color = TikTokInk,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        color = EmeraldVerified.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = "${children.size} فرعي",
                                            color = EmeraldVerified,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingId = parent.id
                                            nameInput = parent.name
                                            selectedParentId = null
                                        },
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل ${parent.name}", tint = TikTokInkMuted, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            onDeleteCategory(parent.id)
                                            if (editingId == parent.id) resetForm()
                                        },
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف ${parent.name}", tint = TikTokPink, modifier = Modifier.size(18.dp))
                                    }
                                }

                                if (children.isNotEmpty()) {
                                    HorizontalDivider(thickness = 0.5.dp, color = TikTokDivider, modifier = Modifier.padding(vertical = 4.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        children.forEach { child ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.SubdirectoryArrowLeft,
                                                    contentDescription = null,
                                                    tint = TikTokInkMuted,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Text(
                                                    text = child.name,
                                                    color = TikTokInk,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                IconButton(
                                                    onClick = {
                                                        editingId = child.id
                                                        nameInput = child.name
                                                        selectedParentId = child.parent_id
                                                    },
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "تعديل ${child.name}", tint = TikTokInkMuted, modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onDeleteCategory(child.id)
                                                        if (editingId == child.id) resetForm()
                                                    },
                                                ) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف ${child.name}", tint = TikTokPink, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "+ إضافة تصنيف فرعي تحت «${parent.name}»",
                                    color = TikTokPink,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(start = 12.dp, top = 6.dp, bottom = 2.dp)
                                        .clickable {
                                            editingId = null
                                            nameInput = ""
                                            selectedParentId = parent.id
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
