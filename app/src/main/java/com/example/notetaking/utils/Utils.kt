package com.example.notetaking.utils

import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Locale

fun Context.showToast(msg : String){
    Toast.makeText(this,msg,Toast.LENGTH_SHORT).show()
}

fun parseNoteDateMillis(dateString: String): Long {
    return try {
        val formatter = SimpleDateFormat("E, dd MMM yyyy, hh:mm a", Locale.getDefault())
        formatter.parse(dateString)?.time ?: 0L
    } catch (_: Exception) {
        0L
    }
}