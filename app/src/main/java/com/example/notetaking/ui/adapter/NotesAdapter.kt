package com.example.notetaking.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.notetaking.data.model.Note
import com.example.notetaking.databinding.NoteItemBinding

class NotesAdapter : RecyclerView.Adapter<NotesAdapter.ViewHolder>() {
    var clickListener: ((Note) -> Unit)? = null
    var checkClickListener: ((Note, Boolean) -> Unit)? = null
    var selectionCountListener: ((Int) -> Unit)? = null

    var list: List<Note> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
            selectionCountListener?.invoke(getSelectedCount())
        }

    fun getSelectedCount(): Int = list.count { it.isSelected }

    fun getSelectedNotes(): List<Note> = list.filter { it.isSelected }

    inner class ViewHolder(var binding: NoteItemBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bindItem(model: Note) = with(binding) {
            tvDate.text = model.date
            tvTitle.text = model.title
            if(model.description.isEmpty() || model.description == "")
                tvDescription.visibility = View.GONE

            tvDescription.text = model.description

            cbItem.setOnCheckedChangeListener(null)
            cbItem.isChecked = model.isSelected
            cbItem.visibility = if (model.isViewVisible) View.VISIBLE else View.GONE

            itemView.setOnClickListener {
                clickListener?.invoke(model)
            }

            cbItem.setOnClickListener {
                checkClickListener?.invoke(model, cbItem.isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(NoteItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(list[position])
    }
}