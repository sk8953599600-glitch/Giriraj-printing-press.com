package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.AdminSettingsEntity
import com.example.data.db.CustomerAddressEntity
import com.example.data.db.CustomerEntity
import com.example.data.db.OrderBookingDraft
import com.example.data.db.OrderCalculator
import com.example.data.db.OrderWithDetails
import com.example.data.db.PaymentMethod
import com.example.data.db.ProductWithDetails
import com.example.ui.components.BrandMediaImage
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.VerifiedForest
import com.example.ui.theme.VerifiedForestBg
import com.example.ui.theme.WhatsAppGreen
import com.example.util.MediaStorageManager
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun OrderBookingScreen(
    productItem: ProductWithDetails,
    initialSize: String,
    initialGsm: String,
    initialColor: String,
    initialRate: Double,
    initialRateUnit: String,
    customer: CustomerEntity?,
    savedAddresses: List<CustomerAddressEntity>,
    adminOrderSettings: AdminSettingsEntity,
    isSubmitting: Boolean,
    confirmedOrder: OrderWithDetails?,
    onBack: () -> Unit,
    onImportImage: suspend (Uri) -> String?,
    onRequireCustomerLogin: (() -> Unit) -> Unit,
    onSubmitOrder: (OrderBookingDraft) -> Unit,
    onOpenMyOrders: () -> Unit,
    onResendWhatsApp: (OrderWithDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val product = productItem.product

    // Confirmation View after booking succeeds!
    if (confirmedOrder != null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = VerifiedForestBg, modifier = Modifier.size(84.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedForest, modifier = Modifier.size(48.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Order Saved Successfully!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(6.dp))
            Text("Order ID: ${confirmedOrder.order.orderCode}", style = MaterialTheme.typography.headlineMedium.copy(color = PressBurgundy))
            Spacer(Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Product: ${confirmedOrder.primaryItem?.productName ?: product.name}", style = MaterialTheme.typography.titleSmall)
                    Text("Estimated Total: ${WhatsAppHelper.formatInr(confirmedOrder.order.totalAmount)}", style = MaterialTheme.typography.titleMedium.copy(color = PressBurgundy, fontWeight = FontWeight.Bold))
                    Text("Payment: ${confirmedOrder.order.paymentMethod} (${confirmedOrder.order.paymentStatus})", style = MaterialTheme.typography.bodySmall)
                    Text("Order Status: ${confirmedOrder.order.orderStatus}", style = MaterialTheme.typography.bodySmall)
                    Text("Saved permanently in your Order History.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onResendWhatsApp(confirmedOrder) },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Rounded.Chat, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open WhatsApp Notification")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenMyOrders,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("View My Orders") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Back to Catalog") }
        }
        return
    }

    // Unique idempotency key per booking session prevents accidental double submission
    val idempotencyKey = remember(product.id) { UUID.randomUUID().toString() }

    var size by remember { mutableStateOf(initialSize.ifBlank { product.sizeDimensions }) }
    var color by remember { mutableStateOf(initialColor.ifBlank { productItem.colorList.firstOrNull() ?: "White" }) }
    var gsm by remember { mutableStateOf(initialGsm.ifBlank { product.gsm }) }
    var handleType by remember { mutableStateOf(product.handleType) }
    var printingRequirement by remember { mutableStateOf("Custom Logo Printing") }
    var logoPath by remember { mutableStateOf("") }

    val defaultQtyDigits = remember(product.moq) {
        product.moq.filter { it.isDigit() }.ifBlank { "1000" }
    }
    var quantityText by remember { mutableStateOf(defaultQtyDigits) }
    val quantityInt = quantityText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val estimatedTotal = remember(quantityInt, initialRate, initialRateUnit) {
        OrderCalculator.estimateTotal(quantityInt, initialRate, initialRateUnit)
    }

    val initialDefaultAddress = remember(savedAddresses, customer) {
        savedAddresses.firstOrNull { it.isDefault }?.let { "${it.fullAddress}, ${it.city} ${it.pincode}".trim(' ', ',') }
            ?: customer?.defaultAddress
            ?: ""
    }
    var deliveryAddress by remember(initialDefaultAddress) { mutableStateOf(initialDefaultAddress) }
    var specialInstructions by remember { mutableStateOf("") }

    var paymentMethod by remember { mutableStateOf(PaymentMethod.UPI) }
    var utrNumber by remember { mutableStateOf("") }
    var paymentScreenshotPath by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportImage(uri)?.let { logoPath = it } }
    }
    val screenshotPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportImage(uri)?.let { paymentScreenshotPath = it } }
    }

    val doSubmit: () -> Unit = {
        val draft = OrderBookingDraft(
            productId = product.id,
            productName = product.name,
            categoryName = product.categoryName,
            imageUriOrRes = productItem.coverImage?.uriOrResName ?: "",
            isResourceImage = productItem.coverImage?.isResource ?: false,
            material = product.material,
            size = size,
            color = color,
            gsm = gsm,
            handleType = handleType,
            printingRequirement = printingRequirement,
            logoFileUri = logoPath,
            quantity = quantityInt,
            rate = initialRate,
            rateUnit = initialRateUnit,
            deliveryAddress = deliveryAddress,
            specialInstructions = specialInstructions,
            paymentMethod = paymentMethod,
            utrNumber = utrNumber,
            paymentScreenshotUri = paymentScreenshotPath,
            idempotencyKey = idempotencyKey
        )
        onSubmitOrder(draft)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Book Carry Bag Order", style = MaterialTheme.typography.titleLarge)
                    Text(product.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Product Summary Strip
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrandMediaImage(
                        uriOrResName = productItem.coverImage?.uriOrResName ?: "",
                        isResource = productItem.coverImage?.isResource ?: false,
                        contentDescription = product.name,
                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.categoryName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text(product.name, style = MaterialTheme.typography.titleSmall)
                        Text("${product.material} • ${MediaStorageManager.formatPrice(initialRate, initialRateUnit)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Bag Specifications
            Text("Bag Specifications", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = size, onValueChange = { size = it }, label = { Text("Size") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = gsm, onValueChange = { gsm = it }, label = { Text("GSM") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text("Color") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = handleType, onValueChange = { handleType = it }, label = { Text("Handle Type") }, singleLine = true, modifier = Modifier.weight(1f))
            }

            Text("Printing Requirement", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Custom Logo Printing", "Single Color Print", "Multicolor Print", "Gold Foil Print", "Plain (No Print)")) { req ->
                    FilterChip(
                        selected = printingRequirement == req,
                        onClick = { printingRequirement = req },
                        label = { Text(req) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Logo / Design Upload
            OutlinedButton(
                onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (logoPath.isBlank()) "Upload Logo / Design File (Optional)" else "Logo / Design Attached ✓")
            }
            if (logoPath.isNotBlank()) {
                BrandMediaImage(logoPath, false, "Selected logo preview", modifier = Modifier.size(84.dp).clip(RoundedCornerShape(10.dp)))
            }

            // Quantity & Live Estimated Amount
            OutlinedTextField(
                value = quantityText,
                onValueChange = { quantityText = it.filter { c -> c.isDigit() } },
                label = { Text("Order Quantity (${OrderCalculator.quantityLabelForRateUnit(initialRateUnit)}) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("booking_quantity_input")
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Estimated Total Amount", style = MaterialTheme.typography.labelMedium)
                        Text("Rate: ${WhatsAppHelper.formatInr(initialRate)} (${initialRateUnit})", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = WhatsAppHelper.formatInr(estimatedTotal),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = PressBurgundy
                    )
                }
            }

            // Delivery Address
            if (savedAddresses.isNotEmpty()) {
                Text("Saved Addresses", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(savedAddresses, key = { it.id }) { addr ->
                        val textVal = "${addr.fullAddress}, ${addr.city} ${addr.pincode}".trim(' ', ',')
                        FilterChip(
                            selected = deliveryAddress == textVal,
                            onClick = { deliveryAddress = textVal },
                            label = { Text(addr.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = deliveryAddress,
                onValueChange = { deliveryAddress = it },
                label = { Text("Delivery Address *") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("booking_address_input")
            )
            OutlinedTextField(
                value = specialInstructions,
                onValueChange = { specialInstructions = it },
                label = { Text("Special Instructions (Optional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // Payment Options & UPI Tracking
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = PressBurgundy)
                Text("Payment Method", style = MaterialTheme.typography.titleMedium)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PaymentMethod.ALL) { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            if (paymentMethod == PaymentMethod.UPI) {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MetallicGold)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Pay via UPI (Manual Admin Verification)", style = MaterialTheme.typography.titleSmall, color = PressBurgundy)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(adminOrderSettings.upiPayeeName, style = MaterialTheme.typography.labelLarge)
                                Text(adminOrderSettings.upiId, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            IconButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("UPI ID", adminOrderSettings.upiId))
                                Toast.makeText(context, "UPI ID copied!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID")
                            }
                        }
                        Text(
                            text = "Note: Selecting UPI or uploading a screenshot does NOT auto-confirm payment. Status stays Pending/Submitted until Admin verifies.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = utrNumber,
                            onValueChange = { utrNumber = it },
                            label = { Text("UPI Transaction ID / UTR (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { screenshotPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (paymentScreenshotPath.isBlank()) "Upload Payment Screenshot (Optional)" else "Payment Screenshot Attached ✓")
                        }
                    }
                }
            } else if (paymentMethod == PaymentMethod.BANK_TRANSFER) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(adminOrderSettings.bankDetails, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }

            if (customer == null) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "You'll verify your mobile number with a quick OTP when tapping Submit Order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (!formError.isNullOrBlank()) {
                Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(10.dp))
        }

        // Sticky Submit Footer
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        when {
                            quantityInt <= 0 -> formError = "Enter a valid order quantity greater than 0."
                            deliveryAddress.isBlank() -> formError = "Please enter your delivery address."
                            else -> {
                                formError = null
                                if (customer == null) {
                                    onRequireCustomerLogin { doSubmit() }
                                } else {
                                    doSubmit()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_order_button")
                ) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSubmitting) "Saving Order…" else "PLACE ORDER • ${WhatsAppHelper.formatInr(estimatedTotal)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
