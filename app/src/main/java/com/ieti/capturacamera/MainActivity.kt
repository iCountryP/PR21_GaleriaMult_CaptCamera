package com.ieti.capturacamera

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val imageView = findViewById<ImageView>(R.id.imageView)
        val btnGallery = findViewById<Button>(R.id.btnGallery)
        val btnThumbnail = findViewById<Button>(R.id.btnThumbnail)
        val btnCamera = findViewById<Button>(R.id.btnCamera)

        var fotoUri = Uri.EMPTY

        // galllery
        val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            imageView.setImageURI(uri) // Handle the returned Uri
        }

        // tTHUMBNAIL
        val takePreview = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            imageView.setImageBitmap(bitmap)
        }

        // FOTO FULL-SIZE
        val takeFullPic = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                // limpiar imatge i pintar nova
                imageView.setImageDrawable(null)
                imageView.setImageURI(fotoUri)
            } else {
                // notifiquem error
                Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show()
            }
        }

        btnGallery.setOnClickListener {
            getContent.launch("image/*")
        }

        btnThumbnail.setOnClickListener {
            takePreview.launch(null)
        }

        btnCamera.setOnClickListener {
            // Assegurem que existeix la carpeta de fotos (igual que al FileProvider)
            val carpeta = File(filesDir.toString(), "fotos")
            carpeta.mkdirs()

            // preparem l'arxiu pq hi pugui escriure l'App Camera
            val file = File(filesDir.toString(), "fotos/tmpimage.jpg")
            fotoUri = FileProvider.getUriForFile(this,
                "com.ieti.capturacamera.fileprovider", file)

            // engeguem l'App Camera
            takeFullPic.launch(fotoUri)
        }
    }
}
