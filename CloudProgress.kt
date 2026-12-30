package com.azazel.evolution.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Firebase-backed progress. Add google-services.json to the app module to enable cloud sync. */
class CloudProgress {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun signInOrCreate(email: String, password: String) {
        try { auth.signInWithEmailAndPassword(email, password).await() }
        catch (_: Exception) { auth.createUserWithEmailAndPassword(email, password).await() }
    }

    suspend fun saveXp(totalXp: Int, completedQuestIds: List<String>) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("profile").document("progress")
            .set(mapOf("totalXp" to totalXp, "completedQuestIds" to completedQuestIds, "updatedAt" to System.currentTimeMillis())).await()
    }

    suspend fun loadXp(): Pair<Int, List<String>> {
        val uid = auth.currentUser?.uid ?: return 0 to emptyList()
        val snap = db.collection("users").document(uid).collection("profile").document("progress").get().await()
        return (snap.getLong("totalXp")?.toInt() ?: 0) to (snap.get("completedQuestIds") as? List<String> ?: emptyList())
    }
}
