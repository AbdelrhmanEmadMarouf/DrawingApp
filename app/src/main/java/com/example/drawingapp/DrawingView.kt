package com.example.drawingapp

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.toColorInt
import kotlin.math.hypot

class DrawingView (context : Context , attrs : AttributeSet  ) : View(context,attrs)  {

    // drawing Path
    private lateinit var drawPath : FingerPath

    private lateinit var  mainActivity: MainActivity

    // defines what to draw -> ex : line
    private lateinit var canvasPaint : Paint

    // defines how to draw  -> ex : make the line red
    private lateinit var drawPaint : Paint


    internal var color = Color.BLACK
    internal var brushSize = 0.toFloat()

    private lateinit var canvas : Canvas
    private lateinit var canvasBitmap : Bitmap

    private  val paths = mutableListOf<FingerPath>()
    private  val redoPath = mutableListOf<FingerPath>()
    private  val clearPath = mutableListOf<FingerPath>()


    internal var showEraserCircle = false
    private var eraserX = 500f
    private var eraserY = 500f
    private val eraserPaint = Paint().apply {
        color = Color.GRAY
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val eraserRadius = 30f


    private val xpoints = mutableListOf<Float>()
    private val ypoints = mutableListOf<Float>()



    init {
        setUpDrawing()
    }


    private fun setUpDrawing(){

        brushSize = 20.toFloat()

        drawPath    = FingerPath(color,brushSize)
        canvasPaint = Paint()


        drawPaint   = Paint()
        drawPaint.color = color

        // .style is responses to specify how the drawable will be
        // .style.STORKE          : only the border
        // .style.FILL            : only fill the drawable
        // .style.Fill and STOEKE : do both in the same
        drawPaint.style = Paint.Style.STROKE


        // stroke join is responses to the shape of an angel between two lines
        // rounded : the angel in round shape
        // MITER   : the angel will be sharp corner ( حادة )
        drawPaint.strokeJoin = Paint.Join.ROUND

        // .strokeCap is responsible for how the line endings (caps) look
        // Paint.Cap.BUTT    → flat edge (default)
        // Paint.Cap.ROUND   → rounded edge
        // Paint.Cap.SQUARE  → square edge (extends a bit beyond the line)
        drawPaint.strokeCap = Paint.Cap.ROUND

        // Dithering helps to smooth color transitions (avoid banding)
        // Useful when drawing gradients or converting high-quality colors to lower-quality displays
        canvasPaint = Paint(Paint.DITHER_FLAG)

    }

    // A method from View in Android that is called automatically when the View's size changes for the first time.
    // This is the right place to create the Bitmap that we'll draw on, so we know the canvas size (w: width, h: height).
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

         //creates an empty Bitmap you can draw on.
        // Why ARGB_8888?
       // Because it supports transparency + highest color quality (32-bit)
        canvasBitmap = Bitmap.createBitmap(w,h, Bitmap.Config.ARGB_8888)

        // The Canvas takes the bitmap (canvasBitmap) as its drawing surface
        // Any drawing operations (lines, shapes, paths) will be rendered on this bitmap
        canvas = Canvas(canvasBitmap)


    }

