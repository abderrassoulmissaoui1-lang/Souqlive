package com.example.data.security

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import java.security.MessageDigest
import kotlin.coroutines.cancellation.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

object SecurityUtils {

    private val phoneAllowedRegex = Regex("^\\+?[0-9\\s\\-()]{6,22}$")
    private val digitsOnlyRegex = Regex("[^0-9]")

    /**
     * Salted SHA-256 hash so raw National ID / Passport numbers are NEVER stored in plaintext in Firestore.
     */
    fun hashIdentityNumber(userId: String, country: String, rawIdNumber: String): String {
        val normalized = "${userId.trim()}|${country.trim().uppercase()}|${rawIdNumber.trim().uppercase()}"
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Masks an identity document number leaving only the final 2–4 characters visible.
     */
    fun maskIdentityNumber(rawIdNumber: String): String {
        val clean = rawIdNumber.trim().replace(" ", "")
        if (clean.length <= 2) return "••$clean"
        val suffixLen = if (clean.length >= 6) 3 else 2
        val suffix = clean.takeLast(suffixLen)
        return "••••$suffix"
    }

    fun isValidPhone(phone: String): Boolean {
        val trimmed = phone.trim()
        return trimmed.isEmpty() || phoneAllowedRegex.matches(trimmed)
    }

    fun sanitizeWhatsappDigits(phone: String): String {
        return digitsOnlyRegex.replace(phone, "")
    }

    fun sanitizeHttpsUrl(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.startsWith("https://") && trimmed.length <= 500) trimmed else ""
    }

    fun openWhatsApp(context: Context, phone: String, message: String): Boolean {
        val digits = sanitizeWhatsappDigits(phone)
        if (digits.length < 7 || digits.length > 16) return false
        val encodedMsg = Uri.encode(message.take(240))
        val uri = Uri.parse("https://wa.me/$digits?text=$encodedMsg")
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun dialPhone(context: Context, phone: String): Boolean {
        val digits = sanitizeWhatsappDigits(phone)
        if (digits.length < 6 || digits.length > 16) return false
        val uri = Uri.parse("tel:+$digits")
        val intent = Intent(Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun friendlyErrorMessage(throwable: Throwable?): String {
        val raw = throwable?.message.orEmpty()
        return when {
            raw.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "تم رفض العملية لأسباب أمنية أو لعدم توفر الصلاحية."
            raw.contains("UNAVAILABLE", ignoreCase = true) || raw.contains("network", ignoreCase = true) ->
                "تعذر الاتصال بالخادم، تحقق من الإنترنت ثم حاول مجدداً."
            raw.contains("Quota", ignoreCase = true) ->
                "تم الوصول للحد اليومي للخدمة. المرجو المحاولة غداً."
            raw.isNotBlank() -> raw
            else -> "حدث خطأ غير متوقع، حاول مرة أخرى."
        }
    }
}
