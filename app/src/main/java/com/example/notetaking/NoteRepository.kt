package com.example.notetaking

import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@Singleton
class NoteRepository @Inject constructor(private val dao: NoteDao) {
    val notes: Flow<List<Note>> = dao.getAllNotes().map { list -> list.map { it.toDomain()} }
    suspend fun insetNote(noteModel: NoteModel) = dao.insertNote(noteModel)
    suspend fun updateNote(noteModel: NoteModel) = dao.upsert(noteModel)
    suspend fun delete(note: NoteModel) = dao.delete(note)
    suspend fun deleteNotes(notes: List<NoteModel>) = dao.deleteNotes(notes)
}