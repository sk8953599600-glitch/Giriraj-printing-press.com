package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.CustomerAddressEntity
import com.example.data.db.CustomerEntity
import com.example.data.db.OrderStatus
import com.example.data.db.OrderWithDetails
import com.example.data.db.PaymentMethod
import com.example.data.db.PaymentStatus
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.SmallPillBadge
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldLight
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.PressBurgundyDark
import com.example.ui.theme.VerifiedForest
import com.example.ui.theme.VerifiedForestBg
import com.example.ui.theme.WhatsAppGreen
import com.example.util.WhatsAppHelper
import com.example.viewmodel.OtpChallengeState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomerProfileOrdersScreen(
    customer: CustomerEntity?,
    addresses: List<CustomerAddressEntity>,
    orders: List<OrderWithDetails>,
    otpState: OtpChallengeState,
    onRequestOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResetOtp: () -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onAddAddress: (String, String, String, String, Boolean) -> Unit,
    onSetDefaultAddress: (Int) -> Unit,
    onDeleteAddress: (CustomerAddressEntity) -> Unit,
    onImportImage: suspend (Uri) -> String?,
    onSubmitPaymentProof: (Int, Int, String, String) -> Unit,
    onSendOrderWhatsApp: (OrderWithDetails) -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (customer == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "MY ORDERS & ACCOUNT",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Track Your Carry Bag Orders",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Register or sign in with your mobile number to book bulk orders and view complete history.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            CustomerAuthContent(
                otpState = otpState,
                onRequestOtp = onRequestOtp,
                onVerifyOtp = onVerifyOtp,
                onChangeMobile = onResetOtp
            )
            Spacer(Modifier.height(80.dp))
        }
        return
    }

    var filterStatus by remember { mutableStateOf("All") }
    var selectedOrder by remember { mutableStateOf<OrderWithDetails?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val totalCount = orders.size
    val pendingCount = orders.count { it.order.orderStatus in OrderStatus.PENDING_GROUP }
    val completedCount = orders.count { it.order.orderStatus == OrderStatus.DELIVERED }
    val cancelledCount = orders.count { it.order.orderStatus == OrderStatus.CANCELLED }

    val filteredOrders = remember(orders, filterStatus) {
        when (filterStatus) {
            "Pending" -> orders.filter { it.order.orderStatus in OrderStatus.PENDING_GROUP }
            "Delivered" -> orders.filter { it.order.orderStatus == OrderStatus.DELIVERED }
            "Cancelled" -> orders.filter { it.order.orderStatus == OrderStatus.CANCELLED }
            else -> orders
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Customer Profile Hero Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(PressBurgundyDark, PressBurgundy)))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MetallicGold.copy(alpha = 0.25f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MetallicGoldLight, modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = customer.fullName.ifBlank { "Customer ${customer.customerCode}" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${customer.customerCode} • +91 ${customer.mobileNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MetallicGoldLight
                            )
                            if (customer.businessName.isNotBlank()) {
                                Text(customer.businessName, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                    Row {
                        IconButton(onClick = { showProfileDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile & addresses", tint = Color.White)
                        }
                        IconButton(onClick = onLogout, modifier = Modifier.testTag("customer_logout_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = Color.White)
                        }
                    }
                }

                // 4 Customer Stats
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CustomerStatTile("Total", "$totalCount", Modifier.weight(1f))
                    CustomerStatTile("Pending", "$pendingCount", Modifier.weight(1f))
                    CustomerStatTile("Completed", "$completedCount", Modifier.weight(1f))
                    CustomerStatTile("Cancelled", "$cancelledCount", Modifier.weight(1f))
                }
            }
        }

        // Filter Chips + Section Heading
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My Order History", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Addresses (${addresses.size})")
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("All", "Pending", "Delivered", "Cancelled")) { label ->
                        FilterChip(
                            selected = filterStatus == label,
                            onClick = { filterStatus = label },
                            label = { Text(label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Text("No orders here yet", style = MaterialTheme.typography.titleMedium)
                        Text("Open any carry bag in Catalog and tap BOOK ORDER.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onBrowseCatalog) {
                            Text("Browse Carry Bags")
                        }
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.order.id }) { details ->
                CustomerOrderCard(
                    details = details,
                    onClick = { selectedOrder = details },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    selectedOrder?.let { current ->
        val fresh = orders.firstOrNull { it.order.id == current.order.id } ?: current
        CustomerOrderDetailDialog(
            details = fresh,
            onDismiss = { selectedOrder = null },
            onImportImage = onImportImage,
            onSubmitPaymentProof = onSubmitPaymentProof,
            onResendWhatsApp = { onSendOrderWhatsApp(fresh) }
        )
    }

    if (showProfileDialog) {
        EditCustomerProfileDialog(
            customer = customer,
            addresses = addresses,
            onDismiss = { showProfileDialog = false },
            onSaveProfile = onUpdateProfile,
            onAddAddress = onAddAddress,
            onSetDefault = onSetDefaultAddress,
            onDeleteAddress = onDeleteAddress
        )
    }
}

@Composable
private fun CustomerStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
fun orderStatusColors(status: String): Pair<Color, Color> = when (status) {
    OrderStatus.DELIVERED -> VerifiedForestBg to VerifiedForest
    OrderStatus.CANCELLED -> Color(0xFFFCE8E6) to AlertCrimson
    OrderStatus.DISPATCHED, OrderStatus.READY_FOR_DISPATCH -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
    else -> Color(0xFFF7EBD2) to PressBurgundyDark
}

@Composable
fun paymentStatusColors(status: String): Pair<Color, Color> = when (status) {
    PaymentStatus.VERIFIED -> VerifiedForestBg to VerifiedForest
    PaymentStatus.FAILED -> Color(0xFFFCE8E6) to AlertCrimson
    PaymentStatus.SUBMITTED -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
    else -> Color(0xFFFFF4CC) to Color(0xFF7D5700)
}

@Composable
private fun CustomerOrderCard(
    details: OrderWithDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val o = details.order
    val item = details.primaryItem
    val spec = details.primarySpec
    val (statusBg, statusFg) = orderStatusColors(o.orderStatus)
    val (payBg, payFg) = paymentStatusColors(o.paymentStatus)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("customer_order_card_${o.orderCode}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(o.orderCode, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    Text("${o.orderDate} • ${o.orderTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SmallPillBadge(o.orderStatus, statusBg, statusFg)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                BrandMediaImage(
                    uriOrResName = item?.imageUriOrRes ?: "",
                    isResource = item?.isResourceImage ?: false,
                    contentDescription = item?.productName,
                    modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(item?.productName ?: "Carry Bag Order", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (spec != null) {
                        Text("${spec.size} • ${spec.gsm} • ${spec.color}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    Text("Qty: ${item?.quantity ?: 0} ${item?.quantityUnit ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(WhatsAppHelper.formatInr(o.totalAmount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    SmallPillBadge("${o.paymentMethod}: ${o.paymentStatus}", payBg, payFg)
                }
            }
        }
    }
}

@Composable
private fun CustomerOrderDetailDialog(
    details: OrderWithDetails,
    onDismiss: () -> Unit,
    onImportImage: suspend (Uri) -> String?,
    onSubmitPaymentProof: (Int, Int, String, String) -> Unit,
    onResendWhatsApp: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val o = details.order
    val item = details.primaryItem
    val spec = details.primarySpec
    val payment = details.latestPayment

    var utrInput by remember(payment?.id) { mutableStateOf(payment?.utrNumber ?: "") }
    var screenshotPath by remember(payment?.id) { mutableStateOf(payment?.screenshotUri ?: "") }

    val proofPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportImage(uri)?.let { screenshotPath = it } }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Order ${o.orderCode}", style = MaterialTheme.typography.headlineMedium)
                        Text("${o.orderDate} at ${o.orderTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
                }

                if (item != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        BrandMediaImage(item.imageUriOrRes, item.isResourceImage, item.productName, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
                        Column {
                            Text(item.productName, style = MaterialTheme.typography.titleSmall)
                            Text("${item.quantity} ${item.quantityUnit} × ${WhatsAppHelper.formatInr(item.rate)} (${item.rateUnit})", style = MaterialTheme.typography.bodySmall)
                            Text("Total: ${WhatsAppHelper.formatInr(o.totalAmount)}", style = MaterialTheme.typography.titleMedium.copy(color = PressBurgundy, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                HorizontalDivider()
                if (spec != null) {
                    Text("Specifications", style = MaterialTheme.typography.titleSmall)
                    Text("Material: ${spec.material}\nSize: ${spec.size}\nColor: ${spec.color}\nGSM: ${spec.gsm}\nHandle: ${spec.handleType}\nPrinting: ${spec.printingRequirement}", style = MaterialTheme.typography.bodySmall)
                    if (spec.logoFileUri.isNotBlank()) {
                        Text("Uploaded Logo / Design:", style = MaterialTheme.typography.labelSmall)
                        BrandMediaImage(spec.logoFileUri, false, "Uploaded logo", modifier = Modifier.size(90.dp).clip(RoundedCornerShape(10.dp)))
                    }
                }
                Text("Delivery Address: ${o.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                if (o.specialInstructions.isNotBlank()) {
                    Text("Special Notes: ${o.specialInstructions}", style = MaterialTheme.typography.bodySmall)
                }

                HorizontalDivider()
                if (payment != null) {
                    Text("Payment: ${payment.method} (${payment.status})", style = MaterialTheme.typography.titleSmall)
                    if (payment.status != PaymentStatus.VERIFIED && payment.method == PaymentMethod.UPI) {
                        Text("Submit or update your UPI Transaction ID / screenshot below. Payment is verified manually by Giriraj Printing Press.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = utrInput, onValueChange = { utrInput = it }, label = { Text("UPI Transaction ID / UTR") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.height(48.dp)) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (screenshotPath.isBlank()) "Upload Proof" else "Screenshot ✓")
                            }
                            Button(
                                onClick = { onSubmitPaymentProof(o.id, payment.id, utrInput, screenshotPath) },
                                modifier = Modifier.height(48.dp)
                            ) { Text("Submit Proof") }
                        }
                    } else if (payment.utrNumber.isNotBlank()) {
                        Text("UTR / Reference: ${payment.utrNumber}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()
                Text("Status Timeline", style = MaterialTheme.typography.titleSmall)
                val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH) }
                details.orderedHistory.forEach { entry ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PressBurgundy, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Column {
                            Text("${entry.status} • ${fmt.format(Date(entry.changedAt))}", style = MaterialTheme.typography.labelMedium)
                            if (entry.note.isNotBlank()) Text(entry.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Button(
                    onClick = onResendWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Order Summary on WhatsApp")
                }
            }
        }
    }
}

@Composable
private fun EditCustomerProfileDialog(
    customer: CustomerEntity,
    addresses: List<CustomerAddressEntity>,
    onDismiss: () -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onAddAddress: (String, String, String, String, Boolean) -> Unit,
    onSetDefault: (Int) -> Unit,
    onDeleteAddress: (CustomerAddressEntity) -> Unit
) {
    var name by remember(customer) { mutableStateOf(customer.fullName) }
    var business by remember(customer) { mutableStateOf(customer.businessName) }
    var defaultAddr by remember(customer) { mutableStateOf(customer.defaultAddress) }

    var newLabel by remember { mutableStateOf("Shop") }
    var newAddr by remember { mutableStateOf("") }
    var newCity by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Profile & Addresses", style = MaterialTheme.typography.headlineMedium)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = business, onValueChange = { business = it }, label = { Text("Business / Shop Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = defaultAddr, onValueChange = { defaultAddr = it }, label = { Text("Primary Delivery Address") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onSaveProfile(name, business, defaultAddr) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Save Profile") }

                HorizontalDivider()
                Text("Saved Delivery Addresses (${addresses.size})", style = MaterialTheme.typography.titleSmall)
                addresses.forEach { addr ->
                    Surface(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, if (addr.isDefault) PressBurgundy else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${addr.label}${if (addr.isDefault) " (Default)" else ""}", style = MaterialTheme.typography.labelLarge)
                                Text("${addr.fullAddress} ${addr.city} ${addr.pincode}".trim(), style = MaterialTheme.typography.bodySmall)
                            }
                            if (!addr.isDefault) {
                                TextButton(onClick = { onSetDefault(addr.id) }) { Text("Default") }
                            }
                            IconButton(onClick = { onDeleteAddress(addr) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete address", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("Label (Shop / Warehouse)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newAddr, onValueChange = { newAddr = it }, label = { Text("Street / Market Address") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newCity, onValueChange = { newCity = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newPin, onValueChange = { newPin = it }, label = { Text("PIN Code") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                OutlinedButton(
                    onClick = {
                        if (newAddr.isNotBlank()) {
                            onAddAddress(newLabel, newAddr, newCity, newPin, addresses.isEmpty())
                            newAddr = ""; newCity = ""; newPin = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Add Delivery Address") }
            }
        }
    }
}
