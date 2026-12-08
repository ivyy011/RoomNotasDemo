package com.cuvalles.mydataroom.data.local.entity

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(usuario: Usuario): Long

    @Update
    suspend fun update(usuario: Usuario)

    @Delete
    suspend fun delete(usuario: Usuario)

    @Query("SELECT * FROM usuarios ORDER BY uid ASC")
    fun getUsuarios(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE uid = :uid")
    suspend fun getUsuarioPorId(uid: Int): Usuario?
}
