package com.example.notetaking.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.notetaking.data.model.NoteModel
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Insert
    suspend fun insertNote(vararg notes: NoteModel)




    @Transaction
    @Query("SELECT * FROM notes ORDER BY rowid")
    abstract fun getAllNotes(): Flow<List<NoteModel>>

    @Query("SELECT COUNT(id) FROM notes")
    suspend fun getCount(): Int

    @Delete
    suspend fun delete(note: NoteModel)

    @Delete
    suspend fun deleteNotes(notes: List<NoteModel>)

    @Upsert
    suspend fun upsert(note: NoteModel)


}