package com.example.drawingapp.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.drawingapp.DrawingView
import com.example.drawingapp.LoginActivity
import com.example.drawingapp.MainActivity
import com.example.drawingapp.R
import com.example.drawingapp.model.Coloritem
import com.google.android.material.imageview.ShapeableImageView

class TempleteRecyclerViewAdapter(val context : Context, val paperList : MutableList<Int> , val loginActivity: LoginActivity) : RecyclerView.Adapter<TempleteRecyclerViewAdapter.HolderClass>(){

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HolderClass {

        val view = LayoutInflater.from(parent.context).inflate(R.layout.templere_recyclerview_row,parent,false)
        return HolderClass(view)
    }

    override fun onBindViewHolder(
        holder: HolderClass,
        position: Int
    ) {

        val currentItem = paperList[position]
        holder.paperImage.setImageResource(currentItem)
        holder.paperImage.setOnClickListener {
            val intent = Intent( context, MainActivity::class.java)
            intent.putExtra("mesatar_image",currentItem)
            context.startActivity(intent)
            loginActivity.recyclerViewLayout.visibility = View.GONE
        }



    }


    override fun getItemCount(): Int {
        return paperList.size
    }


    inner class HolderClass(view : View) : RecyclerView.ViewHolder(view) {
        val paperImage : ShapeableImageView = view.findViewById(R.id.paper_image)

    }

}