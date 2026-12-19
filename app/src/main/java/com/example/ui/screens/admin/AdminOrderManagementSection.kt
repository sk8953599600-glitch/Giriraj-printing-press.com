package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.CustomerEntity
import com.example.data.db.OrderStatus
import com.example.data.db.OrderWithDetails
import com.example.data.db.PaymentStatus
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.SmallPillBadge
import com.example.ui.screens.orderStatusColors
import com.example.ui.screens.paymentStatusColors
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.VerifiedForest
import com.example.ui.theme.WhatsAppGreen
import com.example.util.WhatsAppHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminOrderManagementSection(
    orders: List<OrderWithDetails>,
    customers: List<CustomerEntity>,
    onUpdateOrderStatus: (Int, String, String) -> Unit,
    onVerifyPayment: (Int, Int, String, String) -> Unit,
    onNotifyCustomerWhatsApp: (OrderWithDetails) -> Unit,
    onResendAdminWhatsApp: (OrderWithDetails) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var showCustomersView by remember { mutableStateOf(false) }
    var selectedOrder by remember { mutableStateOf<OrderWithDetails?>(null) }

    val todayString = remember {
        SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date())
    }

    val todaysCount = orders.count { it.order.orderDate == todayString }
    val totalValue = orders.filter { it.order.orderStatus != OrderStatus.CANCELLED }.sumOf { it.order.totalAmount }
    val pendingCount = orders.count { it.order.orderStatus in setOf(OrderStatus.NEW_ORDER, OrderStatus.DESIGN_PENDING) }
    val confirmedCount = orders.count { it.order.orderStatus == OrderStatus.CONFIRMED }
    val processingCount = orders.count { it.order.orderStatus in setOf(OrderStatus.DESIGN_APPROVED, OrderStatus.PRODUCTION_PROCESSING, OrderStatus.READY_FOR_DISPATCH) }
    val dispatchedCount = orders.count { it.order.orderStatus == OrderStatus.DISPATCHED }
    val deliveredCount = orders.count { it.order.orderStatus == OrderStatus.DELIVERED }
    val cancelledCount = orders.count { it.order.orderStatus == OrderStatus.CANCELLED }

    val filteredOrders = remember(orders, searchQuery, statusFilter) {
        orders.filter { details ->
            val o = details.order
            val pName = details.primaryItem?.productName ?: ""
            val q = searchQuery.trim().lowercase()
            val matchQ = q.isEmpty() ||
                o.orderCode.lowercase().contains(q) ||
                o.customerMobile.lowercase().contains(q) ||
                o.customerName.lowercase().contains(q) ||
                pName.lowercase().contains(q) ||
                o.orderDate.lowercase().contains(q)
            val matchS = statusFilter == "All" || o.orderStatus == statusFilter
            matchQ && matchS
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Toggle Orders vs Registered Customers
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showCustomersView,
                    onClick = { showCustomersView = false },
                    label = { Text("Orders (${orders.size})") },
                    leadingIcon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.height(48.dp)
                )
                FilterChip(
                    selected = showCustomersView,
                    onClick = { showCustomersView = true },
                    label = { Text("Customers (${customers.size})") },
                    leadingIcon = { Icon(Icons.Rounded.People, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Analytics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MiniMetric("Today", "$todaysCount", Modifier.weight(1f))
                    MiniMetric("Customers", "${customers.size}", Modifier.weight(1f))
                    MiniMetric("Order Value", WhatsAppHelper.formatInr(totalValue), Modifier.weight(1.3f))
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { MiniMetric("Pending", "$pendingCount", Modifier.width(88.dp)) }
                    item { MiniMetric("Confirmed", "$confirmedCount", Modifier.width(92.dp)) }
                    item { MiniMetric("Processing", "$processingCount", Modifier.width(96.dp)) }
                    item { MiniMetric("Dispatched", "$dispatchedCount", Modifier.width(96.dp)) }
                    item { MiniMetric("Delivered", "$deliveredCount", Modifier.width(92.dp)) }
                    item { MiniMetric("Cancelled", "$cancelledCount", Modifier.width(92.dp)) }
                }
            }
        }

        if (showCustomersView) {
            if (customers.isEmpty()) {
                item {
                    Text("No customers registered yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(customers, key = { it.id }) { cust ->
                    val custOrders = orders.filter { it.order.customerId == cust.id }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                searchQuery = cust.mobileNumber
                                statusFilter = "All"
                                showCustomersView = false
                            }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${cust.customerCode} • +91 ${cust.mobileNumber}", style = MaterialTheme.typography.titleSmall)
                                Text(cust.fullName.ifBlank { cust.businessName.ifBlank { "Registered via Mobile OTP" } }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            SmallPillBadge("${custOrders.size} orders", MaterialTheme.colorScheme.primaryContainer, PressBurgundy)
                        }
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search mobile, Order ID, product, or date…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Rounded.Close, contentDescription = "Clear") }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(selected = statusFilter == "All", onClick = { statusFilter = "All" }, label = { Text("All") })
                    }
                    items(OrderStatus.ALL) { st ->
                        FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Text("No orders match your filter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 24.dp))
                }
            } else {
                items(filteredOrders, key = { it.order.id }) { details ->
                    val o = details.order
                    val (sBg, sFg) = orderStatusColors(o.orderStatus)
                    val (pBg, pFg) = paymentStatusColors(o.paymentStatus)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedOrder = details }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${o.orderCode} • +91 ${o.customerMobile}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = PressBurgundy)
                                SmallPillBadge(o.orderStatus, sBg, sFg)
                            }
                            Text(details.primaryItem?.productName ?: "Order", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${o.orderDate} • Qty ${details.primaryItem?.quantity ?: 0}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SmallPillBadge("${o.paymentMethod}: ${o.paymentStatus}", pBg, pFg)
                                    Text(WhatsAppHelper.formatInr(o.totalAmount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOrder?.let { current ->
        val fresh = orders.firstOrNull { it.order.id == current.order.id } ?: current
        AdminOrderDetailDialog(
            details = fresh,
            onDismiss = { selectedOrder = null },
            onUpdateStatus = onUpdateOrderStatus,
            onVerifyPayment = onVerifyPayment,
            onNotifyCustomer = { onNotifyCustomerWhatsApp(fresh) },
            onResendOrder = { onResendAdminWhatsApp(fresh) }
        )
    }
}

@Composable
private fun MiniMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PressBurgundy, maxLines = 1)
        }
    }
}

