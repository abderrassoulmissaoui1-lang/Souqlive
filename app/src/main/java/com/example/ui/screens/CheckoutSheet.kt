package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCatalog
import com.example.data.model.DeliveryModeOption
import com.example.data.model.LiveStream
import com.example.data.model.PaymentMethodOption
import com.example.data.model.Product
import com.example.data.model.UserProfile
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutBottomSheet(
    stream: LiveStream,
    product: Product,
    initialColor: String,
    initialSize: String,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitOrder: (
        color: String,
        size: String,
        quantity: Long,
        deliveryFee: Double,
        paymentMethod: String,
        deliveryMode: String,
        buyerCity: String,
        buyerAddress: String,
        buyerPhone: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quantity by remember { mutableLongStateOf(1L) }
    var paymentMethod by remember { mutableStateOf(PaymentMethodOption.COD.code) }
    var deliveryMode by remember {
        mutableStateOf(
            if (stream.deliveryInCity) DeliveryModeOption.SAME_CITY.code
            else DeliveryModeOption.NATIONAL_SHIPPING.code
        )
    }
    var buyerCity by remember { mutableStateOf(userProfile?.city ?: stream.sellerCity) }
    var buyerAddress by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf(userProfile?.whatsappNumber ?: "") }

    val deliveryFee = when (deliveryMode) {
        DeliveryModeOption.PICKUP.code -> 0.0
        DeliveryModeOption.SAME_CITY.code -> stream.deliveryFeeMad
        else -> (stream.deliveryFeeMad + 20.0).coerceAtLeast(30.0)
    }
    val totalPrice = product.price * quantity + deliveryFee
    val symbol = AppCatalog.currencySymbol(product.currency)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "إتمام الطلب داخل التطبيق",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TikTokInk,
                    fontWeight = FontWeight.Bold,
                )

                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium, color = TikTokInk, fontWeight = FontWeight.Bold)
                            Text(
                                text = "اللون: $initialColor • المقاس: $initialSize",
                                style = MaterialTheme.typography.bodySmall,
                                color = TikTokInkMuted,
                            )
                        }
                        Text(
                            text = "${product.price.toInt()} $symbol",
                            style = MaterialTheme.typography.titleLarge,
                            color = TikTokPink,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Quantity stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("الكمية المطلوبة", style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1L) quantity -= 1L },
                                modifier = Modifier.testTag("checkout_qty_minus"),
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص الكمية", tint = TikTokInk)
                            }
                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                            IconButton(
                                onClick = { if (quantity < product.stockQuantity.coerceAtLeast(1L)) quantity += 1L },
                                modifier = Modifier.testTag("checkout_qty_plus"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة الكمية", tint = TikTokPink)
                            }
                        }
                    }
                }

                // Delivery mode
                Text("طريقة التوصيل", style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DeliveryModeOption.entries.forEach { mode ->
                        val active = deliveryMode == mode.code
                        Surface(
                            color = if (active) TikTokPink else TikTokInputBg,
                            shape = RoundedCornerShape(10.dp),
                            border = if (active) null else BorderStroke(0.8.dp, TikTokDivider),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { deliveryMode = mode.code },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = mode.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) androidx.compose.ui.graphics.Color.White else TikTokInk,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Payment methods (all methods supported)
                Text("طريقة الدفع", style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethodOption.entries.forEach { option ->
                        val active = paymentMethod == option.code
                        Surface(
                            color = if (active) TikTokPink.copy(alpha = 0.08f) else TikTokInputBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 0.8.dp,
                                color = if (active) TikTokPink else TikTokDivider,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { paymentMethod = option.code }
                                .testTag("payment_option_${option.code}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(option.labelAr, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                                    Text(option.subtitleAr, style = MaterialTheme.typography.bodySmall, color = TikTokInkMuted)
                                }
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "مختار",
                                        tint = TikTokPink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = buyerCity,
                    onValueChange = { if (it.length <= 60) buyerCity = it },
                    label = { Text("المدينة") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = buyerAddress,
                    onValueChange = { if (it.length <= 200) buyerAddress = it },
                    label = { Text("العنوان أو الحي") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_address_input"),
                )
                OutlinedTextField(
                    value = buyerPhone,
                    onValueChange = { if (it.length <= 24) buyerPhone = it },
                    label = { Text("رقم الهاتف / واتساب للتأكيد") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_phone_input"),
                )

                // Summary
                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ثمن التوصيل", style = MaterialTheme.typography.bodySmall, color = TikTokInkSecondary)
                            Text("${deliveryFee.toInt()} $symbol", style = MaterialTheme.typography.bodySmall, color = TikTokInk, fontWeight = FontWeight.Medium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الإجمالي النهائي", style = MaterialTheme.typography.titleMedium, color = TikTokInk, fontWeight = FontWeight.Bold)
                            Text(
                                "${totalPrice.toInt()} $symbol",
                                style = MaterialTheme.typography.titleLarge,
                                color = TikTokPink,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                TikTokPrimaryButton(
                    text = "تأكيد الطلب (${totalPrice.toInt()} $symbol)",
                    icon = Icons.Filled.ShoppingCartCheckout,
                    enabled = buyerCity.trim().length >= 2 && buyerAddress.trim().length >= 4 && buyerPhone.trim().length >= 6,
                    isBusy = isBusy,
                    height = 52.dp,
                    onClick = {
                        onSubmitOrder(
                            initialColor,
                            initialSize,
                            quantity,
                            deliveryFee,
                            paymentMethod,
                            deliveryMode,
                            buyerCity,
                            buyerAddress,
                            buyerPhone,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "confirm_order_button",
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