    // Called automatically by Android when the View needs to be drawn or redrawn.
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)


        if(showEraserCircle){
            canvas.drawCircle(eraserX, eraserY, eraserRadius, eraserPaint)
        }

        // 🔹 Draw the Bitmap onto the View's Canvas using a Paint object
        // canvasBitmap → the Bitmap we created to act as the drawing surface
        // // 0f, 0f → the x and y coordinates on the View's canvas where the top-left corner of canvasBitmap will be placed
        // drawPaint → Paint object that defines color, stroke, style, etc.
        // Any drawing already done on canvasBitmap will now appear on the screen
        canvas.drawBitmap(canvasBitmap,0f,0f,drawPaint)

        if(!drawPath.path.isEmpty()){
            drawPaint.strokeWidth = drawPath.brushThickness
            drawPaint.color       = drawPath.color
            canvas.drawPath(drawPath.path,drawPaint) // draw the path on canvas
        }

        paths.forEach {
            drawPaint.strokeWidth = it.brushThickness
            drawPaint.color       = it.color
            canvas.drawPath(it.path,drawPaint)
        }


    }

    // this function the system will call it when the user touch the screen
    override fun onTouchEvent(event: MotionEvent?): Boolean {

        val touchX = event?.x
        val touchY = event?.y

        when(event?.action){
            // This event occurs when the user touches the screen for the first time (presses down).
            MotionEvent.ACTION_DOWN ->{




                mainActivity.saveAll = false


                drawPath.color = color
                drawPath.brushThickness = brushSize.toFloat()
                // Note : the color and brushSize is perviously declared from the setting


                // Clears all the previous lines in the Path
                // After this, the Path is empty and ready for a new line to be drawn
                drawPath.path.reset()

                // Moves the "starting point" of the path to the touched coordinates (x, y)
                // It does NOT draw anything, it just positions the "pen" at that spot
                drawPath.path.moveTo(touchX!!,touchY!!)


                if(!showEraserCircle){
                    mainActivity.makeAllDescriptionTextsRed()
                    mainActivity.colseAllCardViews()
                    mainActivity.penText.setTextColor("#1E802B".toColorInt())
                    mainActivity.penSelected = true
                    xpoints.add(touchX)
                    ypoints.add(touchY)
                    drawPath.path.lineTo(touchX!!,touchY!!)
                }


            }




            // this event is fired when the user move his finger on the screen
            // and it is continually fired while the user move his finger on the screen
            MotionEvent.ACTION_MOVE->{
                // Draws a straight line from the last point (previous touch position)
                // to the new coordinates (touchX, touchY)


                if (showEraserCircle) {
                    eraserX = touchX!!
                    eraserY = touchY!!

                    eraserChecking(eraserX,eraserY)


                }else{
                    drawPath.path.lineTo(touchX!!,touchY!!)
                    xpoints.add(touchX!!)
                    ypoints.add(touchY!!)


                }



            }
            //this event will fired when the user pick up his finger from the screen
            MotionEvent.ACTION_UP->{

                if (!showEraserCircle) {
                    drawPath.xPoints = xpoints.toMutableList()
                    drawPath.yPoints = ypoints.toMutableList()
                    paths.add(drawPath)

                    xpoints.clear()
                    ypoints.clear()

                    // Create a new FingerPath to be ready for the next stroke
                    drawPath = FingerPath(color,brushSize)
                    drawPath = FingerPath(color, brushSize)
                }

            }
            else -> return false
        }


        // Tells Android that the View needs to be redrawn
        // It will call onDraw() again automatically
        // Useful after updating the path or making changes so they appear on the screen
        invalidate()
        return true
    }


    internal fun changeBrushSize(newSize : Float){
        this.brushSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,newSize,resources.displayMetrics
        )

        drawPaint.strokeWidth = brushSize
    }

    // FingerPath is the line and any drawing that you do with your finger or pen
    // every drawing path consists from two main component : Color and Thickness
    internal inner class FingerPath(var color : Int, var brushThickness : Float){
        val path = Path()
        var xPoints =  mutableListOf<Float>()
        var yPoints =  mutableListOf<Float>()
    }


    private fun eraserChecking(x: Float, y: Float) {

        outer@
        for(indx in paths.indices){

            for(i in paths[indx].xPoints.indices) {

                val dis = hypot((x-paths[indx].xPoints[i]).toDouble(),( y-paths[indx].yPoints[i]).toDouble())
                if(dis<=eraserRadius) {
                    paths.removeAt(indx)
                    break@outer
                }
            }
}
            invalidate()

    }


    fun undo(){
        if(paths.isNotEmpty()){
            redoPath.add(paths[paths.size-1])
            paths.removeAt(paths.size-1)
            invalidate()
        }

        while(clearPath.isNotEmpty()){
            paths.add(clearPath[clearPath.size-1])
            clearPath.removeAt(clearPath.size-1)

        }
        invalidate()

     }
    fun redo(){
             if(redoPath.isNotEmpty()){
                 paths.add(redoPath[redoPath.size-1])
                 redoPath.removeAt(redoPath.size-1)
                 invalidate()
             }
         }

    fun clearAll(){

        paths.forEach {
            clearPath.add(it)
        }
        paths.clear()
        invalidate()
    }

    fun getMainActivity(mainActivity: MainActivity){
        this.mainActivity = mainActivity
    }

    private fun eraseLine(indx : Int){
        paths.removeAt(indx)
        invalidate()
    }






}
