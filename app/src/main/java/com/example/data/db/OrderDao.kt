package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Dao
interface OrderDao {

    // Admin Settings
    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    fun observeAdminSettings(): Flow<AdminSettingsEntity?>

    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    suspend fun getAdminSettingsOnce(): AdminSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdminSettings(settings: AdminSettingsEntity)

    // Customers
    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    fun observeAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :customerId LIMIT 1")
    fun observeCustomerById(customerId: Int): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getCustomerByMobile(mobile: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerByIdOnce(id: Int): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    // Customer Addresses
    @Query("SELECT * FROM customer_addresses WHERE customerId = :customerId ORDER BY isDefault DESC, createdAt DESC")
    fun observeAddressesForCustomer(customerId: Int): Flow<List<CustomerAddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: CustomerAddressEntity): Long

    @Query("UPDATE customer_addresses SET isDefault = 0 WHERE customerId = :customerId")
    suspend fun clearDefaultAddresses(customerId: Int)

    @Query("UPDATE customer_addresses SET isDefault = 1 WHERE id = :addressId")
    suspend fun markDefaultAddress(addressId: Int)

    @Delete
    suspend fun deleteAddress(address: CustomerAddressEntity)

    // Orders & Details
    @Transaction
    @Query("SELECT * FROM orders ORDER BY orderTimestamp DESC")
    fun observeAllOrdersWithDetails(): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY orderTimestamp DESC")
    fun observeOrdersForCustomer(customerId: Int): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderWithDetailsOnce(orderId: Int): OrderWithDetails?

