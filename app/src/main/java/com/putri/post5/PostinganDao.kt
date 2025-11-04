package com.putri.post5.data

import androidx.room.*

@Dao
interface PostinganDao {
    @Query("SELECT * FROM tb_postingan ORDER BY id DESC")
    fun getAllPostingan(): List<Postingan>

    @Insert
    fun insert(postingan: Postingan)

    @Update
    fun update(postingan: Postingan)

    @Delete
    fun delete(postingan: Postingan)
}

