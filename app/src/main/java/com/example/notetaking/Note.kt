package com.example.notetaking

import android.os.Parcelable

data class Note (

    val id: Int,

    val title: String ,

    val description: String,


    val date: String ,


    val imagePath : String,

    val tag: String = "",

    var isSelected : Boolean = false,

    var isViewVisible : Boolean = false
)