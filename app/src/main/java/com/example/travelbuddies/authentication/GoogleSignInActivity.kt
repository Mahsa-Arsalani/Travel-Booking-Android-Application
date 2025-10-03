package com.example.travelbuddies.authentication

import android.os.Bundle
import android.util.Log
import androidx.credentials.GetCredentialRequest
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.travelbuddies.R
import com.example.travelbuddies.model.repo.UserModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoogleSignInActivity : AppCompatActivity() {

    private val TAG = "GoogleSignInActivity"

    private lateinit var authRepo: AuthRepository
    private lateinit var userSession: UserSession

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authRepo = AuthRepository.getInstance()
        userSession = UserSession.getInstance()

        if (intent.action == ACTION_SIGN_OUT) {
            lifecycleScope.launch {
                val result = userSession.signOut()
                if (result.isSuccess) {
                    Log.d(TAG, "Signed out successfully")
                    finish()
                } else {
                    Log.e(TAG, "Sign-out failed: ${result.exceptionOrNull()?.localizedMessage}")
                }
            }
            return
        }
        else { // Launch the CredentialManager flow if not signing out
            launchCredentialManager()
        }
    }

    // Launch CredentialManager Google ID Token request
    private fun launchCredentialManager() {
        // 1) Build a GetGoogleIdOption with your Web client ID
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(false) // allow all accounts, not only previously authorized
            .build()

        // 2) Build the GetCredentialRequest
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        // 3) Launch CredentialManager.getCredential(...)
        lifecycleScope.launch {
            try {
                val result = authRepo
                    .credentialManager
                    .getCredential(this@GoogleSignInActivity, request)

                val returnedCred = result.credential
                if (returnedCred is CustomCredential &&
                    returnedCred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    // Convert CustomCredential → GoogleIdTokenCredential
                    val googleIdTokenCred = GoogleIdTokenCredential.createFrom(returnedCred.data)

                    // Now finish Firebase auth:
                    handleGoogleIdTokenCredential(googleIdTokenCred)
                } else {
                    // Something else was returned (e.g., user canceled or some unexpected type)
                    Log.e(TAG, "Credential was not a Google ID Token: type=${returnedCred.type}")
                    updateUI(null)
                }
            } catch (e: GetCredentialException) {
                // User canceled or no credential available
                Log.e(TAG, "Could not retrieve credentials: ${e.localizedMessage}")
                updateUI(null)
            }
        }
    }

     // Given a valid GoogleIdTokenCredential, hand it to AuthRepository to finish the Firebase sign-in.
    private suspend fun handleGoogleIdTokenCredential(googleIdTokenCred: GoogleIdTokenCredential) {
        try {
            val signInResult = authRepo.signInWithCredentialManagerResult(googleIdTokenCred)
            if (signInResult.isSuccess) {
                val firebaseUser = signInResult.getOrNull()!!
                Log.d(TAG, "Firebase signInWithCredential succeeded: UID=${firebaseUser.uid}")
                updateUI(firebaseUser)
            } else {
                Log.e(
                    TAG,
                    "Firebase signInWithCredential failed: ${signInResult.exceptionOrNull()?.localizedMessage}"
                )
                updateUI(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception completing Firebase sign-in: ${e.localizedMessage}")
            updateUI(null)
        }
    }

    // Update UI or navigate based on the signed-in user
    private fun updateUI(user: FirebaseUser?) {
        if (user == null) { // User is signed out
            Log.d(TAG, "User is signed out")
            setResult(ERROR)
            finish()
        } else {  // User is signed in
            Log.d(TAG, "User is signed in: ${user.email} (uid=${user.uid})")

            lifecycleScope.launch(Dispatchers.IO) {  // Check if User already exists in the DB
                try {
                    val existingUser = UserModel.getUserById(user.uid)
                    if (existingUser == null) { // The user does not exist in the DB
                        Log.d(TAG, "New user. Creating in Firestore.")

                        withContext(Dispatchers.Main) {
                            setResult(NEEDS_REGISTRATION)
                            finish()
                        }
                    } else {  // The user already exists in the DB
                        Log.d(TAG, "Existing user found in Firestore.")
                        setResult(RESULT_OK)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in updateUI user processing: ${e.localizedMessage}", e)
                } finally {
                    withContext(Dispatchers.Main) {
                        finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_SIGN_OUT = "com.example.travelbuddies.ACTION_SIGN_OUT"
        const val NEEDS_REGISTRATION = 6666
        const val ERROR = 6665
    }
}