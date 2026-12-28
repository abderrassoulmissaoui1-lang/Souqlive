package com.example.data.repository

import com.example.data.model.ChatMessage
import com.example.data.model.Friend
import com.example.data.model.LiveStream
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.model.SavedBroadcast
import com.example.data.model.SellerKyc
import com.example.data.model.SellerReview
import com.example.data.model.UserProfile
import com.example.data.security.OperationType
import com.example.data.security.SecurityUtils
import com.example.data.security.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SouqLiveRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")

    private fun isValidId(id: String): Boolean =
        id.isNotBlank() && id.length <= 128 && id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))

    private fun logSnapshotError(error: Throwable, op: OperationType, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: (error as? Exception)
        if (root != null && auth.currentUser != null) {
            handleFirestoreError(root, op, path)
        }
    }

    // --- Real-time Streams ---

    fun observeLiveStreams(): Flow<List<LiveStream>> {
        val path = "live_streams"
        return db.collection(path)
            .whereEqualTo("status", "LIVE")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LiveStream::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeMyStreams(sellerId: String): Flow<List<LiveStream>> {
        if (!isValidId(sellerId)) return flowOf(emptyList())
        val path = "live_streams"
        return db.collection(path)
            .whereEqualTo("sellerId", sellerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LiveStream::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeProducts(streamId: String): Flow<List<Product>> {
        if (!isValidId(streamId) || streamId.startsWith("showcase_")) return flowOf(emptyList())
        val path = "live_streams/$streamId/products"
        return db.collection("live_streams").document(streamId)
            .collection("products")
            .whereEqualTo("streamId", streamId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Product::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeMessages(streamId: String): Flow<List<ChatMessage>> {
        if (!isValidId(streamId) || streamId.startsWith("showcase_")) return flowOf(emptyList())
        val path = "live_streams/$streamId/messages"
        return db.collection("live_streams").document(streamId)
            .collection("messages")
            .whereEqualTo("streamId", streamId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ChatMessage::class.java, estimate)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    .takeLast(60)
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        if (!isValidId(userId)) return flowOf(null)
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(UserProfile::class.java, estimate) else null
            }
            .catch { error ->
                logSnapshotError(error, OperationType.GET, path)
                throw error
            }
    }

    fun observeSellerKyc(userId: String): Flow<SellerKyc?> {
        if (!isValidId(userId)) return flowOf(null)
        val path = "users/$userId/private_kyc/verification"
        return db.collection("users").document(userId)
            .collection("private_kyc").document("verification")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(SellerKyc::class.java, estimate) else null
            }
            .catch { error ->
                logSnapshotError(error, OperationType.GET, path)
                throw error
            }
    }

    fun observeBuyerOrders(userId: String): Flow<List<Order>> {
        if (!isValidId(userId)) return flowOf(emptyList())
        return db.collection("orders")
            .whereEqualTo("buyerId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Order::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, "orders")
                throw error
            }
    }

    fun observeSellerOrders(userId: String): Flow<List<Order>> {
        if (!isValidId(userId)) return flowOf(emptyList())
        return db.collection("orders")
            .whereEqualTo("sellerId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Order::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, "orders")
                throw error
            }
    }

    fun observeSellerReviews(sellerId: String): Flow<List<SellerReview>> {
        if (!isValidId(sellerId) || sellerId.startsWith("showcase_")) return flowOf(emptyList())
        return db.collection("reviews")
            .whereEqualTo("sellerId", sellerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SellerReview::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, "reviews")
                throw error
            }
    }

    fun observeFriends(userId: String): Flow<List<Friend>> {
        if (!isValidId(userId)) return flowOf(emptyList())
        val path = "users/$userId/friends"
        return db.collection("users").document(userId)
            .collection("friends")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Friend::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeSavedBroadcasts(userId: String): Flow<List<SavedBroadcast>> {
        if (!isValidId(userId)) return flowOf(emptyList())
        val path = "users/$userId/saved_streams"
        return db.collection("users").document(userId)
            .collection("saved_streams")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SavedBroadcast::class.java, estimate)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logSnapshotError(error, OperationType.LIST, path)
                throw error
            }
    }

    // --- Mutations ---

    suspend fun saveUserProfile(
        displayName: String,
        city: String,
        country: String,
        whatsappNumber: String,
        deliveryInCity: Boolean,
        deliveryFeeMad: Double,
        preferredCurrency: String,
        accountRole: String,
        latitude: Double,
        longitude: Double,
        existingProfile: UserProfile?,
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            val cleanCity = city.trim().take(60)
            val cleanCountry = country.trim().take(60)
            val cleanPhone = whatsappNumber.trim().take(24)
            val safeRole = if (accountRole == "SELLER") "SELLER" else "BUYER"
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLng = longitude.coerceIn(-180.0, 180.0)
            require(cleanName.length >= 2) { "الاسم يجب أن يتكون من حرفين على الأقل." }
            require(cleanCity.length >= 2) { "الرجاء إدخال اسم المدينة." }
            require(cleanCountry.length >= 2) { "الرجاء إدخال اسم الدولة." }
            require(SecurityUtils.isValidPhone(cleanPhone)) { "صيغة رقم الهاتف/واتساب غير صحيحة." }
            val fee = deliveryFeeMad.coerceIn(0.0, 10000.0)
            val docRef = db.collection("users").document(uid)
            path = docRef.path

            if (existingProfile == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "city" to cleanCity,
                    "country" to cleanCountry,
                    "whatsappNumber" to cleanPhone,
                    "deliveryInCity" to deliveryInCity,
                    "deliveryFeeMad" to fee,
                    "preferredCurrency" to preferredCurrency.ifBlank { "MAD" },
                    "accountRole" to safeRole,
                    "latitude" to safeLat,
                    "longitude" to safeLng,
                    "sellerBadgeStatus" to "UNVERIFIED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to cleanName,
                    "city" to cleanCity,
                    "country" to cleanCountry,
                    "whatsappNumber" to cleanPhone,
                    "deliveryInCity" to deliveryInCity,
                    "deliveryFeeMad" to fee,
                    "preferredCurrency" to preferredCurrency.ifBlank { "MAD" },
                    "accountRole" to safeRole,
                    "latitude" to safeLat,
                    "longitude" to safeLng,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitSellerKyc(
        fullName: String,
        documentType: String,
        rawIdNumber: String,
        phoneNumber: String = "",
        country: String,
        city: String,
        hasDocumentPhoto: Boolean,
        hasSelfieCapture: Boolean,
        phoneConfirmed: Boolean = false,
        latitude: Double,
        longitude: Double,
        existingKyc: SellerKyc?,
        existingProfile: UserProfile?,
    ): Result<Unit> {
        var path = "users/private_kyc"
        return try {
            val uid = requireUserId()
            val cleanFullName = fullName.trim().take(100)
            val cleanCountry = country.trim().take(60)
            val cleanCity = city.trim().take(60)
            val cleanId = rawIdNumber.trim()
            val cleanPhone = phoneNumber.trim().take(24)
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLng = longitude.coerceIn(-180.0, 180.0)
            require(cleanFullName.length >= 4) { "المرجو إدخال الاسم الكامل المطابق للبطاقة." }
            require(cleanId.length >= 4) { "المرجو إدخال رقم وثيقة صحيح." }
            require(cleanCountry.length >= 2) { "المرجو إدخال الدولة." }
            require(cleanCity.length >= 2) { "المرجو إدخال المدينة." }
            require(hasSelfieCapture) { "يجب التقاط صورة سيلفي حقيقية لإتمام التحقق." }
            if (cleanPhone.isNotBlank()) {
                require(SecurityUtils.isValidPhone(cleanPhone)) { "صيغة رقم الهاتف غير صحيحة." }
            }

            val hashedId = SecurityUtils.hashIdentityNumber(uid, cleanCountry, cleanId)
            val maskedSuffix = SecurityUtils.maskIdentityNumber(cleanId)

            val kycRef = db.collection("users").document(uid)
                .collection("private_kyc").document("verification")
            path = kycRef.path

            if (existingKyc == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to cleanFullName,
                    "documentType" to documentType,
                    "maskedIdSuffix" to maskedSuffix,
                    "idNumberHash" to hashedId,
                    "country" to cleanCountry,
                    "city" to cleanCity,
                    "verificationStatus" to "PENDING",
                    "hasDocumentPhoto" to hasDocumentPhoto,
                    "hasSelfieCapture" to hasSelfieCapture,
                    "phoneConfirmed" to phoneConfirmed,
                    "latitude" to safeLat,
                    "longitude" to safeLng,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                kycRef.set(payload).await()
            } else {
                val updateMap = mapOf(
                    "fullName" to cleanFullName,
                    "documentType" to documentType,
                    "maskedIdSuffix" to maskedSuffix,
                    "idNumberHash" to hashedId,
                    "country" to cleanCountry,
                    "city" to cleanCity,
                    "verificationStatus" to "PENDING",
                    "hasDocumentPhoto" to hasDocumentPhoto,
                    "hasSelfieCapture" to hasSelfieCapture,
                    "phoneConfirmed" to phoneConfirmed,
                    "latitude" to safeLat,
                    "longitude" to safeLng,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                kycRef.update(updateMap).await()
            }

            // Sync user badge status, role, phone, and pinned location without touching privileged fields
            val userRef = db.collection("users").document(uid)
            val syncedPhone = cleanPhone.ifBlank { existingProfile?.whatsappNumber.orEmpty() }
            if (existingProfile == null) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanFullName.take(60),
                        "city" to cleanCity,
                        "country" to cleanCountry,
                        "whatsappNumber" to syncedPhone,
                        "deliveryInCity" to true,
                        "deliveryFeeMad" to 20.0,
                        "preferredCurrency" to "MAD",
                        "accountRole" to "SELLER",
                        "latitude" to safeLat,
                        "longitude" to safeLng,
                        "sellerBadgeStatus" to "UNVERIFIED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            if (existingProfile?.sellerBadgeStatus != "VERIFIED") {
                userRef.update(
                    mapOf(
                        "sellerBadgeStatus" to "PENDING",
                        "accountRole" to "SELLER",
                        "city" to cleanCity,
                        "country" to cleanCountry,
                        "whatsappNumber" to syncedPhone,
                        "latitude" to safeLat,
                        "longitude" to safeLng,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else if (cleanPhone.isNotBlank()) {
                userRef.update(
                    mapOf(
                        "whatsappNumber" to syncedPhone,
                        "city" to cleanCity,
                        "country" to cleanCountry,
                        "latitude" to safeLat,
                        "longitude" to safeLng,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBroadcast(
        streamId: String,
        title: String,
        sellerName: String,
        sellerCity: String,
        category: String,
        durationSeconds: Long,
        clipSummaries: List<String>,
    ): Result<Unit> {
        var path = "users/saved_streams"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100).ifBlank { "بث مباشر محفوظ" }
            val cleanSeller = sellerName.trim().take(60).ifBlank { "متجر MissLive" }
            val cleanCity = sellerCity.trim().take(60).ifBlank { "المغرب" }
            val cleanCat = category.trim().take(50).ifBlank { "عام" }
            val safeClips = clipSummaries.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(20)
            val safeDuration = durationSeconds.coerceIn(0L, 86400L)

            val docRef = db.collection("users").document(uid)
                .collection("saved_streams").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "streamId" to streamId.take(128),
                    "title" to cleanTitle,
                    "sellerName" to cleanSeller,
                    "sellerCity" to cleanCity,
                    "category" to cleanCat,
                    "durationSeconds" to safeDuration,
                    "clipSummaries" to safeClips,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBroadcastClips(
        recordId: String,
        clipSummaries: List<String>,
    ): Result<Unit> {
        var path = "users/saved_streams"
        return try {
            val uid = requireUserId()
            require(isValidId(recordId))
            val safeClips = clipSummaries.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(20)
            val docRef = db.collection("users").document(uid)
                .collection("saved_streams").document(recordId)
            path = docRef.path
            docRef.update(mapOf("clipSummaries" to safeClips)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedBroadcast(recordId: String): Result<Unit> {
        var path = "users/saved_streams"
        return try {
            val uid = requireUserId()
            require(isValidId(recordId))
            val docRef = db.collection("users").document(uid)
                .collection("saved_streams").document(recordId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addFriend(
        friendId: String,
        friendName: String,
        friendCity: String,
    ): Result<Unit> {
        var path = "users/friends"
        return try {
            val uid = requireUserId()
            require(isValidId(friendId)) { "معرف الصديق غير صالح." }
            require(friendId != uid) { "لا يمكنك إضافة نفسك كصديق." }
            val cleanName = friendName.trim().take(60).ifBlank { "مستخدم" }
            val cleanCity = friendCity.trim().take(60)
            val docRef = db.collection("users").document(uid)
                .collection("friends").document(friendId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "friendId" to friendId,
                    "friendName" to cleanName,
                    "friendCity" to cleanCity,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendId: String): Result<Unit> {
        var path = "users/friends"
        return try {
            val uid = requireUserId()
            require(isValidId(friendId))
            val docRef = db.collection("users").document(uid)
                .collection("friends").document(friendId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createLiveStream(
        sellerName: String,
        title: String,
        category: String,
        coverKey: String,
        city: String,
        country: String,
        whatsappNumber: String,
        deliveryInCity: Boolean,
        deliveryFeeMad: Double,
        currency: String,
        latitude: Double,
        longitude: Double,
    ): Result<String> {
        var path = "live_streams"
        return try {
            val uid = requireUserId()
            val cleanSeller = sellerName.trim().take(60)
            val cleanTitle = title.trim().take(100)
            val cleanCity = city.trim().take(60)
            val cleanCountry = country.trim().take(60)
            val cleanPhone = whatsappNumber.trim().take(24)
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLng = longitude.coerceIn(-180.0, 180.0)
            require(cleanSeller.length >= 2) { "أدخل اسم المتجر أو البائع." }
            require(cleanTitle.length >= 3) { "أدخل عنواناً واضحاً للبث المباشر." }
            require(cleanCity.length >= 2) { "أدخل المدينة." }
            require(cleanCountry.length >= 2) { "أدخل الدولة." }
            require(SecurityUtils.isValidPhone(cleanPhone)) { "رقم الهاتف غير صحيح." }
            val safeCover = if (coverKey in listOf("fashion", "sneakers", "beauty", "tech")) coverKey else "fashion"

            val docRef = db.collection("live_streams").document()
            path = docRef.path
            val payload = mapOf(
                "sellerId" to uid,
                "sellerName" to cleanSeller,
                "sellerCity" to cleanCity,
                "sellerCountry" to cleanCountry,
                "sellerVerified" to false,
                "title" to cleanTitle,
                "category" to category.take(50),
                "coverKey" to safeCover,
                "whatsappNumber" to cleanPhone,
                "deliveryInCity" to deliveryInCity,
                "deliveryFeeMad" to deliveryFeeMad.coerceIn(0.0, 10000.0),
                "currency" to currency.ifBlank { "MAD" },
                "latitude" to safeLat,
                "longitude" to safeLng,
                "status" to "LIVE",
                "viewerCount" to 1L,
                "likeCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endLiveStream(streamId: String): Result<Unit> {
        val path = "live_streams/$streamId"
        return try {
            requireUserId()
            require(isValidId(streamId))
            db.collection("live_streams").document(streamId)
                .update(
                    mapOf(
                        "status" to "ENDED",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLiveStreamLocation(
        streamId: String,
        latitude: Double,
        longitude: Double,
    ): Result<Unit> {
        if (streamId.startsWith("showcase_")) return Result.success(Unit)
        val path = "live_streams/$streamId"
        return try {
            requireUserId()
            require(isValidId(streamId))
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLng = longitude.coerceIn(-180.0, 180.0)
            db.collection("live_streams").document(streamId)
                .update(
                    mapOf(
                        "latitude" to safeLat,
                        "longitude" to safeLng,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(displayName: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.length >= 2) { "الاسم يجب أن يتكون من حرفين على الأقل." }
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementLike(streamId: String): Result<Unit> {
        if (streamId.startsWith("showcase_")) return Result.success(Unit)
        val path = "live_streams/$streamId"
        return try {
            requireUserId()
            require(isValidId(streamId))
            db.collection("live_streams").document(streamId)
                .update(
                    mapOf(
                        "likeCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addProduct(
        streamId: String,
        name: String,
        description: String,
        category: String,
        price: Double,
        currency: String,
        stockQuantity: Long,
        colors: List<String>,
        sizes: List<String>,
        deliveryInCity: Boolean,
        imageUrl: String = "",
    ): Result<String> {
        var path = "live_streams/$streamId/products"
        return try {
            val uid = requireUserId()
            require(isValidId(streamId)) { "اختر بثاً مباشراً نشطاً لإضافة المنتج إليه." }
            val cleanName = name.trim().take(80)
            require(cleanName.length >= 2) { "أدخل اسم المنتج." }
            require(price > 0.0 && price <= 1000000.0) { "أدخل ثمناً صحيحاً أكبر من 0." }
            require(stockQuantity in 0L..100000L) { "الكمية غير صالحة." }
            val safeColors = colors.map { it.trim().take(30) }.filter { it.isNotEmpty() }.take(12).ifEmpty { listOf("أسود") }
            val safeSizes = sizes.map { it.trim().take(20) }.filter { it.isNotEmpty() }.take(16).ifEmpty { listOf("موحد") }
            val safeUrl = SecurityUtils.sanitizeHttpsUrl(imageUrl)

            val docRef = db.collection("live_streams").document(streamId)
                .collection("products").document()
            path = docRef.path

            val payload = mapOf(
                "sellerId" to uid,
                "streamId" to streamId,
                "name" to cleanName,
                "description" to description.trim().take(400),
                "category" to category.take(50),
                "price" to price,
                "currency" to currency.ifBlank { "MAD" },
                "stockQuantity" to stockQuantity,
                "colors" to safeColors,
                "sizes" to safeSizes,
                "deliveryInCity" to deliveryInCity,
                "imageUrl" to safeUrl,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductQuick(
        streamId: String,
        productId: String,
        price: Double,
        stockQuantity: Long,
        imageUrl: String? = null,
    ): Result<Unit> {
        val path = "live_streams/$streamId/products/$productId"
        return try {
            requireUserId()
            require(isValidId(streamId) && isValidId(productId))
            require(price > 0.0 && price <= 1000000.0) { "أدخل ثمناً صحيحاً أكبر من 0." }
            require(stockQuantity in 0L..100000L) { "الكمية غير صالحة." }
            val updateMap = mutableMapOf<String, Any>(
                "price" to price,
                "stockQuantity" to stockQuantity,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (imageUrl != null) {
                updateMap["imageUrl"] = SecurityUtils.sanitizeHttpsUrl(imageUrl)
            }
            db.collection("live_streams").document(streamId)
                .collection("products").document(productId)
                .update(updateMap)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(streamId: String, productId: String): Result<Unit> {
        val path = "live_streams/$streamId/products/$productId"
        return try {
            requireUserId()
            require(isValidId(streamId) && isValidId(productId))
            db.collection("live_streams").document(streamId)
                .collection("products").document(productId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        streamId: String,
        senderName: String,
        text: String,
        sellerMessage: Boolean,
    ): Result<Unit> {
        if (streamId.startsWith("showcase_")) return Result.success(Unit)
        var path = "live_streams/$streamId/messages"
        return try {
            val uid = requireUserId()
            require(isValidId(streamId))
            val cleanText = text.trim().take(240)
            require(cleanText.isNotEmpty()) { "أدخل رسالة قبل الإرسال." }
            val docRef = db.collection("live_streams").document(streamId)
                .collection("messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "streamId" to streamId,
                    "senderId" to uid,
                    "senderName" to senderName.trim().take(60).ifBlank { "مشاهد" },
                    "text" to cleanText,
                    "sellerMessage" to sellerMessage,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        sellerId: String,
        streamId: String,
        product: Product,
        selectedColor: String,
        selectedSize: String,
        quantity: Long,
        deliveryFee: Double,
        paymentMethod: String,
        deliveryMode: String,
        buyerCity: String,
        buyerAddress: String,
        buyerPhone: String,
    ): Result<Unit> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            require(uid != sellerId) { "لا يمكنك طلب منتج من متجرك الخاص." }
            val cleanCity = buyerCity.trim().take(60)
            val cleanAddress = buyerAddress.trim().take(200)
            val cleanPhone = buyerPhone.trim().take(24)
            require(quantity in 1L..999L) { "الكمية يجب أن تكون بين 1 و 999." }
            require(cleanCity.length >= 2) { "المرجو إدخال مدينتك." }
            require(cleanAddress.length >= 4) { "المرجو إدخال العنوان أو الحي." }
            require(SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 6) {
                "المرجو إدخال رقم هاتف دولي صحيح للتأكيد."
            }
            val fee = deliveryFee.coerceIn(0.0, 10000.0)
            val total = product.price * quantity + fee

            val docRef = db.collection("orders").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "buyerId" to uid,
                    "sellerId" to sellerId,
                    "streamId" to streamId,
                    "productId" to product.id,
                    "productName" to product.name.trim().take(80),
                    "selectedColor" to selectedColor.trim().take(30).ifBlank { "افتراضي" },
                    "selectedSize" to selectedSize.trim().take(20).ifBlank { "موحد" },
                    "quantity" to quantity,
                    "unitPrice" to product.price,
                    "deliveryFee" to fee,
                    "totalPrice" to total,
                    "currency" to product.currency.ifBlank { "MAD" },
                    "paymentMethod" to paymentMethod,
                    "deliveryMode" to deliveryMode,
                    "buyerCity" to cleanCity,
                    "buyerAddress" to cleanAddress,
                    "buyerPhone" to cleanPhone,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(isValidId(orderId))
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(
        sellerId: String,
        reviewerName: String,
        rating: Long,
        comment: String,
    ): Result<Unit> {
        var path = "reviews"
        return try {
            val uid = requireUserId()
            require(uid != sellerId) { "لا يمكنك تقييم متجرك الخاص." }
            require(rating in 1L..5L) { "اختر تقييماً من 1 إلى 5 نجوم." }
            val cleanComment = comment.trim().take(300)
            require(cleanComment.length >= 2) { "اكتب تعليقاً قصيراً عن تجربتك." }
            val docRef = db.collection("reviews").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "sellerId" to sellerId,
                    "reviewerId" to uid,
                    "reviewerName" to reviewerName.trim().take(60).ifBlank { "مشترٍ" },
                    "rating" to rating,
                    "comment" to cleanComment,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
