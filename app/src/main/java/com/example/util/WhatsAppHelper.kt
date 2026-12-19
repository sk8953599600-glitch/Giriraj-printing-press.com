package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.db.OrderWithDetails
import com.example.data.db.PaymentStatus
import com.example.data.db.ProductEntity
import java.net.URLEncoder

object WhatsAppHelper {

    fun cleanNumber(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.isNotEmpty() -> digits
            else -> "919876543210"
        }
    }

    fun formatInr(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            "₹${amount.toLong()}"
        } else {
            "₹${String.format("%.2f", amount)}"
        }
    }

    fun buildOrderNotificationMessage(
        businessName: String,
        orderDetails: OrderWithDetails
    ): String {
        val order = orderDetails.order
        val item = orderDetails.primaryItem
        val spec = orderDetails.primarySpec
        val payment = orderDetails.latestPayment
        val paymentStatusLabel = when (order.paymentStatus) {
            PaymentStatus.VERIFIED -> "Verified"
            PaymentStatus.SUBMITTED -> "Submitted (Pending Verification)"
            PaymentStatus.FAILED -> "Failed"
            else -> "Pending Verification"
        }

        return buildString {
            appendLine("NEW ORDER – $businessName")
            appendLine()
            appendLine("Order ID: ${order.orderCode}")
            appendLine()
            appendLine("CUSTOMER DETAILS:")
            if (order.customerName.isNotBlank()) appendLine("Customer Name: ${order.customerName}")
            if (order.businessName.isNotBlank()) appendLine("Business: ${order.businessName}")
            appendLine("Customer Mobile: ${order.customerMobile}")
            if (order.deliveryAddress.isNotBlank()) appendLine("Delivery Address: ${order.deliveryAddress}")
            appendLine()
            appendLine("ORDER DETAILS:")
            if (item != null) {
                appendLine("Product: ${item.productName}")
                if (spec != null) {
                    appendLine("Material: ${spec.material}")
                    appendLine("Size: ${spec.size}")
                    appendLine("Color: ${spec.color}")
                    appendLine("GSM: ${spec.gsm}")
                    appendLine("Handle: ${spec.handleType}")
                }
                appendLine("Quantity: ${item.quantity} ${item.quantityUnit}")
                appendLine("Rate: ${formatInr(item.rate)} (${item.rateUnit})")
            }
            appendLine("Estimated Amount: ${formatInr(order.totalAmount)}")
            appendLine()
            appendLine("PAYMENT DETAILS:")
            appendLine("Payment Method: ${order.paymentMethod}")
            appendLine("Payment Status: $paymentStatusLabel")
            if (payment != null && payment.utrNumber.isNotBlank()) {
                appendLine("Transaction ID / UTR: ${payment.utrNumber}")
            }
            if (payment != null && payment.screenshotUri.isNotBlank()) {
                appendLine("Payment Screenshot: Uploaded in app")
            }
            appendLine()
            appendLine("ORDER DATE: ${order.orderDate} at ${order.orderTime}")
            appendLine()
            appendLine("CUSTOMER REQUIREMENT:")
            appendLine(spec?.printingRequirement?.ifBlank { "Standard" } ?: "Standard")
            if (spec?.logoFileUri?.isNotBlank() == true) {
                appendLine("Logo / Design File: Uploaded in app")
            }
            if (order.specialInstructions.isNotBlank()) {
                appendLine("Special Notes: ${order.specialInstructions}")
            }
            appendLine()
            append("Please contact the customer to confirm the order.")
        }
    }

    fun buildCustomerOrderStatusMessage(
        businessName: String,
        orderDetails: OrderWithDetails
    ): String {
        val o = orderDetails.order
        val item = orderDetails.primaryItem
        return buildString {
            appendLine("Hello ${o.customerName.ifBlank { "Valued Customer" }},")
            appendLine("Update from $businessName for Order *${o.orderCode}*:")
            appendLine()
            if (item != null) appendLine("Product: ${item.productName} (${item.quantity} ${item.quantityUnit})")
            appendLine("Order Status: *${o.orderStatus}*")
            appendLine("Payment Status: ${o.paymentStatus}")
            appendLine("Total Amount: ${formatInr(o.totalAmount)}")
            appendLine()
            append("Thank you for ordering with $businessName!")
        }
    }

    fun buildProductMessage(
        businessName: String,
        product: ProductEntity,
        selectedSize: String,
        selectedGsm: String,
        selectedColor: String,
        quantity: String,
        customerNotes: String = ""
    ): String {
        return buildString {
            appendLine("Hello $businessName, I am interested in your ${product.name}.")
            appendLine()
            appendLine("Product: ${product.name}")
            appendLine("Category: ${product.categoryName}")
            appendLine("Size: $selectedSize")
            appendLine("GSM: $selectedGsm")
            appendLine("Color: $selectedColor")
            appendLine("Quantity: ${quantity.ifBlank { "Please share your best quotation." }}")
            if (customerNotes.isNotBlank()) {
                appendLine("Custom Notes: $customerNotes")
            }
            appendLine()
            append("Please share price and delivery details.")
        }
    }

    fun buildCustomRequirementMessage(
        businessName: String,
        customerName: String,
        productName: String,
        size: String,
        gsm: String,
        color: String,
        quantity: String,
        notes: String
    ): String {
        return buildString {
            appendLine("Hello $businessName, I have a CUSTOM CARRY BAG REQUIREMENT.")
            appendLine()
            if (customerName.isNotBlank()) appendLine("Name: $customerName")
            if (productName.isNotBlank()) appendLine("Bag Type: $productName")
            if (size.isNotBlank()) appendLine("Size: $size")
            if (gsm.isNotBlank()) appendLine("GSM: $gsm")
            if (color.isNotBlank()) appendLine("Color: $color")
            if (quantity.isNotBlank()) appendLine("Quantity: $quantity")
            if (notes.isNotBlank()) appendLine("Details: $notes")
            appendLine()
            append("I will share my reference design / logo file right here on WhatsApp.")
        }
    }

    fun buildGeneralMessage(businessName: String): String {
        return "Hello $businessName, I would like to get your best bulk carry bag quotation and catalog details. Please share pricing and MOQ."
    }

    fun buildReplyMessage(businessName: String, customerName: String, productName: String): String {
        return "Hello $customerName, thank you for contacting $businessName regarding $productName. Here is our best quotation:"
    }

    fun buildWhatsAppUri(number: String, message: String): Uri {
        val cleaned = cleanNumber(number)
        val encoded = URLEncoder.encode(message, "UTF-8")
        return Uri.parse("https://wa.me/$cleaned?text=$encoded")
    }

    fun openWhatsApp(context: Context, number: String, message: String) {
        val uri = buildWhatsAppUri(number, message)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("WhatsApp Message", message))
            Toast.makeText(
                context,
                "WhatsApp not found — message copied to clipboard!",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
