package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.adminDataStore by preferencesDataStore(name = "giriraj_admin_session")

object PinHasher {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$pin".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(combined)
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    fun verify(pin: String, salt: String, expectedHash: String): Boolean {
        return MessageDigest.isEqual(
            hashPin(pin, salt).toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

class AuthSessionStore(private val context: Context) {
    private val keyLoggedIn = booleanPreferencesKey("is_admin_logged_in")
    private val keyUsername = stringPreferencesKey("admin_username")
    private val keyCustomerId = androidx.datastore.preferences.core.intPreferencesKey("customer_id")
    private val keyCustomerMobile = stringPreferencesKey("customer_mobile")

    val isLoggedIn: Flow<Boolean> = context.adminDataStore.data.map { it[keyLoggedIn] ?: false }
    val loggedInUsername: Flow<String> = context.adminDataStore.data.map { it[keyUsername] ?: "" }
    val customerId: Flow<Int?> = context.adminDataStore.data.map {
        val id = it[keyCustomerId] ?: 0
        if (id > 0) id else null
    }
    val customerMobile: Flow<String> = context.adminDataStore.data.map { it[keyCustomerMobile] ?: "" }

    suspend fun setLoggedIn(username: String) {
        context.adminDataStore.edit {
            it[keyLoggedIn] = true
            it[keyUsername] = username
        }
    }

    suspend fun logout() {
        context.adminDataStore.edit {
            it[keyLoggedIn] = false
            it[keyUsername] = ""
        }
    }

    suspend fun setCustomerSession(id: Int, mobile: String) {
        context.adminDataStore.edit {
            it[keyCustomerId] = id
            it[keyCustomerMobile] = mobile
        }
    }

    suspend fun clearCustomerSession() {
        context.adminDataStore.edit {
            it[keyCustomerId] = 0
            it[keyCustomerMobile] = ""
        }
    }
}

object OtpHelper {
    fun sanitizeIndianMobile(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            else -> digits
        }
    }

    fun isValidMobile(raw: String): Boolean {
        val cleaned = sanitizeIndianMobile(raw)
        return cleaned.length == 10 && cleaned.first() in '6'..'9'
    }

    fun generateSixDigitOtp(): String {
        val code = 100000 + SecureRandom().nextInt(900000)
        return code.toString()
    }
}
