package com.example.notetaking.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.notetaking.utils.BaseActivity
import com.example.notetaking.data.model.NoteModel
import com.example.notetaking.data.viewmodel.NoteViewModel
import com.example.notetaking.R
import com.example.notetaking.databinding.ActivityCreateNoteBinding
import com.example.notetaking.utils.showToast
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.properties.Delegates
import kotlin.toString

@AndroidEntryPoint
class CreateNoteActivity : BaseActivity<NoteViewModel, ActivityCreateNoteBinding>() {
    val RESULT_LOAD_IMAGE = 100


    var id by Delegates.notNull<Int>()

    lateinit var title : String
    lateinit var description : String

    lateinit var imagePath : String

    var isUpdate = false

    private val defaultTags = listOf(
        "Morning",
        "Evening",
        "Night",
        "Plan",
        "Study",
        "Personal",
        "Work"
    )

    private var selectedTag: String = ""

    private fun initChipGroup() {
        val chipGroup = viewBinding.chipGroupTags
        chipGroup.removeAllViews()

        defaultTags.forEach { tagName ->
            val chip = Chip(this).apply {
                text = tagName
                isCheckable = true
                isChecked = tagName == selectedTag
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedChipId = checkedIds.firstOrNull()
            selectedTag = if (checkedChipId != null) {
                group.findViewById<Chip>(checkedChipId)?.text?.toString().orEmpty()
            } else {
                ""
            }
        }
    }

    override fun getBinding(): ActivityCreateNoteBinding = ActivityCreateNoteBinding.inflate(layoutInflater)

    override fun initView() {
        ViewCompat.setOnApplyWindowInsetsListener(viewBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initListeners()
    }

    fun reqPermission() {

        val permission =
            if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)) Manifest.permission.READ_MEDIA_IMAGES
            else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(
                this,
                permission,
            ) == PackageManager.PERMISSION_DENIED
        ) {
            // if permission is not granted then we are requesting for the permissions on below line.
            ActivityCompat.requestPermissions(
                this,
                arrayOf(permission),
                100
            )
        } else {
            openGallery()
        }
    }
    fun openGallery() {
        val i = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(i, RESULT_LOAD_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)


        if (requestCode == RESULT_LOAD_IMAGE && resultCode == RESULT_OK) {
            data?.let {
                var selectedImage: Uri = data.data!!
                val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                val cursor = contentResolver.query(selectedImage, filePathColumn, null, null, null)
                cursor!!.moveToFirst()
                val columnIndex = cursor!!.getColumnIndex(filePathColumn[0])
                val picturePath = cursor!!.getString(columnIndex)
                cursor!!.close()
                imagePath = picturePath
                //   imageBitmap =
                viewBinding.ivGalleryImage.setImageBitmap(BitmapFactory.decodeFile(picturePath))
            }


        }
    }
    fun initListeners() {
        getData()
        initChipGroup()
        if(isUpdate){
            viewBinding.tvTitle.text = "Edit Note"
            viewBinding.etTitle.setText(title?:"")
            viewBinding.etDescription.setText(description?:"")

            if(imagePath.isNotEmpty())
                Glide.with(this).load(imagePath).into(viewBinding.ivGalleryImage)
            viewBinding.btnAddNotes.setText("Update")

            setupTagChips(selectedTag)

        }


        viewBinding.btnAddNotes.setOnClickListener {
            if (validate()) {
                if(isUpdate){
                    val data = NoteModel(
                        id = id,
                        title = viewBinding.etTitle.text.toString(),
                        description = viewBinding.etDescription.text.toString(),
                        date = getDate(),
                        imagePath = imagePath,
                        tag = selectedTag
                    )
                    viewModel.updateNote(data)
                    showToast(getString(R.string.notes_updated_successfully))
                    startActivity(Intent(this, MainActivity::class.java))

                }else{
                    val data = NoteModel(
                        title = viewBinding.etTitle.text.toString(),
                        description = viewBinding.etDescription.text.toString(),
                        date = getDate(),
                        imagePath = imagePath,
                        tag = selectedTag
                    )
                    viewModel.addNote(data)
                    showToast(getString(R.string.notes_added_successfully))
                    finish()
                }

            }
        }


        viewBinding.ivGalleryImage.setOnClickListener {
            reqPermission()
        }
        viewBinding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }


    fun validate(): Boolean {
        if (viewBinding.etTitle.text.toString().isBlank()) {
            showToast(getString(R.string.please_enter_title))
            return false
        } else if (viewBinding.etDescription.text.toString().isBlank()) {
            showToast(getString(R.string.please_enter_description))
            return false
        } else if (selectedTag.isBlank() || selectedTag=="") {
            showToast(getString(R.string.please_select_tag))
            return false
        }
        return true
    }

    fun getDate(): String {
        val dateFormat: DateFormat = SimpleDateFormat("E, dd MMM yyyy, hh:mm a")
        val date = Date()
        return dateFormat.format(date)
    }
    fun getData(){
        val bundle = intent.extras
        id = bundle?.getInt("note_id", -1) ?: -1
        title = bundle?.getString("note_title").orEmpty()
        imagePath = bundle?.getString("image_path").orEmpty()
        description = bundle?.getString("description").orEmpty()
        isUpdate = bundle?.getBoolean("update")?: false
        selectedTag = bundle?.getString("tag").orEmpty()
    }

    private fun setupTagChips(initialTag: String) {
        val chipGroup = viewBinding.chipGroupTags

        // Clear previous listener while rebuilding chips
        chipGroup.setOnCheckedStateChangeListener(null)
        chipGroup.removeAllViews()

        var checkedChip: Chip? = null

        defaultTags.forEach { tagName ->
            val chip = Chip(this).apply {
                text = tagName
                isCheckable = true
                isChecked = tagName.equals(initialTag, ignoreCase = true)
            }
            if (chip.isChecked) {
                checkedChip = chip
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedChipId = checkedIds.firstOrNull()
            selectedTag = if (checkedChipId != null) {
                group.findViewById<Chip>(checkedChipId)?.text?.toString().orEmpty()
            } else {
                ""
            }
        }

        // Optional: scroll the selected chip into view inside HorizontalScrollView
        checkedChip?.post {
            val parentScroll = chipGroup.parent as? android.widget.HorizontalScrollView
            parentScroll?.smoothScrollTo(checkedChip!!.left, 0)
        }
    }
}

