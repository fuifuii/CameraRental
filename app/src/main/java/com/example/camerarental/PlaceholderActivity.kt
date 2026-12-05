package com.example.camerarental

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Stands in for screens built in later steps. It just shows what it received.
class PlaceholderActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Screen"
        val info = StringBuilder("Coming in a later step.\n")
        intent.getStringExtra(Constants.EXTRA_CATEGORY)?.let { info.append("\nCategory filter: $it") }
        intent.getStringExtra(Constants.EXTRA_SEARCH)?.let { info.append("\nSearch text: $it") }
        if (intent.hasExtra(Constants.EXTRA_CAMERA_ID)) {
            info.append("\nCamera ID: ${intent.getIntExtra(Constants.EXTRA_CAMERA_ID, -1)}")
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 200, 48, 48)

        val tvTitle = TextView(this)
        tvTitle.text = title
        tvTitle.textSize = 24f
        layout.addView(tvTitle)

        val tvInfo = TextView(this)
        tvInfo.text = info.toString()
        tvInfo.textSize = 16f
        layout.addView(tvInfo)

        val btnBack = Button(this)
        btnBack.text = "BACK"
        btnBack.setOnClickListener { finish() }
        layout.addView(btnBack)

        setContentView(layout)
    }

    companion object {
        const val EXTRA_TITLE = "placeholder_title"
    }
}