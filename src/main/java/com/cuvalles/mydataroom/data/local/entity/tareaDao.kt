package com.cuvalles.mydataroom.data.local.entity

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tarea: Tarea): Long

    @Update
    suspend fun update(tarea: Tarea)

    @Delete
    suspend fun delete(tarea: Tarea)

    @Query("SELECT * FROM tareas ORDER BY id DESC")
    fun getTareas(): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun getTareasPorUsuario(usuarioId: Int): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE id = :id")
    suspend fun getTareaPorId(id: Int): Tarea?
}
