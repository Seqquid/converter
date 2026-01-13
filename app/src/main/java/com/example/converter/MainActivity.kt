package com.example.converter

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val myRecycler = findViewById<RecyclerView>(R.id.recyclerView)
        myRecycler.layoutManager = LinearLayoutManager(this)

        val cats = UnitManager.getAvailableCategories()
        val myAdapter = CategoryAdapter(this, cats)
        myRecycler.adapter = myAdapter
    }
}