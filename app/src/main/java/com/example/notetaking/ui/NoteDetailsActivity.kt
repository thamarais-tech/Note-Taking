package com.example.notetaking.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notetaking.utils.BaseActivity
import com.example.notetaking.data.model.NoteModel
import com.example.notetaking.data.viewmodel.NoteViewModel
import com.example.notetaking.R
import com.example.notetaking.databinding.ActivityNoteDetailsBinding
import com.example.notetaking.utils.showToast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlin.properties.Delegates

@AndroidEntryPoint
class NoteDetailsActivity : BaseActivity<NoteViewModel, ActivityNoteDetailsBinding>() {

    var id by Delegates.notNull<Int>()

    lateinit var title : String
    lateinit var description : String
    lateinit var date :  String
    lateinit var imagePath : String

    private var selectedTag: String = ""

    override fun getBinding(): ActivityNoteDetailsBinding = ActivityNoteDetailsBinding.inflate(layoutInflater)

    override fun initView() {
        ViewCompat.setOnApplyWindowInsetsListener(viewBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        getData()
        viewBinding.tvTitle.text = title
        viewBinding.tvDate.text = date
        viewBinding.tvDescription.text = description
        imagePath.let {
            viewBinding.ivGalleryImage.visibility = View.VISIBLE
            viewBinding.ivGalleryImage.setImageBitmap(BitmapFactory.decodeFile(it))

        }
        viewBinding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        viewBinding.btnEdit.setOnClickListener {
            val bundle = Bundle().apply {

                putInt("note_id", id)
                putString("note_title", title)
                putString("description", description)
                putString("note_date", date)
                putString("image_path",imagePath)
                putBoolean("update",true)
                putString("tag",selectedTag)
            }

            startActivity(Intent(this, CreateNoteActivity::class.java).apply {
                putExtras(bundle)
            })
        }
        viewBinding.btnDelete.setOnClickListener {
            val data = NoteModel(
                id = id,
                title = title,
                description = description,
                date = date,
                imagePath = imagePath
            )
            showDeleteNoteDialog(data) { viewModel.deleteNote(data)

                showToast(getString(R.string.notes_deleted_successfully))
                finish()}
        }
    }
    fun getData(){
        val bundle = intent.extras
         id = bundle?.getInt("note_id", -1) ?: -1
       title = bundle?.getString("note_title").orEmpty()
        date = bundle?.getString("note_date").orEmpty()
        imagePath = bundle?.getString("image_path").orEmpty()
        description = bundle?.getString("description").orEmpty()
        selectedTag = bundle?.getString("tag",selectedTag).orEmpty()
    }

    private fun showDeleteNoteDialog(note: NoteModel, onConfirmDelete: (NoteModel) -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete note?")
            .setMessage("Do you want to delete \"${note.title}\"?")
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Delete") { dialog, _ ->
                onConfirmDelete(note)
                dialog.dismiss()
            }
            .show()
    }
}