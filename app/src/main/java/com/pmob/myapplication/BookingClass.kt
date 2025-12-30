package com.pmob.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore

class BookingClass : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var bookingRef: DatabaseReference

    // ===================== LIFECYCLE =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.booking)

        // 1. INIT UI
        val spinnerMapel = findViewById<Spinner>(R.id.spinnerMapel)
        val spinnerJadwal = findViewById<Spinner>(R.id.spinnerJadwal)
        val edtNama = findViewById<EditText>(R.id.edtNama)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val btnBook = findViewById<Button>(R.id.btnBook)

        // Disable input nama & email
        edtNama.isEnabled = false
        edtEmail.isEnabled = false

        // 2. AUTH CHECK
        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val uid = user.uid

        // 3. INIT FIRESTORE & DATABASE
        firestore = FirebaseFirestore.getInstance()
        bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(uid)

        // 4. LOAD USER DATA
        loadUserData(uid, edtNama, edtEmail)

        // 5. SETUP SPINNER
        setupSpinner(spinnerMapel, spinnerJadwal)

        // 6. BUTTON BOOK
        btnBook.setOnClickListener {
            handleBooking(
                uid = uid,
                spinnerMapel = spinnerMapel,
                spinnerJadwal = spinnerJadwal,
                edtNama = edtNama,
                edtEmail = edtEmail
            )
        }

        // 7. BOTTOM NAVIGATION
        setupBottomNavigation()
    }

    // ===================== LOAD USER =====================
    private fun loadUserData(
        uid: String,
        edtNama: EditText,
        edtEmail: EditText
    ) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    edtNama.setText(document.getString("nama"))
                    edtEmail.setText(document.getString("email"))
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memuat data user", Toast.LENGTH_SHORT).show()
            }
    }

    // ===================== SPINNER =====================
    private fun setupSpinner(
        spinnerMapel: Spinner,
        spinnerJadwal: Spinner
    ) {
        val mapelList = arrayOf(
            "Pilih Mata Pelajaran",
            "Matematika",
            "Fisika",
            "Biologi",
            "Kimia",
            "Informatika",
            "PPKN",
            "Bahasa Inggris",
            "Bahasa Indonesia"
        )

        val jadwalList = arrayOf(
            "Pilih Jadwal",
            "Senin 13.45 - 15.00 WIB",
            "Selasa 10.00 - 11.30 WIB",
            "Rabu 08.00 - 09.30 WIB",
            "Kamis 13.00 - 14.30 WIB"
        )

        spinnerMapel.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mapelList)

        spinnerJadwal.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jadwalList)
    }

    // ===================== BOOKING =====================
    private fun handleBooking(
        uid: String,
        spinnerMapel: Spinner,
        spinnerJadwal: Spinner,
        edtNama: EditText,
        edtEmail: EditText
    ) {
        val mapel = spinnerMapel.selectedItem.toString()
        val jadwal = spinnerJadwal.selectedItem.toString()

        // Validasi
        if (mapel == "Pilih Mata Pelajaran" ||
            jadwal == "Pilih Jadwal"
        ) {
            Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek maksimal 3 booking
        bookingRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                if (snapshot.childrenCount >= 3) {
                    Toast.makeText(
                        this@BookingClass,
                        "Maksimal 3 kelas",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }

                val bookingData = hashMapOf(
                    "mapel" to mapel,
                    "jadwal" to jadwal,
                    "nama" to edtNama.text.toString(),
                    "email" to edtEmail.text.toString(),
                    "timestamp" to System.currentTimeMillis()
                )

                bookingRef.push()
                    .setValue(bookingData)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this@BookingClass,
                            "Booking berhasil",
                            Toast.LENGTH_SHORT
                        ).show()

                        startActivity(
                            Intent(this@BookingClass, Home::class.java)
                        )
                        finish()
                    }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@BookingClass,
                    "Gagal menyimpan data",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // ===================== BOTTOM NAV =====================
    private fun setupBottomNavigation() {

        findViewById<ImageView>(R.id.iconHome).setOnClickListener {
            startActivity(Intent(this, Home::class.java))
            finish()
        }

//        findViewById<ImageView>(R.id.iconReport).setOnClickListener {
//            startActivity(Intent(this, Report::class.java))
//            finish()
//        }
//
//        findViewById<ImageView>(R.id.iconProfile).setOnClickListener {
//            startActivity(Intent(this, Profile::class.java))
//            finish()
//        }
    }
}
