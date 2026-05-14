package com.nammaplatform.app.data.repository

import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseHelper.auth
    private val firestore = FirebaseHelper.firestore

    suspend fun loginUser(email: String, password: String): Result<FirebaseUser> {
        return runCatching {
            // Firebase Auth call is awaited so ViewModel coroutines can expose a clean LiveData state.
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user ?: throw FirebaseAuthException("NO_USER", "User account was not returned.")
        }
    }

    suspend fun registerUser(name: String, email: String, password: String): Result<FirebaseUser> {
        return runCatching {
            // Create the Firebase Auth account first, then mirror the profile under users/{uid}.
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: throw FirebaseAuthException("NO_USER", "User account was not returned.")

            val profile = mapOf(
                "uid" to firebaseUser.uid,
                "name" to name,
                "email" to email,
                "createdAt" to FieldValue.serverTimestamp(),
                Constants.FIELD_PREFERRED_LANGUAGE to "kn",
                Constants.FIELD_PREFERRED_STATION to null,
                Constants.FIELD_RECENT_STATIONS to emptyList<String>()
            )

            firestore.collection(Constants.COLLECTION_USERS)
                .document(firebaseUser.uid)
                .set(profile)
                .await()

            firebaseUser
        }
    }
}
