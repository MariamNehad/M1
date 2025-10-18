package com.example.application

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var usersRef: DatabaseReference

    private lateinit var profileIcon: ImageView
    private lateinit var editUserName: EditText
    private lateinit var editUserEmail: EditText
    private lateinit var editUserPhone: EditText
    private lateinit var editUserAddress: EditText
    private lateinit var btnSave: Button
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        usersRef = database.getReference("users")

        // Initialize Views
        profileIcon = findViewById(R.id.profileIcon)
        editUserName = findViewById(R.id.editUserName)
        editUserEmail = findViewById(R.id.editUserEmail)
        editUserPhone = findViewById(R.id.editUserPhone)
        editUserAddress = findViewById(R.id.editUserAddress)
        btnSave = findViewById(R.id.btnSave)
        btnLogout = findViewById(R.id.btnLogout)

        // Load user profile
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val uid = currentUser.uid
            loadUserProfile(uid)
        } else {
            Toast.makeText(this, "User not found, please login again", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }

        // Handle Save button
        btnSave.setOnClickListener {
            val name = editUserName.text.toString().trim()
            val phone = editUserPhone.text.toString().trim()
            val address = editUserAddress.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else {
                saveUserProfile(name, phone, address)
            }
        }

        // Handle Logout button
        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }

    private fun loadUserProfile(uid: String) {
        usersRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").getValue(String::class.java) ?: ""
                val email = snapshot.child("email").getValue(String::class.java) ?: auth.currentUser?.email ?: ""
                val phone = snapshot.child("phone").getValue(String::class.java) ?: ""
                val address = snapshot.child("address").getValue(String::class.java) ?: ""

                editUserName.setText(name)
                editUserEmail.setText(email)
                editUserPhone.setText(phone)
                editUserAddress.setText(address)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ProfileActivity,
                    "Failed to load profile: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun saveUserProfile(name: String, phone: String, address: String) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val uid = currentUser.uid
            val updates = mapOf(
                "name" to name,
                "phone" to phone,
                "address" to address
            )
            usersRef.child(uid).updateChildren(updates).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Failed to update profile: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(this, "User not found, please login again", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
