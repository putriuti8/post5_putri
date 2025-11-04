package com.putri.post5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tb_postingan")
data class Postingan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val namaUser: String,
    val judul: String,
    val isi: String,
    val gambarUri: String? = null
)
