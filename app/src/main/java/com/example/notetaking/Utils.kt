package com.example.notetaking

import android.content.Context
import android.widget.Toast

fun Context.showToast(msg : String){
    Toast.makeText(this,msg,Toast.LENGTH_SHORT).show()
}

fun parseNoteDateMillis(dateString: String): Long {
    return try {
        val formatter = java.text.SimpleDateFormat("E, dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        formatter.parse(dateString)?.time ?: 0L
    } catch (_: Exception) {
        0L
    }
}