package com.example.travelbuddies.authentication

import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.CredentialManager
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class AuthRepository private constructor(
    private val firebaseAuth: FirebaseAuth,
    val credentialManager: CredentialManager) {

    private val _currentUserFlow = callbackFlow{  // Expose a Flow<FirebaseUser?> that emits whenever auth state changes
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }

        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser)

        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }.distinctUntilChanged()

    val currentUserFlow: Flow<FirebaseUser?> = _currentUserFlow

     // Given the `Credential` returned by CredentialManager, finish `firebaseAuth.signInWithCredential(...)`. Returns Result<FirebaseUser> to indicate success or failure.
    suspend fun signInWithCredentialManagerResult(credential: Credential): Result<FirebaseUser> {
        return try {
            if (credential is GoogleIdTokenCredential) {
                val idToken = credential.idToken
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
                Result.success(authResult.user!!)
            } else {
                Result.failure(IllegalArgumentException("Credential from CredentialManager was not a Google ID Token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

     // Sign out from Firebase and clear CredentialManager state
    suspend fun signOut(): Result<Unit> {
        return try {
            firebaseAuth.signOut()  // Sign out of Firebase
            val clearRequest = ClearCredentialStateRequest()
            credentialManager.clearCredentialState(clearRequest)  // Clear any saved CredentialManager
            Result.success(Unit)
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Error clearing credential state: ${e.localizedMessage}")
            Result.failure(e)
        } catch (e: ClearCredentialException) {
            Log.e(TAG, "Error clearing credential state: ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "AuthRepository"

        @Volatile private var INSTANCE: AuthRepository? = null

        // Initialize the AuthRepository
        fun initialize(
            firebaseAuth: FirebaseAuth,
            credentialManager: CredentialManager,
        ) {
            synchronized(this) {
                if (INSTANCE == null) {
                    INSTANCE = AuthRepository(firebaseAuth, credentialManager)
                }
            }
        }

        // Return the instance of AuthRepository
        fun getInstance(): AuthRepository {
            return INSTANCE
                ?: throw IllegalStateException("AuthRepository must be initialized in Application.onCreate()")
        }
    }
}