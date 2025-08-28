package com.example.drawingapp.Adapter


import com.example.drawingapp.R
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.cardview.widget.CardView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.example.drawingapp.DrawingView
import com.example.drawingapp.MainActivity
import com.example.drawingapp.model.Coloritem

class ColorsRecyclerViewAdapter (val context : Context, val colorsList : MutableList<Coloritem>, val drawingView: DrawingView , val cardView : CardView , val itemNum : Int , val mainActivity : MainActivity) : RecyclerView.Adapter<ColorsRecyclerViewAdapter.HolderClass>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HolderClass {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.color_recyclerview_row,parent,false)
        return HolderClass(view)
    }

    override fun onBindViewHolder(holder: HolderClass, position: Int) {

        val currentItem = colorsList[position]
        holder.imageButton.setImageResource(currentItem.color)


        holder.imageButton.setOnClickListener {

            if(itemNum==1){
                drawingView.color = Color.parseColor(currentItem.hexCode)
            }else if(itemNum ==2){
                drawingView.setBackgroundColor(Color.parseColor(currentItem.hexCode))
            }

            mainActivity.colseAllCardViews()
            mainActivity.makeAllDescriptionTextsRed()
            mainActivity.penText.setTextColor("#1E802B".toColorInt())
            mainActivity.penSelected = true
        }



    }

    override fun getItemCount(): Int {
        return colorsList.size
    }


    inner class HolderClass(view : View) : RecyclerView.ViewHolder(view) {
        val imageButton : ImageButton = view.findViewById(R.id.color_circle)

    }


}