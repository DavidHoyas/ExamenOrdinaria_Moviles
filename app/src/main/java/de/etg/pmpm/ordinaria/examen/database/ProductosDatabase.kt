package de.etg.pmpm.ordinaria.examen.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ProductosEntity::class], version = 1, exportSchema = false)

abstract class ProductosDatabase: RoomDatabase() {
    abstract fun productosDao(): ProductosDao
}