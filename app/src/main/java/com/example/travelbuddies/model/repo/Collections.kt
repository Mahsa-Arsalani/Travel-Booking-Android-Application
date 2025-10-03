package com.example.travelbuddies.model.repo

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestore

object Collections {
    private const val USERS = "users"
    private const val TRAVEL_PROPOSALS = "travelProposals"

    private val db: FirebaseFirestore
        get() = Firebase.firestore

    init {
        db.firestoreSettings = FirebaseFirestoreSettings.Builder().build()
    }

    val users = db.collection(USERS)
    val travelProposals = db.collection(TRAVEL_PROPOSALS)
}