package de.etg.pmpm.ordinaria.examen

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import de.etg.pmpm.ordinaria.examen.database.ProductosDatabase
import de.etg.pmpm.ordinaria.examen.database.ProductosEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductosNuevos : AppCompatActivity() {

    private val database: ProductosDatabase by lazy {
        Room.databaseBuilder(applicationContext, ProductosDatabase::class.java, "productos_database").build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_productos_nuevos)

        val etNombre = findViewById<EditText>(R.id.tvNombreProducto)
        val etDescripcion = findViewById<EditText>(R.id.tvDescripcionProducto)
        val btnInsertar = findViewById<Button>(R.id.tvInsertar)

        btnInsertar.setOnClickListener {
            val nombre = etNombre.text.toString()
            val descripcion = etDescripcion.text.toString()

            if (nombre.isNotEmpty() && descripcion.isNotEmpty()) {
                insertarProducto(nombre, descripcion)
            } else {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun insertarProducto(nombre: String, descripcion: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val nuevoProducto = ProductosEntity(name = nombre, data = descripcion)
            database.productosDao().insertAll(listOf(nuevoProducto))

            withContext(Dispatchers.Main) {
                Toast.makeText(this@ProductosNuevos, "Producto insertado", Toast.LENGTH_SHORT).show()
                finish() // Volver atrás
            }
        }
    }
}
