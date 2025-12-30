package com.pmob.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditBooking : AppCompatActivity() {

    private lateinit var spinnerEditJadwal: Spinner
    private lateinit var btnConfirmEdit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_update_class)

        spinnerEditJadwal = findViewById(R.id.spinnerEditJadwal)
        btnConfirmEdit = findViewById(R.id.btnConfirmEdit)

        val bookingKey = intent.getStringExtra("bookingKey") ?: ""
        val jadwalLama = intent.getStringExtra("jadwal") ?: ""

        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: return

        val bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(uid)
            .child(bookingKey)

        val jadwalList = arrayOf(
            "Pilih Jadwal",
            "Senin 13.45 - 15.00 WIB",
            "Selasa 10.00 - 11.30 WIB",
            "Rabu 08.00 - 09.30 WIB",
            "Kamis 13.00 - 14.30 WIB"
        )

        spinnerEditJadwal.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jadwalList)

        // Set jadwal lama sebagai default
        val index = jadwalList.indexOf(jadwalLama)
        if (index >= 0) spinnerEditJadwal.setSelection(index)

        btnConfirmEdit.setOnClickListener {
            val jadwalBaru = spinnerEditJadwal.selectedItem.toString()

            if (jadwalBaru == "Pilih Jadwal") {
                Toast.makeText(this, "Pilih jadwal baru", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            bookingRef.child("jadwal").setValue(jadwalBaru)
                .addOnSuccessListener {
                    Toast.makeText(this, "Jadwal berhasil diubah", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal mengubah jadwal", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
