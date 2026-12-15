package com.example.notetaking

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable


@Entity(tableName = "Notes")
data class NoteModel (

    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title:String,
    val description : String,
    val date : String,
    val tag: String = "",
    val imagePath : String,
)

fun NoteModel.toDomain() = Note(
    id = id,title = title,description = description,imagePath = imagePath, date = date,tag = tag
)

fun Note.toEntity() = NoteModel(id = id, title = title,description = description,imagePath = imagePath, date = date, tag = tag
)