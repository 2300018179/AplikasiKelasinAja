package com.pmob.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


class Registration : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registration)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val inputNama = findViewById<EditText>(R.id.inputNama)
        val inputEmail = findViewById<EditText>(R.id.inputEmail)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        // Tombol kembali
        btnBack.setOnClickListener {
            finish()
        }

        btnRegister.setOnClickListener {

            val nama = inputNama.text.toString().trim()
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString()

            if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email.contains("@")) {
                Toast.makeText(this, "Email tidak valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern =
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#\$%^&+=!]).{8,}$"

            if (!Regex(passwordPattern).matches(password)) {
                Toast.makeText(this, "Password harus 8+ karakter,\nada huruf besar, kecil, angka, dan simbol!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Registrasi ke firebase auth
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->

                    val uid = result.user!!.uid

                    // Format ke firestore
                    val userData = hashMapOf(
                        "uid" to uid,
                        "nama" to nama,
                        "email" to email,
                        "createdAt" to System.currentTimeMillis()
                    )

                    // Simpan ke firestore
                    firestore.collection("users")
                        .document(uid)
                        .set(userData)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Gagal menyimpan data user", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Registrasi gagal: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}