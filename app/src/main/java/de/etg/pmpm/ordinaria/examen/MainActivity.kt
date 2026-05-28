package de.etg.pmpm.ordinaria.examen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import de.etg.pmpm.ordinaria.examen.data.ProductosAPIService
import de.etg.pmpm.ordinaria.examen.database.ProductosDatabase
import de.etg.pmpm.ordinaria.examen.database.ProductosEntity
import de.etg.pmpm.ordinaria.examen.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var productosAdapter: ProductosAdapter

    companion object {
        const val BASE_URL = "https://api.restful-api.dev/"
        const val DATABASE_NAME= "productos_database"
        const val MESSAGE = "Has pulsado"
    }

    private val database: ProductosDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            ProductosDatabase::class.java,
            DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupRecyclerView()
        cargarDatosIniciales()
        val tvMenu = findViewById<Button>(R.id.tvMenu)

        tvMenu.setOnClickListener {
            val intent = Intent(this, GestorProductos::class.java)
            startActivity(intent)
        }

        comprobarDatos()
    }

    private fun setupRecyclerView() {
        productosAdapter = ProductosAdapter(emptyList())
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = productosAdapter
    }

    private fun getRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private fun cargarDatosIniciales() {
        lifecycleScope.launch(Dispatchers.IO) {
            val productos = database.productosDao().getAll()
            withContext(Dispatchers.Main) {
                if(productos.isEmpty()) {
                    Log.d("MainActivity", "Cargando desde el REST...")
                    comprobarDatos()
                } else {
                    productosAdapter.actualizarProductos(productos)
                }
            }
        }
    }

    private fun comprobarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            val productosBD = database.productosDao().getAll()
            if(productosBD.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Log.d("MainActivity", " No hay datos. Cargando desde el REST...")
                }
                insertarDatos()
            } else {
                withContext(Dispatchers.Main) {
                    Log.d("MainActivity", "Cargando datos desde la BD...")
                    productosAdapter.actualizarProductos(productosBD)
                }
            }
        }
    }

    private fun insertarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api= getRetrofit().create(ProductosAPIService::class.java)
                val response = api.getProductos()

                if(response.isSuccessful) {
                    val productosAPI = response.body() ?: emptyList()
                    val productosParaBD = productosAPI.map { p ->
                        ProductosEntity(
                            id = 0,
                            name = p.name ?: "nombre",
                            data = p.data ?: "data"
                        )
                    }
                    database.productosDao().insertAll(productosParaBD)
                    val productosBD = database.productosDao().getAll()

                    withContext(Dispatchers.Main) {
                        Log.d("MainActivity", "Datos guardados correctamente: ${productosBD.size} productos")
                        productosAdapter.actualizarProductos(productosBD)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Log.d("MainActivity", "Error API : ${response.code()}")
                    }
                }
            } catch (e : Exception) {
                withContext(Dispatchers.Main) {
                    Log.d("MainActivity", "Error : ${e.message}")
                }
                insertarDatosDePruebaLocal()
            }
        }
    }

    private suspend fun insertarDatosDePruebaLocal() {
        val listaMock = listOf(
            ProductosEntity(id = 1, name = "Google Pixel 6 Pro", data = "Cloudy White and 128GB"),
            ProductosEntity(id = 2, name = "Apple iPhone 12 Mini, 256GB, Blue", data = "null"),
        )

        database.productosDao().insertAll(listaMock)
        val productosBD = database.productosDao().getAll()
        withContext(Dispatchers.Main) {
            Log.d("MainActivity", "Mostrando datos del Array de prueba")
            productosAdapter.actualizarProductos(productosBD)
        }
    }
}