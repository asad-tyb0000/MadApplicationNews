package com.example.madevaluationfinals

import com.google.firebase.Firebase
import com.google.firebase.database.database

object FirebaseUtils {
    private val database = Firebase.database
    private val myRef = database.getReference("connection_test")

    fun testConnection() {
        myRef.setValue("Success! Firebase is working properly.")
            .addOnSuccessListener {
                println("Firebase write successful!")
            }
            .addOnFailureListener { e ->
                println("Firebase write failed: ${e.message}")
            }
    }
}
