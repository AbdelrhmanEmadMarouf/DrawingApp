package com.example.drawingapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drawingapp.Adapter.ColorsRecyclerViewAdapter
import com.example.drawingapp.model.Coloritem
import com.google.android.material.imageview.ShapeableImageView
import kotlin.properties.Delegates
import com.skydoves.colorpickerview.ColorPickerDialog
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import androidx.core.graphics.toColorInt
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random
import android.graphics.Color
import android.widget.ImageButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder


class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var drawingView: DrawingView
    private lateinit var brushSizeCardView : CardView
    private lateinit var ColorsCardView : CardView
    private lateinit var ColorsCardViewBackground : CardView
    private lateinit var brushSizeSeekBar : SeekBar
    private lateinit var brushSizeText : EditText
    private lateinit var colorsRecyclerView : RecyclerView
    private lateinit var colorsRecyclerViewBackground : RecyclerView
    private lateinit var colorPick : ShapeableImageView
    private lateinit var colorPick2 : ShapeableImageView

    private lateinit var settingButton : ImageButton


     private lateinit var backgroundText : TextView
     private lateinit var sizeText : TextView
     internal lateinit var penText : TextView
     internal lateinit var penColorText : TextView
     internal lateinit var eraserText : TextView
     internal lateinit var redoText : TextView
     internal lateinit var undoText : TextView
     internal lateinit var clearText : TextView
     internal lateinit var saveText : TextView
     internal lateinit var exitText : TextView

    private var backgroundSelected = false
    internal var penSelected = true
    private var sizeSelected = false
    private var penColorSelected = false
    private var eraserSelected = false
    private var redoSelected = false
    private var undoSelected = false
    private var clearSelected = false
    private var saveSelected = false
    private var exitSelected = false

    internal var saveAll = true


    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
                permissions ->
            permissions.entries.forEach {
                val permissionName =  it.key
                val isGranted =  it.value

                if(isGranted && permissionName== android.Manifest.permission.WRITE_EXTERNAL_STORAGE ){

                    CoroutineScope(Dispatchers.IO).launch {
                        val drawingLayout = findViewById<View>(R.id.drawing_layout)
                        saveImage(getBitmapFromView(drawingLayout))
                    }


                }else{
                    if(permissionName== android.Manifest.permission.WRITE_EXTERNAL_STORAGE){
                        Toast.makeText(this, "permission denied", Toast.LENGTH_SHORT).show()
                    }
                }

            }

        }


    @SuppressLint("MissingInflatedId", "InflateParams")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, true)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContentView(R.layout.activity_main)

        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )


        drawingView = findViewById(R.id.drawingView)
        toolbar = findViewById(R.id.toolbar2)
        brushSizeCardView = findViewById(R.id.BrushSizeCardView)
        ColorsCardView = findViewById(R.id.cardViewColors)
        ColorsCardViewBackground = findViewById(R.id.cardViewColors2)
        brushSizeSeekBar = findViewById(R.id.BrushSizeSeekBar)
        brushSizeText        = findViewById(R.id.brushSizeNumber)
        colorsRecyclerView = findViewById(R.id.colors_recycler_view)
        colorsRecyclerViewBackground = findViewById(R.id.colors_recycler_view2)
        colorPick = findViewById(R.id.color_picker)
        colorPick2 = findViewById(R.id.color_picker2)
        settingButton = findViewById(R.id.settingButton)


        drawingView.getMainActivity(this)




        colorsRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false)
        colorsRecyclerView.setHasFixedSize(true)

        colorsRecyclerViewBackground.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false)
        colorsRecyclerViewBackground.setHasFixedSize(true)

        getColorsRecyclerViewItems()


        brushSizeText.setText(drawingView.brushSize.toInt().toString())
        brushSizeSeekBar.progress = drawingView.brushSize.toInt()


        var brushSize : Int by Delegates.vetoable(brushSizeSeekBar.progress ){ _, _, new ->

            if(new>40){
                brushSizeText.setText("40")
                brushSizeSeekBar.progress = 40
            }else if (new<0){
                brushSizeText.setText("0")
                brushSizeSeekBar.progress = 0
            }else{
                brushSizeText.setText(new.toString())
                brushSizeSeekBar.progress = new
            }
            return@vetoable true
        }

        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayShowTitleEnabled(false)

        val imageUriString = intent.getStringExtra("uri_image")

        if (imageUriString != null) {
            val imageUri = Uri.parse(imageUriString)
            findViewById<ImageView>(R.id.gallery_image).setImageURI(imageUri)
        }

        val imageResId = intent.getIntExtra("mesatar_image", -1)

        if (imageResId != -1) {
            val imageView = findViewById<ImageView>(R.id.gallery_image)
            imageView.setImageResource(imageResId)
        }


        brushSizeText.setOnClickListener {
            brushSize = brushSizeText.text.toString().toInt()
        }
        brushSizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                val barValue = seekBar?.progress
                brushSizeText.setText(barValue.toString())
                drawingView.changeBrushSize(barValue!!.toFloat())
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val barValue = seekBar?.progress
                brushSizeText.setText(barValue.toString())
                drawingView.changeBrushSize(barValue!!.toFloat())
            }
        })
        colorPick.setOnClickListener {
            ColorPickerDialog.Builder(this)
                .setTitle("Choose Color")
                .setPreferenceName("MyColorPicker")
                .setPositiveButton(
                    "Select",
                    ColorEnvelopeListener { envelope, _ ->
                        drawingView.color = envelope.color
                        makeAllDescriptionTextsRed()
                        colseAllCardViews()
                        penText.setTextColor("#1E802B".toColorInt())
                    }
                )
                .setNegativeButton("Cancel") { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
                .attachAlphaSlideBar(true)      // optional
                .attachBrightnessSlideBar(true) // optional
                .show()
        }
        colorPick2.setOnClickListener {
            ColorPickerDialog.Builder(this)
                .setTitle("Choose Color")
                .setPreferenceName("MyColorPicker")
                .setPositiveButton(
                    "Select",
                    ColorEnvelopeListener { envelope, _ ->
                        drawingView.setBackgroundColor(envelope.color)
                        makeAllDescriptionTextsRed()
                        colseAllCardViews()
                        penText.setTextColor("#1E802B".toColorInt())
                    }
                )
                .setNegativeButton("Cancel") { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
                .attachAlphaSlideBar(true)      // optional
                .attachBrightnessSlideBar(true) // optional
                .show()
        }
        settingButton.setOnClickListener {
            if (toolbar.visibility == View.VISIBLE) {
                toolbar.visibility = View.GONE
            } else {
                toolbar.visibility = View.VISIBLE
            }
        }

}


    private fun getColorsRecyclerViewItems(){

        val colors = mutableListOf<Coloritem>(
            Coloritem(R.drawable.white_color, "#FFFFFF"),
            Coloritem ( R.drawable.purple_color, "#734FB9"),
            Coloritem  (R.drawable.magenta_color, "#FF00FF" ),
            Coloritem  (R.drawable.balck_circle, "#151515" ),
            Coloritem  (R.drawable.blue_circle,  "#203CA6"   ),
            Coloritem  (R.drawable.green_circle,  "#1E802B" ),
            Coloritem  (R.drawable.orange_circle, "#B97715" ),
            Coloritem  (R.drawable.red_circle,  "#DB2A30" ),
            Coloritem  (R.drawable.yellow_circle, "#B7C430")
        )

        colorsRecyclerView.adapter = ColorsRecyclerViewAdapter(this,colors,drawingView,ColorsCardView,1,this)
        colorsRecyclerViewBackground.adapter = ColorsRecyclerViewAdapter(this,colors,drawingView,ColorsCardViewBackground,2,this)

    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)


        val backgroundMenuItem = menu.findItem(R.id.background_Item)
        val backgroundActionView = backgroundMenuItem.actionView
        backgroundText = backgroundActionView!!.findViewById(R.id.background_text)
        backgroundActionView.setOnClickListener {
            onOptionsItemSelected(backgroundMenuItem)
        }


        val penMenuItem = menu.findItem(R.id.Pen_Item)
        val penActionView = penMenuItem.actionView
        penText = penActionView!!.findViewById(R.id.pen_text)
        penActionView.setOnClickListener {
            onOptionsItemSelected(penMenuItem)
        }

        val sizeMenuItem = menu.findItem(R.id.size_item)
        val sizeActionView = sizeMenuItem.actionView
        sizeText = sizeActionView!!.findViewById(R.id.size_text)
        sizeActionView.setOnClickListener {
            onOptionsItemSelected(sizeMenuItem)
        }


        val penColorMenuItem = menu.findItem(R.id.pen_color_Item)
        val penColorActionView = penColorMenuItem.actionView
        penColorText = penColorActionView!!.findViewById(R.id.pen_color_text)
        penColorActionView.setOnClickListener {
            onOptionsItemSelected(penColorMenuItem)
        }

        val eraserMenuItem = menu.findItem(R.id.Eraser_Item)
        val eraserActionView = eraserMenuItem.actionView
        eraserText = eraserActionView!!.findViewById(R.id.eraser_text)
        eraserActionView.setOnClickListener {
            onOptionsItemSelected(eraserMenuItem)
        }


        val redoMenuItem = menu.findItem(R.id.right_item)
        val redoActionView = redoMenuItem.actionView
        redoText = redoActionView!!.findViewById(R.id.redo_text)
        redoActionView.setOnClickListener {
            onOptionsItemSelected(redoMenuItem)
        }


        val undoMenuItem = menu.findItem(R.id.left_item)
        val undoActionView = undoMenuItem.actionView
        undoText = undoActionView!!.findViewById(R.id.undo_text)
        undoActionView.setOnClickListener {
            onOptionsItemSelected(undoMenuItem)
        }

        val clearMenuItem = menu.findItem(R.id.Clear_Item)
        val clearActionView = clearMenuItem.actionView
        clearText = clearActionView!!.findViewById(R.id.clear_text)
        clearActionView.setOnClickListener {
            onOptionsItemSelected(clearMenuItem)
        }

        val saveMenuItem = menu.findItem(R.id.save_Item)
        val saveActionView = saveMenuItem.actionView
         saveText = saveActionView!!.findViewById<TextView>(R.id.save_text)
        saveActionView.setOnClickListener {
            onOptionsItemSelected(saveMenuItem)
        }

        val exitMenuItem = menu.findItem(R.id.exit_Item)
        val exitActionView = exitMenuItem.actionView
        exitText = exitActionView!!.findViewById<TextView>(R.id.exit_text)
        exitActionView.setOnClickListener {
            onOptionsItemSelected(exitMenuItem)
        }



        return true
    }



    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.pen_color_Item->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (penColorSelected) {
                    penColorText.setTextColor("#F30909".toColorInt())
                    penColorSelected = false
                } else {
                    penColorText.setTextColor("#1E802B".toColorInt())
                    ColorsCardView.visibility = View.VISIBLE
                    penColorSelected = true
                }


                drawingView.invalidate()
                return true
            }
            R.id.background_Item ->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if(backgroundSelected){
                    backgroundText.setTextColor("#F30909".toColorInt())
                    backgroundSelected = false
                }else{
                    backgroundText.setTextColor("#1E802B".toColorInt())
                    ColorsCardViewBackground.visibility = View.VISIBLE
                    backgroundSelected = true
                }

                return true
            }
            R.id.size_item->{
                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (sizeSelected) {
                    sizeText.setTextColor("#F30909".toColorInt())
                    penSelected = false
                } else {
                    sizeText.setTextColor("#1E802B".toColorInt())
                    brushSizeCardView.visibility = View.VISIBLE
                    sizeSelected = true
                }


                drawingView.invalidate()
                return true
            }
            R.id.left_item->{


                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (undoSelected) {
                    undoText.setTextColor("#F30909".toColorInt())
                    undoSelected = false
                } else {
                    undoText.setTextColor("#1E802B".toColorInt())
                    undoSelected = true
                }

                drawingView.undo()
                drawingView.invalidate()
                return true

            }
            R.id.right_item->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (redoSelected) {
                    redoText.setTextColor("#F30909".toColorInt())
                    redoSelected = false
                } else {
                    redoText.setTextColor("#1E802B".toColorInt())
                    redoSelected = true
                }

                drawingView.redo()
                drawingView.invalidate()

                return true
            }
            R.id.Eraser_Item->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()
                drawingView.showEraserCircle = !drawingView.showEraserCircle

                if (eraserSelected) {
                    eraserText.setTextColor("#F30909".toColorInt())
                    eraserSelected = false
                } else {
                    eraserText.setTextColor("#1E802B".toColorInt())
                    eraserSelected = true
                }


                drawingView.invalidate()
                return true
            }
            R.id.Pen_Item -> {
                colseAllCardViews()
                makeAllDescriptionTextsRed()
                if (penSelected) {
                    penText.setTextColor("#F30909".toColorInt())
                    penSelected = false
                } else {
                    penText.setTextColor("#1E802B".toColorInt())
                    penSelected = true
                }


                drawingView.invalidate()
                return true
            }
            R.id.Clear_Item ->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (clearSelected) {
                    clearText.setTextColor("#F30909".toColorInt())
                    clearSelected = false
                } else {
                    clearText.setTextColor("#1E802B".toColorInt())
                    clearSelected = true
                }

                drawingView.clearAll()
                drawingView.invalidate()
                return true

            }
            R.id.save_Item->{

                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (saveSelected) {
                    saveText.setTextColor("#F30909".toColorInt())
                    saveSelected = false
                } else {
                    settingButton.visibility = View.GONE
                    saveText.setTextColor("#1E802B".toColorInt())
                    saveSelected = true
                    if(ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED){
                        requestStoragePermission()
                    }else{
                        val layout = findViewById<ConstraintLayout>(R.id.drawing_layout)
                        val bitmap = getBitmapFromView(layout)

                        CoroutineScope(Dispatchers.IO).launch{
                            saveImage(bitmap)
                            saveAll = true
                        }

                    }
                    settingButton.visibility = View.VISIBLE
                }
                drawingView.invalidate()
                return true


            }
            R.id.exit_Item->{
                colseAllCardViews()
                makeAllDescriptionTextsRed()

                if (exitSelected) {
                    exitText.setTextColor("#F30909".toColorInt())
                    exitSelected = false
                } else {
                    exitText.setTextColor("#1E802B".toColorInt())
                    exitSelected = true

                    if(saveAll){
                        returnToLogin()
                    }else{
                        showSavingMessageDialog()
                    }

                }

                drawingView.invalidate()

                return true
            }
            else -> return false
        }
    }

    internal fun colseAllCardViews(){
        ColorsCardView.visibility = View.GONE
        ColorsCardViewBackground.visibility = View.GONE
        brushSizeCardView.visibility = View.GONE

        drawingView.invalidate()
        drawingView.showEraserCircle = false
        hideKeyboard(brushSizeText)
    }

    internal fun makeAllDescriptionTextsRed(){
        backgroundText.setTextColor("#F30909".toColorInt())
        penText.setTextColor("#F30909".toColorInt())
        sizeText.setTextColor("#F30909".toColorInt())
        penColorText.setTextColor("#F30909".toColorInt())
        eraserText.setTextColor("#F30909".toColorInt())
        redoText.setTextColor("#F30909".toColorInt())
        undoText.setTextColor("#F30909".toColorInt())
        clearText.setTextColor("#F30909".toColorInt())
        saveText.setTextColor("#F30909".toColorInt())
        exitText.setTextColor("#F30909".toColorInt())


        backgroundSelected = false
        penSelected = false
        sizeSelected = false
        penColorSelected = false
        eraserSelected = false
        redoSelected = false
        undoSelected = false
        clearSelected = false
        saveSelected = false
        exitSelected = false
    }
    private  fun hideKeyboard(editText: EditText) {
        val imm = editText.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(editText.windowToken, 0)
    }

    private fun getBitmapFromView(view : View) : Bitmap {

        val bitmap = Bitmap.createBitmap(view.width,view.height,
            Bitmap.Config.ARGB_8888)

        val canvas = Canvas(bitmap)


        if (view.background != null) {
            view.background.draw(canvas)
        } else {
            canvas.drawColor(Color.WHITE)
        }

        view.draw(canvas)



        return bitmap

    }

    private suspend  fun  saveImage(bitmap : Bitmap){
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
        val myDir = File("$root/saved_images")
        myDir.mkdir()

        var n = Random.nextInt(1000)
        var outPutFile = File(myDir,"Images-$n.jpg")
        if(outPutFile.exists()){
            outPutFile.delete()
        }else{
            try{
                val out = FileOutputStream(outPutFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG,90,out)
                out.flush()
                out.close()
            }catch (e : Exception){
                e.stackTrace
            }
        }

        withContext(Dispatchers.Main){
            Toast.makeText(this@MainActivity, "${outPutFile.absolutePath} saved!!", Toast.LENGTH_SHORT).show()
        }

    }

    private fun requestStoragePermission(){
        if(ActivityCompat.shouldShowRequestPermissionRationale(this,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE)){
            showRationalDialog()
        }else {
            requestPermission.launch(
                arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            )
        }
    }


    private fun showRationalDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Storage permission")
            .setMessage("We need this permission in order to access the internal storage")
            .setPositiveButton("YES") { dialog, _ ->
                requestPermission.launch(
                    arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                )
                dialog.dismiss()
            }
        builder.create().show()
    }

    private fun showSavingMessageDialog() {
        val builder = MaterialAlertDialogBuilder(this, R.style.MyAlertDialogStyle)
        builder.setTitle("Save Drawing")
            .setMessage("Do you want to save your work before exit?")
            .setPositiveButton("Save") { dialog, _ ->

                settingButton.visibility = View.GONE

                val layout = findViewById<ConstraintLayout>(R.id.drawing_layout)
                val bitmap = getBitmapFromView(layout)

                CoroutineScope(Dispatchers.IO).launch {
                    saveImage(bitmap)
                    saveAll = true
                }

                returnToLogin()
                dialog.dismiss()
                settingButton.visibility = View.VISIBLE
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                returnToLogin()
                dialog.dismiss()
            }
            .show()
    }


    private fun  returnToLogin(){
        val intent = Intent(this@MainActivity, LoginActivity::class.java)
        startActivity(intent)
    }


}
