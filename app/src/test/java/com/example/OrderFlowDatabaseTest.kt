package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.OtpHelper
import com.example.data.db.AdminSettingsEntity
import com.example.data.db.GirirajDatabase
import com.example.data.db.OrderBookingDraft
import com.example.data.db.OrderCalculator
import com.example.data.db.OrderStatus
import com.example.data.db.PaymentMethod
import com.example.data.db.PaymentStatus
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OrderFlowDatabaseTest {

    private lateinit var db: GirirajDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GirirajDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun otpHelper_validatesIndianMobileAndGeneratesSixDigits() {
        assertTrue(OtpHelper.isValidMobile("9876543210"))
        assertTrue(OtpHelper.isValidMobile("+91 98765 43210"))
        assertFalse(OtpHelper.isValidMobile("12345"))
        assertFalse(OtpHelper.isValidMobile("5876543210"))
        val otp = OtpHelper.generateSixDigitOtp()
        assertEquals(6, otp.length)
        assertTrue(otp.all { it.isDigit() })
    }

    @Test
    fun orderCalculator_handlesAllRateUnitsAccurately() {
        assertEquals(34000.0, OrderCalculator.estimateTotal(5000, 6.80, "Per Piece"), 0.01)
        assertEquals(10750.0, OrderCalculator.estimateTotal(50, 215.0, "Per KG"), 0.01)
        assertEquals(14250.0, OrderCalculator.estimateTotal(5000, 2850.0, "Per 1000 Pieces"), 0.01)
    }

    @Test
    fun completeCustomerRegistrationOrderHistoryPaymentAndWhatsAppFlow() = runTest {
        val orderDao = db.orderDao()
        orderDao.upsertAdminSettings(AdminSettingsEntity())

        // 1. Register customer with mobile number only
        val customer = orderDao.getOrCreateCustomerByMobile("9876543210")
        assertEquals("CUST-1001", customer.customerCode)
        assertEquals("9876543210", customer.mobileNumber)

        // 2. Returning customer gets same unique account
        val returning = orderDao.getOrCreateCustomerByMobile("9876543210")
        assertEquals(customer.id, returning.id)
        assertEquals("CUST-1001", returning.customerCode)

        // 3. Place Order #1 with UPI + UTR (must stay Submitted, NOT Verified!)
        val draft1 = OrderBookingDraft(
            productId = 1,
            productName = "BOPP Carry Bag",
            categoryName = "BOPP Carry Bags",
            imageUriOrRes = "bag_agarwal_zone",
            isResourceImage = true,
            material = "BOPP",
            size = "10 × 14 Inches",
            color = "White",
            gsm = "80",
            handleType = "Loop Handle",
            printingRequirement = "Custom Logo Printing",
            logoFileUri = "/files/media/logo1.jpg",
            quantity = 5000,
            rate = 1.0, // tampered client rate must be ignored in favor of serverVerifiedRate!
            rateUnit = "Per Piece",
            deliveryAddress = "Main Market Road, Delhi",
            specialInstructions = "Urgent festive order",
            paymentMethod = PaymentMethod.UPI,
            utrNumber = "UTR123456789",
            paymentScreenshotUri = "/files/media/pay1.jpg",
            idempotencyKey = "idem-order-1"
        )
        val order1 = orderDao.createCompleteOrder(customer.id, draft1, serverVerifiedRate = 7.50, serverVerifiedUnit = "Per Piece")
        assertEquals("GPP-1001", order1.order.orderCode)
        assertEquals(37500.0, order1.order.totalAmount, 0.01) // authoritative rate used!
        assertEquals(PaymentStatus.SUBMITTED, order1.order.paymentStatus) // NOT auto-verified!
        assertEquals(OrderStatus.NEW_ORDER, order1.order.orderStatus)

        // 4. Duplicate submission with same idempotencyKey returns existing order (no duplicate!)
        val duplicateAttempt = orderDao.createCompleteOrder(customer.id, draft1, serverVerifiedRate = 7.50, serverVerifiedUnit = "Per Piece")
        assertEquals(order1.order.id, duplicateAttempt.order.id)

        // 5. Place Order #2 for same customer — previous order remains intact!
        val draft2 = draft1.copy(
            productName = "Non-Woven Loop Bag",
            quantity = 2000,
            paymentMethod = PaymentMethod.CASH,
            utrNumber = "",
            paymentScreenshotUri = "",
            idempotencyKey = "idem-order-2"
        )
        val order2 = orderDao.createCompleteOrder(customer.id, draft2, serverVerifiedRate = 6.00, serverVerifiedUnit = "Per Piece")
        assertEquals("GPP-1002", order2.order.orderCode)
        assertNotEquals(order1.order.id, order2.order.id)
        assertEquals(PaymentStatus.PENDING, order2.order.paymentStatus)

        val allForCustomer = orderDao.observeOrdersForCustomer(customer.id).first()
        assertEquals(2, allForCustomer.size)

        // 6. Verify WhatsApp notification uses real DB values
        val waMsg = WhatsAppHelper.buildOrderNotificationMessage("GIRIRAJ PRINTING PRESS", order1)
        assertTrue(waMsg.contains("NEW ORDER – GIRIRAJ PRINTING PRESS"))
        assertTrue(waMsg.contains("Order ID: GPP-1001"))
        assertTrue(waMsg.contains("Customer Mobile: 9876543210"))
        assertTrue(waMsg.contains("Product: BOPP Carry Bag"))
        assertTrue(waMsg.contains("Size: 10 × 14 Inches"))
        assertTrue(waMsg.contains("Transaction ID / UTR: UTR123456789"))
        assertTrue(waMsg.contains("Submitted (Pending Verification)"))
        assertTrue(waMsg.contains("₹37500"))

        // 7. Admin verifies payment & updates status with history audit trail
        val payId = order1.latestPayment!!.id
        orderDao.verifyPaymentStatus(order1.order.id, payId, PaymentStatus.VERIFIED, "Received in SBI")
        orderDao.updateOrderStatusWithHistory(order1.order.id, OrderStatus.CONFIRMED, "Approved for press")
        orderDao.updateOrderStatusWithHistory(order1.order.id, OrderStatus.PRODUCTION_PROCESSING, "Printing started")

        val refreshed = orderDao.getOrderWithDetailsOnce(order1.order.id)!!
        assertEquals(PaymentStatus.VERIFIED, refreshed.order.paymentStatus)
        assertEquals(OrderStatus.PRODUCTION_PROCESSING, refreshed.order.orderStatus)
        assertEquals(4, refreshed.orderedHistory.size)
    }
}
