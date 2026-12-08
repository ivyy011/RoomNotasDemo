package com.cuvalles.mydataroom.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "apellido") val apellido: String,
    @ColumnInfo(name = "edad") val edad: Int,
    @ColumnInfo(name = "estatura") val estatura: Float,
    @ColumnInfo(name = "peso") val peso: Float
)
