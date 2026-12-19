package com.example

import com.example.data.PinHasher
import com.example.data.db.ProductEntity
import com.example.util.MediaStorageManager
import com.example.util.WhatsAppHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GirirajHelpersTest {

    @Test
    fun whatsappNumberSanitization_addsIndiaCodeForTenDigits() {
        assertEquals("919876543210", WhatsAppHelper.cleanNumber("98765 43210"))
        assertEquals("919876543210", WhatsAppHelper.cleanNumber("+91-98765-43210"))
    }

    @Test
    fun whatsappProductMessage_containsExactSpecs() {
        val sample = ProductEntity(
            id = 1,
            name = "BOPP Carry Bag",
            categoryId = 1,
            categoryName = "BOPP Carry Bags",
            description = "Gloss finish",
            availableColors = "White, Yellow",
            material = "BOPP",
            sizeDimensions = "10×14",
            gsm = "80",
            thickness = "Heavy",
            handleType = "Loop",
            moq = "1000 Pieces",
            priceRate = 6.8,
            rateUnit = "Per Piece"
        )
        val msg = WhatsAppHelper.buildProductMessage(
            businessName = "Giriraj Printing Press",
            product = sample,
            selectedSize = "10×14",
            selectedGsm = "80",
            selectedColor = "White",
            quantity = "2000 Pieces"
        )
        assertTrue(msg.contains("Hello Giriraj Printing Press"))
        assertTrue(msg.contains("Product: BOPP Carry Bag"))
        assertTrue(msg.contains("Size: 10×14"))
        assertTrue(msg.contains("GSM: 80"))
        assertTrue(msg.contains("Color: White"))
        assertTrue(msg.contains("Quantity: 2000 Pieces"))
        val uri = WhatsAppHelper.buildWhatsAppUri("9876543210", msg)
        assertEquals("https", uri.scheme)
        assertEquals("wa.me", uri.host)
    }

    @Test
    fun pinHasher_verifiesSaltedHashAndRejectsWrongPin() {
        val salt1 = PinHasher.generateSalt()
        val salt2 = PinHasher.generateSalt()
        assertNotEquals(salt1, salt2)
        val hash = PinHasher.hashPin("1984", salt1)
        assertTrue(PinHasher.verify("1984", salt1, hash))
        assertFalse(PinHasher.verify("0000", salt1, hash))
    }

    @Test
    fun priceFormatter_handlesDecimalsAndWholeNumbers() {
        assertEquals("₹6.80 / Piece", MediaStorageManager.formatPrice(6.8, "Per Piece"))
        assertEquals("₹215 / KG", MediaStorageManager.formatPrice(215.0, "Per KG"))
        assertEquals("₹2850 / 1000 Pieces", MediaStorageManager.formatPrice(2850.0, "Per 1000 Pieces"))
    }
}
