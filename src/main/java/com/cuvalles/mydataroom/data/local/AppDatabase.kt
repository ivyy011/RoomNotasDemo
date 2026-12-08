package com.cuvalles.mydataroom.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cuvalles.mydataroom.data.local.entity.Tarea
import com.cuvalles.mydataroom.data.local.entity.TareaDao
import com.cuvalles.mydataroom.data.local.entity.Usuario
import com.cuvalles.mydataroom.data.local.entity.UsuarioDao

@Database(
    entities = [Usuario::class, Tarea::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun tareaDao(): TareaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

