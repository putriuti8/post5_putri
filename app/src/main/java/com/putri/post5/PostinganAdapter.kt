package com.putri.post5.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.putri.post5.data.Postingan
import com.putri.post5.databinding.ItemPostinganBinding
import java.io.File  // Tambahkan import ini

class PostinganAdapter(
    private val onEdit: (Postingan) -> Unit,
    private val onDelete: (Postingan) -> Unit
) : RecyclerView.Adapter<PostinganAdapter.ViewHolder>() {

    private val list = mutableListOf<Postingan>()

    fun setData(data: List<Postingan>) {
        list.clear()
        list.addAll(data)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemPostinganBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Postingan) {
            binding.tvJudul.text = post.judul
            binding.tvIsi.text = post.isi
            binding.tvNamaUser.text = post.namaUser

            post.gambarUri?.let {
                val file = File(it)
                if (file.exists()) {
                    binding.ivGambar.setImageURI(Uri.fromFile(file))
                }
            }
            binding.btnEdit.setOnClickListener { onEdit(post) }
            binding.btnHapus.setOnClickListener { onDelete(post) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostinganBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size
    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(list[position])
}
