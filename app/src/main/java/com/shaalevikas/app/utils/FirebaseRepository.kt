package com.shaalevikas.app.utils

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.shaalevikas.app.models.Donor
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.models.Update
import com.shaalevikas.app.models.User
import kotlinx.coroutines.tasks.await

/**
 * Firebase repository handling all Firestore and Storage operations.
 *
 * @author Ankit Singh (1MV22EC021)
 */
object FirebaseRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // ─── Collection References ────────────────────────────────────────────────
    private val needsRef     = db.collection("needs")
    private val usersRef     = db.collection("users")
    private val donorsRef    = db.collection("donors")
    private val updatesRef   = db.collection("updates")

    // ─── School Needs ─────────────────────────────────────────────────────────

    /** Fetch all school needs, ordered by createdAt descending. */
    suspend fun getAllNeeds(): List<SchoolNeed> {
        return try {
            needsRef.orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
                .documents
                .mapNotNull { it.toObject(SchoolNeed::class.java)?.copy(id = it.id) }
        } catch (e: Exception) { emptyList() }
    }

    /** Fetch needs filtered by category. */
    suspend fun getNeedsByCategory(category: String): List<SchoolNeed> {
        return try {
            needsRef.whereEqualTo("category", category)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
                .documents
                .mapNotNull { it.toObject(SchoolNeed::class.java)?.copy(id = it.id) }
        } catch (e: Exception) { emptyList() }
    }

    /** Add a new school need. */
    suspend fun addNeed(need: SchoolNeed): Result<String> {
        return try {
            val docRef = needsRef.add(need).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    /** Update an existing need. */
    suspend fun updateNeed(need: SchoolNeed): Result<Unit> {
        return try {
            needsRef.document(need.id).set(need).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    /** Delete a need by ID. */
    suspend fun deleteNeed(needId: String): Result<Unit> {
        return try {
            needsRef.document(needId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ─── Pledge Support ───────────────────────────────────────────────────────

    /**
     * Pledge support for a need.
     * Increments pledgeCount and raisedAmount atomically.
     */
    suspend fun pledgeSupport(needId: String, userId: String, amount: Double): Result<Unit> {
        return try {
            db.runTransaction { transaction ->
                val needDoc = transaction.get(needsRef.document(needId))
                val current = needDoc.getLong("pledgeCount") ?: 0L
                val raised  = needDoc.getDouble("raisedAmount") ?: 0.0
                transaction.update(needsRef.document(needId), mapOf(
                    "pledgeCount"  to current + 1,
                    "raisedAmount" to raised + amount,
                    "updatedAt"    to System.currentTimeMillis()
                ))
                val donorDoc = transaction.get(donorsRef.document(userId))
                val donorPledges = donorDoc.getLong("pledgeCount") ?: 0L
                val donorTotal   = donorDoc.getDouble("totalContribution") ?: 0.0
                transaction.update(donorsRef.document(userId), mapOf(
                    "pledgeCount"         to donorPledges + 1,
                    "totalContribution"   to donorTotal + amount,
                    "pledgedNeedIds"      to com.google.firebase.firestore.FieldValue.arrayUnion(needId)
                ))
            }.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ─── Donors / Hall of Fame ────────────────────────────────────────────────

    /** Get all donors sorted by pledgeCount. */
    suspend fun getTopDonors(limit: Long = 20): List<Donor> {
        return try {
            donorsRef.orderBy("pledgeCount", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(limit).get().await()
                .documents
                .mapNotNull { it.toObject(Donor::class.java)?.copy(id = it.id) }
        } catch (e: Exception) { emptyList() }
    }

    /** Create or update donor profile. */
    suspend fun upsertDonor(donor: Donor): Result<Unit> {
        return try {
            donorsRef.document(donor.id).set(donor).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ─── Users ────────────────────────────────────────────────────────────────

    /** Save / update user profile. */
    suspend fun saveUser(user: User): Result<Unit> {
        return try {
            usersRef.document(user.uid).set(user).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    /** Get user by UID. */
    suspend fun getUser(uid: String): User? {
        return try {
            usersRef.document(uid).get().await().toObject(User::class.java)
        } catch (e: Exception) { null }
    }

    // ─── Progress Updates ─────────────────────────────────────────────────────

    /** Post a new progress update for a need. */
    suspend fun postUpdate(update: Update): Result<String> {
        return try {
            val docRef = updatesRef.add(update).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    /** Get updates for a specific need. */
    suspend fun getUpdatesForNeed(needId: String): List<Update> {
        return try {
            updatesRef.whereEqualTo("needId", needId)
                .orderBy("postedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
                .documents
                .mapNotNull { it.toObject(Update::class.java)?.copy(id = it.id) }
        } catch (e: Exception) { emptyList() }
    }

    // ─── Storage ──────────────────────────────────────────────────────────────

    /**
     * Upload an image to Firebase Storage.
     * @param path  Storage path e.g. "needs/before/abc123.jpg"
     * @param bytes Raw image bytes
     * @return Download URL string on success
     */
    suspend fun uploadImage(path: String, bytes: ByteArray): Result<String> {
        return try {
            val ref = storage.reference.child(path)
            ref.putBytes(bytes).await()
            val url = ref.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: Exception) { Result.failure(e) }
    }
}
