package com.example.notetaking.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.notetaking.data.model.NoteModel

@Database(entities = [NoteModel::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}