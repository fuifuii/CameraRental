package com.example.camerarental

import android.content.Context

data class Camera(
    val id: Int,
    val name: String,
    val category: String,
    val dailyPrice: Double,
    val description: String,
    val imageName: String,          // drawable file name, e.g. "ic_camera"
    val resolution: String,
    val sensor: String,
    val video: String,
    val autofocus: String,
    val lensCompatibility: String,
    val available: Boolean
) {
    // Converts the stored drawable name into a drawable resource id
    fun getImageResId(context: Context): Int {
        val resId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
        return if (resId != 0) resId else R.drawable.ic_camera
    }
}