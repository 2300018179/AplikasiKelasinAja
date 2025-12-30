package com.pmob.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class Home : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var bookingRef: DatabaseReference

    // ===================== LIFECYCLE =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home)

        // AUTH CHECK
        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        if (user == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val uid = user.uid

        // FIREBASE REFERENCE
        bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(uid)

        loadBookingData()
        setupBottomNavigation()
    }

    // ===================== LOAD DATA =====================
    private fun loadBookingData() {

        bookingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val txtNoBooking = findViewById<TextView>(R.id.txtNoBooking)

                val cards = listOf(
                    findViewById<LinearLayout>(R.id.card1),
                    findViewById<LinearLayout>(R.id.card2),
                    findViewById<LinearLayout>(R.id.card3)
                )

                cards.forEach { it.visibility = View.GONE }

                if (!snapshot.exists()) {
                    txtNoBooking.visibility = View.VISIBLE
                    return
                }

                txtNoBooking.visibility = View.GONE
                var index = 0

                for (data in snapshot.children) {
                    if (index >= cards.size) break

                    val mapel = data.child("mapel").value.toString()
                    val jadwal = data.child("jadwal").value.toString()
                    val bookingKey = data.key ?: return

                    setupCard(
                        cards[index],
                        mapel,
                        jadwal,
                        bookingKey
                    )

                    cards[index].visibility = View.VISIBLE
                    index++
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@Home,
                    "Gagal memuat data",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // ===================== CARD =====================
    private fun setupCard(
        card: LinearLayout,
        mapel: String,
        jadwal: String,
        bookingKey: String
    ) {
        val txtMapel = card.findViewById<TextView>(R.id.txtMapel)
        val txtJadwal = card.findViewById<TextView>(R.id.txtJadwal)
        val btnJoin = card.findViewById<Button>(R.id.btnJoin)
        val btnEdit = card.findViewById<Button>(R.id.btnEdit)
        val btnDelete = card.findViewById<Button>(R.id.btnDelete)

        txtMapel.text = mapel
        txtJadwal.text = jadwal

        // JOIN
        btnJoin.setOnClickListener {
            showClassRoomDialog(
                sesi = "Pertemuan 1",
                slot = jadwal,
                durasi = "75 menit"
            )
        }

        // EDIT (POPUP)
        btnEdit.setOnClickListener {
            showEditDialog(
                bookingKey = bookingKey,
                currentJadwal = jadwal
            )
        }

        // DELETE
        btnDelete.setOnClickListener {
            showDeleteDialog(bookingKey)
        }
    }

    // ===================== EDIT DIALOG =====================
    private fun showEditDialog(
        bookingKey: String,
        currentJadwal: String
    ) {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_update_class,
            null
        )

        val spinner = dialogView.findViewById<Spinner>(R.id.spinnerEditJadwal)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirmEdit)

        val jadwalList = arrayOf(
            "Senin 13.45 - 15.00 WIB",
            "Selasa 10.00 - 11.30 WIB",
            "Rabu 08.00 - 09.30 WIB",
            "Kamis 13.00 - 14.30 WIB"
        )

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            jadwalList
        )

        val index = jadwalList.indexOf(currentJadwal)
        if (index >= 0) spinner.setSelection(index)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnConfirm.setOnClickListener {
            val newJadwal = spinner.selectedItem.toString()

            bookingRef.child(bookingKey)
                .child("jadwal")
                .setValue(newJadwal)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Jadwal berhasil diubah",
                        Toast.LENGTH_SHORT
                    ).show()
                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    // ===================== DELETE DIALOG =====================
    private fun showDeleteDialog(bookingKey: String) {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_delete_class,
            null
        )

        val btnIya = dialogView.findViewById<Button>(R.id.btnIya)
        val btnTidak = dialogView.findViewById<Button>(R.id.btnTidak)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnIya.setOnClickListener {
            bookingRef.child(bookingKey).removeValue()
            dialog.dismiss()
        }

        btnTidak.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // ===================== CLASS ROOM DIALOG =====================
    private fun showClassRoomDialog(
        sesi: String,
        slot: String,
        durasi: String
    ) {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_join_class,
            null
        )

        val txtSesi = dialogView.findViewById<TextView>(R.id.txtSesi)
        val txtSlot = dialogView.findViewById<TextView>(R.id.txtSlot)
        val txtDurasi = dialogView.findViewById<TextView>(R.id.txtDurasi)

        val btnMeet = dialogView.findViewById<Button>(R.id.btnMeet)
        val btnMateri = dialogView.findViewById<Button>(R.id.btnMateri)
        val btnClose = dialogView.findViewById<Button>(R.id.btnClose)

        txtSesi.text = sesi
        txtSlot.text = slot
        txtDurasi.text = durasi

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnMeet.setOnClickListener {
            openLink("https://meet.google.com/xxx-yyy")
        }

        btnMateri.setOnClickListener {
            openLink("https://res.cloudinary.com/xxx/materi.pdf")
        }

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // ===================== BOTTOM NAV =====================
    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.iconBooking).setOnClickListener {
            startActivity(Intent(this, BookingClass::class.java))
            finish()
        }
    }

    // ===================== UTIL =====================
    private fun openLink(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
