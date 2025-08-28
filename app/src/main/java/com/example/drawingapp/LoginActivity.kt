package com.example.drawingapp

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import android.Manifest
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.registerForActivityResult
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drawingapp.Adapter.ColorsRecyclerViewAdapter
import com.example.drawingapp.Adapter.TempleteRecyclerViewAdapter

class LoginActivity : AppCompatActivity() {


    private lateinit var newProjectButton: Button
    private lateinit var openImageButton: Button
    private lateinit var templeteButton: Button

    private lateinit var papersRecyclerView : RecyclerView

    internal lateinit var recyclerViewLayout : LinearLayout



    private val  openGalleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
        result ->
        findViewById<ImageView>(R.id.gallery_image)
            val imageUri = result.data?.data
            val intent = Intent(this@LoginActivity , MainActivity::class.java)
            intent.putExtra("uri_image",imageUri.toString())
            startActivity(intent)

    }


    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
            permissions ->
            permissions.entries.forEach {
                val permissionName =  it.key
                val isGranted =  it.value

                if(isGranted && permissionName== android.Manifest.permission.READ_EXTERNAL_STORAGE ){

                    val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    openGalleryLauncher.launch(pickIntent)

                }else{
                    if(permissionName== android.Manifest.permission.READ_EXTERNAL_STORAGE){
                    Toast.makeText(this, "permission denied", Toast.LENGTH_SHORT).show()
                    }
                }

            }

        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, true)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )

        setContentView(R.layout.activity_login)

        newProjectButton = findViewById(R.id.newProject)
        openImageButton = findViewById(R.id.LoadImage)
        templeteButton = findViewById(R.id.Templete)
        papersRecyclerView = findViewById(R.id.Templete_Recycler_View)
        recyclerViewLayout = findViewById(R.id.RecyclerView_papers_layout)
        val  newProjectIntent = Intent(this@LoginActivity, MainActivity::class.java)


        newProjectButton.setOnClickListener {
            startActivity(newProjectIntent)
        }

        openImageButton.setOnClickListener {
            if(ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestStoragePermission()
            } else {
                val pickInent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                openGalleryLauncher.launch(pickInent)
            }
        }

        templeteButton.setOnClickListener {
            recyclerViewLayout.visibility = View.VISIBLE
        }

        papersRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false)
        papersRecyclerView.setHasFixedSize(true)

        getTempleteRecyclerViewItem()
    }


    private fun getTempleteRecyclerViewItem(){
        val papers = mutableListOf(
            R.drawable.paper_mesatara,
            R.drawable.rsm_byany,
            R.drawable.rb3_milli,
            R.drawable.english_paper_
        )

        papersRecyclerView.adapter = TempleteRecyclerViewAdapter(this,papers,this)

    }

    private fun requestStoragePermission(){
        if(ActivityCompat.shouldShowRequestPermissionRationale(this,
                android.Manifest.permission.READ_EXTERNAL_STORAGE)){
                showRationalDialog()
        }else {
            requestPermission.launch(
                arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            )
        }
    }

    private fun showRationalDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Storage permission")
            .setMessage("We need this permission in order to access the internal storage")
            .setPositiveButton("YES") { dialog, _ ->


                requestPermission.launch(
                    arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                )
                dialog.dismiss()
            }
        builder.create().show()
    }

}