@Composable
private fun AdminOrderDetailDialog(
    details: OrderWithDetails,
    onDismiss: () -> Unit,
    onUpdateStatus: (Int, String, String) -> Unit,
    onVerifyPayment: (Int, Int, String, String) -> Unit,
    onNotifyCustomer: () -> Unit,
    onResendOrder: () -> Unit
) {
    val o = details.order
    val item = details.primaryItem
    val spec = details.primarySpec
    val payment = details.latestPayment
    var statusNote by remember { mutableStateOf("") }
    var paymentNote by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Manage ${o.orderCode}", style = MaterialTheme.typography.headlineMedium)
                        Text("${o.orderDate} at ${o.orderTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
                }

                Text("Customer: ${o.customerName.ifBlank { "—" }} ${if (o.businessName.isNotBlank()) "(${o.businessName})" else ""}\nMobile: +91 ${o.customerMobile}\nAddress: ${o.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                if (item != null && spec != null) {
                    HorizontalDivider()
                    Text("${item.productName}\nQty: ${item.quantity} ${item.quantityUnit} × ${WhatsAppHelper.formatInr(item.rate)} (${item.rateUnit}) = ${WhatsAppHelper.formatInr(o.totalAmount)}", style = MaterialTheme.typography.titleSmall)
                    Text("Material: ${spec.material} | Size: ${spec.size} | GSM: ${spec.gsm} | Color: ${spec.color} | Handle: ${spec.handleType}\nPrinting: ${spec.printingRequirement}", style = MaterialTheme.typography.bodySmall)
                    if (spec.logoFileUri.isNotBlank()) {
                        Text("Customer Uploaded Logo / Design:", style = MaterialTheme.typography.labelSmall)
                        BrandMediaImage(spec.logoFileUri, false, "Customer logo", modifier = Modifier.size(110.dp).clip(RoundedCornerShape(10.dp)))
                    }
                }

                // Payment Verification Controls
                if (payment != null) {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = VerifiedForest, modifier = Modifier.size(18.dp))
                        Text("Payment Verification (${payment.method} — ${payment.status})", style = MaterialTheme.typography.titleSmall)
                    }
                    if (payment.utrNumber.isNotBlank()) {
                        Text("UTR / Transaction ID: ${payment.utrNumber}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (payment.screenshotUri.isNotBlank()) {
                        Text("Payment Screenshot:", style = MaterialTheme.typography.labelSmall)
                        BrandMediaImage(payment.screenshotUri, false, "Payment screenshot", modifier = Modifier.size(130.dp).clip(RoundedCornerShape(10.dp)))
                    }
                    OutlinedTextField(value = paymentNote, onValueChange = { paymentNote = it }, label = { Text("Verification note (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PaymentStatus.ALL) { ps ->
                            FilterChip(
                                selected = payment.status == ps,
                                onClick = { onVerifyPayment(o.id, payment.id, ps, paymentNote) },
                                label = { Text(ps) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }

                // All 9 Order Fulfillment Statuses
                HorizontalDivider()
                Text("Update Order Status (${o.orderStatus})", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = statusNote, onValueChange = { statusNote = it }, label = { Text("Status note for history (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(OrderStatus.ALL) { st ->
                        FilterChip(
                            selected = o.orderStatus == st,
                            onClick = { onUpdateStatus(o.id, st, statusNote); statusNote = "" },
                            label = { Text(st) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onNotifyCustomer,
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Message Customer", maxLines = 1)
                    }
                    Button(
                        onClick = onResendOrder,
                        colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Admin Copy", maxLines = 1)
                    }
                }
            }
        }
    }
}
