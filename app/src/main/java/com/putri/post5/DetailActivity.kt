package com.putri.post5

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.putri.post5.data.DatabasePostingan
import com.putri.post5.data.Postingan
import com.putri.post5.databinding.ActivityDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val database by lazy { DatabasePostingan.getDatabase(this) }
    private var selectedImageUri: Uri? = null
    private var editId: Int? = null

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.ivPreview.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = intent.getIntExtra("dataId", -1).takeIf { it != -1 }

        // Request permission untuk akses galeri
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 100)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 100)
            }
        }

        // Jika edit, load data dari DB
        editId?.let { id ->
            lifecycleScope.launch(Dispatchers.IO) {
                val data = database.postinganDao().getAllPostingan().find { it.id == id }
                data?.let {
                    withContext(Dispatchers.Main) {
                        binding.etJudul.setText(it.judul)
                        binding.etIsi.setText(it.isi)
                        binding.etNamaUser.setText(it.namaUser)
                        it.gambarUri?.let { path ->
                            // Load dari path lokal (bukan URI galeri)
                            val file = File(path)
                            if (file.exists()) {
                                selectedImageUri = Uri.fromFile(file)
                                binding.ivPreview.setImageURI(selectedImageUri)
                            }
                        }
                    }
                }
            }
        }

        binding.btnPilihGambar.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNamaUser.text.toString().trim()
            val judul = binding.etJudul.text.toString().trim()
            val isi = binding.etIsi.text.toString().trim()

            if (nama.isEmpty() || judul.isEmpty() || isi.isEmpty()) {
                Toast.makeText(this, "Isi semua kolom dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Copy gambar ke internal storage jika ada
            val gambarPath = selectedImageUri?.let { copyImageToInternalStorage(it) }
            if (selectedImageUri != null && gambarPath == null) {
                Toast.makeText(this, "Gagal menyimpan gambar, coba lagi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val post = Postingan(
                id = editId ?: 0,
                namaUser = nama,
                judul = judul,
                isi = isi,
                gambarUri = gambarPath  // Simpan path lokal
            )

            // Panggil DAO di background thread
            lifecycleScope.launch(Dispatchers.IO) {
                if (editId != null) {
                    database.postinganDao().update(post)
                } else {
                    database.postinganDao().insert(post)
                }

                // Kembali ke UI thread
                withContext(Dispatchers.Main) {
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            }
        }

        binding.btnHapus.setOnClickListener {
            editId?.let { id ->
                lifecycleScope.launch(Dispatchers.IO) {
                    val data = database.postinganDao().getAllPostingan().find { it.id == id }
                    data?.let { database.postinganDao().delete(it) }
                    withContext(Dispatchers.Main) {
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                }
            }
        }
    }

    private fun copyImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath  // Return path untuk disimpan di DB
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Handle permission result (opsional, tapi baik ditambahkan)
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission diberikan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission ditolak, tidak bisa akses galeri", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
