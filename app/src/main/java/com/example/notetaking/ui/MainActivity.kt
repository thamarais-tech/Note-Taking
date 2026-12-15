package com.example.notetaking.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notetaking.utils.BaseActivity
import com.example.notetaking.data.model.Note
import com.example.notetaking.data.viewmodel.NoteViewModel
import com.example.notetaking.ui.adapter.NotesAdapter
import com.example.notetaking.R
import com.example.notetaking.utils.SortOrder
import com.example.notetaking.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : BaseActivity<NoteViewModel, ActivityMainBinding>() {

    lateinit var adapter: NotesAdapter

    override fun getBinding(): ActivityMainBinding =
        ActivityMainBinding.inflate(layoutInflater)

    override fun initView() {
        ViewCompat.setOnApplyWindowInsetsListener(viewBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initRecyclerView()
        initListeners()
        startObserver()
    }

    fun initListeners() {
        viewBinding.ivClose.setOnClickListener {
            viewBinding.ivSelectAll.isChecked = false
            viewModel.exitSelectionMode()
        }

        viewBinding.ivSelect.setOnClickListener {
            viewBinding.ivSelect.isChecked = true

            viewModel.enterSelectionMode()
        }

        viewBinding.ivSelectAll.setOnClickListener {
            viewModel.setSelectAll(viewBinding.ivSelectAll.isChecked)
        }

        viewBinding.fabAdd.setOnClickListener {
            startActivity(Intent(this, CreateNoteActivity::class.java))
        }

        viewBinding.ivDelete.setOnClickListener {
            confirmBulkDelete()
        }
        viewBinding.ivSearch.setOnClickListener {
            viewBinding.rltSearch.visibility = View.VISIBLE

            viewBinding.rltStart.visibility = View.GONE
        }
        viewBinding.ivSearchClose.setOnClickListener {
            viewBinding.rltStart.visibility = View.VISIBLE
            viewBinding.rltSearch.visibility = View.GONE
            viewBinding.edtSearch.text?.clear()
            viewModel.setSearchQuery("")
        }
        viewBinding.edtSearch.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString().orEmpty())
        }
        viewBinding.ivFilter.setOnClickListener { anchorView ->
            val popup = android.widget.PopupMenu(this, anchorView)
            popup.menuInflater.inflate(R.menu.menu_filter_notes, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.sort_title_asc -> {
                        viewModel.setSortOrder(SortOrder.TITLE_ASC)
                        true
                    }
                    R.id.sort_title_desc -> {
                        viewModel.setSortOrder(SortOrder.TITLE_DESC)
                        true
                    }
                    R.id.sort_date_newest -> {
                        viewModel.setSortOrder(SortOrder.DATE_NEWEST)
                        true
                    }
                    R.id.sort_date_oldest -> {
                        viewModel.setSortOrder(SortOrder.DATE_OLDEST)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    fun initRecyclerView() {
        viewBinding.rvNotes.layoutManager = LinearLayoutManager(this)

        adapter = NotesAdapter().apply {
            clickListener = { note ->
                val bundle = Bundle().apply {
                    putInt("note_id", note.id)
                    putString("note_title", note.title)
                    putString("description", note.description)
                    putString("note_date", note.date)
                    putString("image_path", note.imagePath)
                    putString("tag",note.tag)
                }
                startActivity(Intent(this@MainActivity, NoteDetailsActivity::class.java).apply {
                    putExtras(bundle)
                })
            }

            checkClickListener = { note, isChecked ->
                viewModel.toggleNoteSelection(note.id, isChecked)
            }

            selectionCountListener = { count ->
                viewBinding.tvSelectCount.text = "$count"
                viewBinding.ivSelectAll.isChecked =
                    adapter.list.isNotEmpty() && count == adapter.list.size
            }
        }

        viewBinding.rvNotes.adapter = adapter
    }

    fun startObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiNotes.collect { noteList ->
                        upDateList(noteList)
                    }
                }
                launch {
                    viewModel.isSelectionMode.collect { selectionMode ->
                        viewBinding.rltStart.visibility = if (selectionMode) View.GONE else View.VISIBLE
                        viewBinding.rltDelete.visibility = if (selectionMode) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    fun upDateList(list: List<Note>) {
        if (list.isEmpty()) {
            viewBinding.rvNotes.visibility = View.GONE
            viewBinding.lltEmpty.visibility = View.VISIBLE
        } else {
            viewBinding.rvNotes.visibility = View.VISIBLE
            viewBinding.lltEmpty.visibility = View.GONE
        }

        adapter.list = list
        Log.e("Note Count", "List ${list.size}")
    }

    private fun confirmBulkDelete() {
        val count = viewModel.selectedIds.value.size
        if (count == 0) return

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete notes?")
            .setMessage("Do you want to delete $count selected notes?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteSelectedNotes()
            }
            .show()
    }
}