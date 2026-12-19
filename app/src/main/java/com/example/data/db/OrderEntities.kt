package com.example.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

object OrderStatus {
    const val NEW_ORDER = "New Order"
    const val CONFIRMED = "Confirmed"
    const val DESIGN_PENDING = "Design Pending"
    const val DESIGN_APPROVED = "Design Approved"
    const val PRODUCTION_PROCESSING = "Production Processing"
    const val READY_FOR_DISPATCH = "Ready for Dispatch"
    const val DISPATCHED = "Dispatched"
    const val DELIVERED = "Delivered"
    const val CANCELLED = "Cancelled"

    val ALL = listOf(
        NEW_ORDER,
        CONFIRMED,
        DESIGN_PENDING,
        DESIGN_APPROVED,
        PRODUCTION_PROCESSING,
        READY_FOR_DISPATCH,
        DISPATCHED,
        DELIVERED,
        CANCELLED
    )

    val PENDING_GROUP = setOf(
        NEW_ORDER, CONFIRMED, DESIGN_PENDING, DESIGN_APPROVED, PRODUCTION_PROCESSING, READY_FOR_DISPATCH, DISPATCHED
    )
}

object PaymentStatus {
    const val PENDING = "Pending"
    const val SUBMITTED = "Submitted"
    const val VERIFIED = "Verified"
    const val FAILED = "Failed"

    val ALL = listOf(PENDING, SUBMITTED, VERIFIED, FAILED)
}

object PaymentMethod {
    const val UPI = "UPI"
    const val BANK_TRANSFER = "Bank Transfer"
    const val CASH = "Cash"
    const val OTHER = "Other"

    val ALL = listOf(UPI, BANK_TRANSFER, CASH, OTHER)
}

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["mobileNumber"], unique = true),
        Index(value = ["customerCode"], unique = true)
    ]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerCode: String,
    val mobileNumber: String,
    val fullName: String = "",
    val businessName: String = "",
    val defaultAddress: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "customer_addresses",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["customerId"])]
)
data class CustomerAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val label: String = "Shop / Factory",
    val fullAddress: String,
    val city: String = "",
    val pincode: String = "",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["orderCode"], unique = true),
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["customerId"]),
        Index(value = ["customerMobile"]),
        Index(value = ["orderDate"])
    ]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderCode: String,
    val customerId: Int,
    val customerMobile: String,
    val customerName: String = "",
    val businessName: String = "",
    val deliveryAddress: String,
    val orderDate: String,
    val orderTime: String,
    val orderTimestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val paymentMethod: String,
    val paymentStatus: String = PaymentStatus.PENDING,
    val orderStatus: String = OrderStatus.NEW_ORDER,
    val specialInstructions: String = "",
    val idempotencyKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"]), Index(value = ["productId"])]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val productId: Int,
    val productName: String,
    val categoryName: String,
    val imageUriOrRes: String,
    val isResourceImage: Boolean = false,
    val quantity: Int,
    val quantityUnit: String = "Pieces",
    val rate: Double,
    val rateUnit: String,
    val lineTotal: Double
)

@Entity(
    tableName = "order_specifications",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderSpecificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val orderItemId: Int = 0,
    val material: String,
    val size: String,
    val color: String,
    val gsm: String,
    val handleType: String,
    val printingRequirement: String,
    val specialNotes: String = "",
    val logoFileUri: String = ""
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val method: String,
    val amount: Double,
    val paymentDate: String,
    val utrNumber: String = "",
    val screenshotUri: String = "",
    val status: String = PaymentStatus.PENDING,
    val adminNote: String = "",
    val verifiedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_status_history",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val status: String,
    val note: String = "",
    val updatedBy: String = "System",
    val changedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "uploaded_files",
    indices = [Index(value = ["orderId"])]
)
data class UploadedFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerType: String,
    val orderId: Int,
    val filePath: String,
    val mimeType: String = "image/jpeg",
    val originalName: String = "",
    val uploadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val nextOrderSequence: Int = 1001,
    val nextCustomerSequence: Int = 1001,
    val upiId: String = "girirajpress@upi",
    val upiPayeeName: String = "GIRIRAJ PRINTING PRESS",
    val bankDetails: String = "Bank details shared on WhatsApp upon order confirmation.",
    val updatedAt: Long = System.currentTimeMillis()
)

data class OrderWithDetails(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity> = emptyList(),
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val specifications: List<OrderSpecificationEntity> = emptyList(),
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val payments: List<PaymentEntity> = emptyList(),
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val statusHistory: List<OrderStatusHistoryEntity> = emptyList(),
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val uploadedFiles: List<UploadedFileEntity> = emptyList()
) {
    val primaryItem: OrderItemEntity? get() = items.firstOrNull()
    val primarySpec: OrderSpecificationEntity? get() = specifications.firstOrNull()
    val latestPayment: PaymentEntity? get() = payments.maxByOrNull { it.createdAt }
    val orderedHistory: List<OrderStatusHistoryEntity> get() = statusHistory.sortedBy { it.changedAt }
}

data class OrderBookingDraft(
    val productId: Int,
    val productName: String,
    val categoryName: String,
    val imageUriOrRes: String,
    val isResourceImage: Boolean,
    val material: String,
    val size: String,
    val color: String,
    val gsm: String,
    val handleType: String,
    val printingRequirement: String,
    val logoFileUri: String,
    val quantity: Int,
    val rate: Double,
    val rateUnit: String,
    val deliveryAddress: String,
    val specialInstructions: String,
    val paymentMethod: String,
    val utrNumber: String,
    val paymentScreenshotUri: String,
    val idempotencyKey: String
)

object OrderCalculator {
    fun estimateTotal(quantity: Int, rate: Double, rateUnit: String): Double {
        if (quantity <= 0 || rate <= 0.0) return 0.0
        val unitNorm = rateUnit.trim().lowercase()
        val raw = when {
            unitNorm.contains("1000") -> (quantity.toDouble() / 1000.0) * rate
            else -> quantity.toDouble() * rate
        }
        return kotlin.math.round(raw * 100.0) / 100.0
    }

    fun quantityLabelForRateUnit(rateUnit: String): String {
        val unitNorm = rateUnit.trim().lowercase()
        return when {
            unitNorm.contains("kg") -> "KG"
            else -> "Pieces"
        }
    }
}
