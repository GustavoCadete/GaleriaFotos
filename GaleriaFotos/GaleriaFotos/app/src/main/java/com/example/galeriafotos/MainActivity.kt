package com.example.galeriafotos

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var rvGaleria: RecyclerView
    private val listaFotos = mutableListOf<Uri>()

    private val permissaoNecessaria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    private val solicitarPermissaoLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        if (concedida) {
            carregarFotos()
        } else {
            Toast.makeText(this, "Permissão negada para acessar as fotos.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvGaleria = findViewById(R.id.rvGaleria)
        rvGaleria.layoutManager = GridLayoutManager(this, 3)

        verificarPermissao()
    }

    private fun verificarPermissao() {
        when {
            ContextCompat.checkSelfPermission(this, permissaoNecessaria) == PackageManager.PERMISSION_GRANTED -> {
                carregarFotos()
            }
            else -> {
                solicitarPermissaoLauncher.launch(permissaoNecessaria)
            }
        }
    }

    private fun carregarFotos() {
        val colecao = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projecao = arrayOf(MediaStore.Images.Media._ID)
        val ordemOrdenacao = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        contentResolver.query(colecao, projecao, null, null, ordemOrdenacao)?.use { cursor ->
            val idColuna = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)

            listaFotos.clear() // Limpeza preventiva de fluxo
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColuna)
                val uriConteudo = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                listaFotos.add(uriConteudo)
            }
        }
        rvGaleria.adapter = ImageAdapter(listaFotos)
    }
}