    @Query("SELECT * FROM orders WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getOrderByIdempotencyKey(key: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET orderStatus = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatusField(orderId: Int, status: String, updatedAt: Long)

    @Query("UPDATE orders SET paymentStatus = :paymentStatus, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderPaymentStatusField(orderId: Int, paymentStatus: String, updatedAt: Long)

    // Items, Specs, Payments, History, Files
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItem(item: OrderItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderSpecification(spec: OrderSpecificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Query("UPDATE payments SET status = :status, adminNote = :adminNote, verifiedAt = :verifiedAt WHERE id = :paymentId")
    suspend fun updatePaymentVerification(paymentId: Int, status: String, adminNote: String, verifiedAt: Long?)

    @Query("UPDATE payments SET utrNumber = :utr, screenshotUri = :screenshotUri, status = :status WHERE id = :paymentId")
    suspend fun updatePaymentProof(paymentId: Int, utr: String, screenshotUri: String, status: String)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistory(entry: OrderStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUploadedFile(file: UploadedFileEntity): Long

    // Transactional Helpers
    @Transaction
    suspend fun getOrCreateCustomerByMobile(mobile: String): CustomerEntity {
        val existing = getCustomerByMobile(mobile)
        if (existing != null) {
            val updated = existing.copy(lastLoginAt = System.currentTimeMillis())
            updateCustomer(updated)
            return updated
        }
        val settings = getAdminSettingsOnce() ?: AdminSettingsEntity()
        val code = "CUST-${settings.nextCustomerSequence}"
        upsertAdminSettings(
            settings.copy(
                nextCustomerSequence = settings.nextCustomerSequence + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
        val newId = insertCustomer(
            CustomerEntity(
                customerCode = code,
                mobileNumber = mobile,
                createdAt = System.currentTimeMillis(),
                lastLoginAt = System.currentTimeMillis()
            )
        ).toInt()
        return getCustomerByIdOnce(newId)!!
    }

    @Transaction
    suspend fun createCompleteOrder(
        customerId: Int,
        draft: OrderBookingDraft,
        serverVerifiedRate: Double,
        serverVerifiedUnit: String
    ): OrderWithDetails {
        // Prevent duplicate submissions using idempotency key
        val existing = getOrderByIdempotencyKey(draft.idempotencyKey)
        if (existing != null) {
            return getOrderWithDetailsOnce(existing.id)!!
        }

        val customer = getCustomerByIdOnce(customerId)
            ?: throw IllegalStateException("Customer account not found. Please log in again.")

        val settings = getAdminSettingsOnce() ?: AdminSettingsEntity()
        val orderCode = "GPP-${settings.nextOrderSequence}"
        upsertAdminSettings(
            settings.copy(
                nextOrderSequence = settings.nextOrderSequence + 1,
                updatedAt = System.currentTimeMillis()
            )
        )

        val now = System.currentTimeMillis()
        val dateFmt = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date(now))
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date(now))

        // Server-side/repository calculation using authoritative product rate
        val authoritativeRate = if (serverVerifiedRate > 0.0) serverVerifiedRate else draft.rate
        val authoritativeUnit = serverVerifiedUnit.ifBlank { draft.rateUnit }
        val lineTotal = OrderCalculator.estimateTotal(draft.quantity, authoritativeRate, authoritativeUnit)
        val qtyUnit = OrderCalculator.quantityLabelForRateUnit(authoritativeUnit)

        // IMPORTANT: Selecting UPI or uploading screenshot NEVER marks payment as Verified/Successful!
        val initialPaymentStatus = if (
            draft.paymentMethod == PaymentMethod.UPI &&
            (draft.utrNumber.isNotBlank() || draft.paymentScreenshotUri.isNotBlank())
        ) {
            PaymentStatus.SUBMITTED
        } else {
            PaymentStatus.PENDING
        }

        val orderId = insertOrder(
            OrderEntity(
                orderCode = orderCode,
                customerId = customer.id,
                customerMobile = customer.mobileNumber,
                customerName = customer.fullName,
                businessName = customer.businessName,
                deliveryAddress = draft.deliveryAddress.trim(),
                orderDate = dateFmt,
                orderTime = timeFmt,
                orderTimestamp = now,
                totalAmount = lineTotal,
                paymentMethod = draft.paymentMethod,
                paymentStatus = initialPaymentStatus,
                orderStatus = OrderStatus.NEW_ORDER,
                specialInstructions = draft.specialInstructions.trim(),
                idempotencyKey = draft.idempotencyKey,
                createdAt = now,
                updatedAt = now
            )
        ).toInt()

        val itemId = insertOrderItem(
            OrderItemEntity(
                orderId = orderId,
                productId = draft.productId,
                productName = draft.productName,
                categoryName = draft.categoryName,
                imageUriOrRes = draft.imageUriOrRes,
                isResourceImage = draft.isResourceImage,
                quantity = draft.quantity,
                quantityUnit = qtyUnit,
                rate = authoritativeRate,
                rateUnit = authoritativeUnit,
                lineTotal = lineTotal
            )
        ).toInt()

        insertOrderSpecification(
            OrderSpecificationEntity(
                orderId = orderId,
                orderItemId = itemId,
                material = draft.material.trim(),
                size = draft.size.trim(),
                color = draft.color.trim(),
                gsm = draft.gsm.trim(),
                handleType = draft.handleType.trim(),
                printingRequirement = draft.printingRequirement.trim(),
                specialNotes = draft.specialInstructions.trim(),
                logoFileUri = draft.logoFileUri
            )
        )

        insertPayment(
            PaymentEntity(
                orderId = orderId,
                method = draft.paymentMethod,
                amount = lineTotal,
                paymentDate = dateFmt,
                utrNumber = draft.utrNumber.trim(),
                screenshotUri = draft.paymentScreenshotUri,
                status = initialPaymentStatus,
                createdAt = now
            )
        )

        if (draft.logoFileUri.isNotBlank()) {
            insertUploadedFile(
                UploadedFileEntity(
                    ownerType = "logo",
                    orderId = orderId,
                    filePath = draft.logoFileUri,
                    originalName = "${orderCode}_logo.jpg",
                    uploadedAt = now
                )
            )
        }
        if (draft.paymentScreenshotUri.isNotBlank()) {
            insertUploadedFile(
                UploadedFileEntity(
                    ownerType = "payment_screenshot",
                    orderId = orderId,
                    filePath = draft.paymentScreenshotUri,
                    originalName = "${orderCode}_payment.jpg",
                    uploadedAt = now
                )
            )
        }

        insertStatusHistory(
            OrderStatusHistoryEntity(
                orderId = orderId,
                status = OrderStatus.NEW_ORDER,
                note = "Order booked via mobile app ($initialPaymentStatus payment)",
                updatedBy = customer.mobileNumber,
                changedAt = now
            )
        )

        return getOrderWithDetailsOnce(orderId)!!
    }

    @Transaction
    suspend fun updateOrderStatusWithHistory(
        orderId: Int,
        newStatus: String,
        note: String,
        updatedBy: String = "Admin"
    ) {
        val now = System.currentTimeMillis()
        updateOrderStatusField(orderId, newStatus, now)
        insertStatusHistory(
            OrderStatusHistoryEntity(
                orderId = orderId,
                status = newStatus,
                note = note.trim().ifBlank { "Status updated to $newStatus" },
                updatedBy = updatedBy,
                changedAt = now
            )
        )
    }

    @Transaction
    suspend fun verifyPaymentStatus(
        orderId: Int,
        paymentId: Int,
        newStatus: String,
        adminNote: String
    ) {
        val now = System.currentTimeMillis()
        val verifiedTs = if (newStatus == PaymentStatus.VERIFIED) now else null
        updatePaymentVerification(paymentId, newStatus, adminNote.trim(), verifiedTs)
        updateOrderPaymentStatusField(orderId, newStatus, now)
        insertStatusHistory(
            OrderStatusHistoryEntity(
                orderId = orderId,
                status = if (newStatus == PaymentStatus.VERIFIED) "Payment Verified" else "Payment: $newStatus",
                note = adminNote.trim().ifBlank { "Admin updated payment status to $newStatus" },
                updatedBy = "Admin",
                changedAt = now
            )
        )
    }

    @Transaction
    suspend fun submitCustomerPaymentProof(
        orderId: Int,
        paymentId: Int,
        utrNumber: String,
        screenshotUri: String
    ) {
        val now = System.currentTimeMillis()
        updatePaymentProof(paymentId, utrNumber.trim(), screenshotUri, PaymentStatus.SUBMITTED)
        updateOrderPaymentStatusField(orderId, PaymentStatus.SUBMITTED, now)
        if (screenshotUri.isNotBlank()) {
            insertUploadedFile(
                UploadedFileEntity(
                    ownerType = "payment_screenshot",
                    orderId = orderId,
                    filePath = screenshotUri,
                    originalName = "payment_proof.jpg",
                    uploadedAt = now
                )
            )
        }
        insertStatusHistory(
            OrderStatusHistoryEntity(
                orderId = orderId,
                status = "Payment Submitted",
                note = "UTR submitted for admin verification: ${utrNumber.ifBlank { "Screenshot uploaded" }}",
                updatedBy = "Customer",
                changedAt = now
            )
        )
    }

    @Transaction
    suspend fun saveAddressWithDefault(address: CustomerAddressEntity) {
        if (address.isDefault) {
            clearDefaultAddresses(address.customerId)
        }
        insertAddress(address)
    }

    @Transaction
    suspend fun setDefaultAddress(customerId: Int, addressId: Int) {
        clearDefaultAddresses(customerId)
        markDefaultAddress(addressId)
    }
}
