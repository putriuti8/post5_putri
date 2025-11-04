package com.putri.post5

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.putri.post5.adapter.PostinganAdapter
import com.putri.post5.adapter.StoryAdapter
import com.putri.post5.data.DatabasePostingan
import com.putri.post5.data.Postingan
import com.putri.post5.data.Story
import com.putri.post5.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postinganAdapter: PostinganAdapter
    private lateinit var storyAdapter: StoryAdapter
    private val database by lazy { DatabasePostingan.getDatabase(this) }

    private val tambahLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // === STORY SECTION ===
        val storyList = listOf(
            Story("Putri", R.drawable.ic_person),
            Story("Dian", R.drawable.ic_person),
            Story("Ningsih", R.drawable.ic_person),
            Story("HMIF", R.drawable.ic_person),
            Story("UAD Team", R.drawable.ic_person)
        )
        storyAdapter = StoryAdapter(storyList)
        binding.rvStory.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStory.adapter = storyAdapter

        // === POSTINGAN SECTION ===
        postinganAdapter = PostinganAdapter(
            onEdit = { editPostingan(it) },
            onDelete = { deletePostingan(it) }
        )
        binding.rvPostingan.layoutManager = LinearLayoutManager(this)
        binding.rvPostingan.adapter = postinganAdapter

        // Tombol tambah postingan
        binding.btnTambah.setOnClickListener {
            val intent = Intent(this, DetailActivity::class.java)
            tambahLauncher.launch(intent)
        }

        loadData()
    }

    // Load data postingan dari database
    private fun loadData() {
        lifecycleScope.launch {
            val data = withContext(Dispatchers.IO) {
                database.postinganDao().getAllPostingan()
            }
            postinganAdapter.setData(data)
        }
    }

    private fun editPostingan(post: Postingan) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("dataId", post.id)
        tambahLauncher.launch(intent)
    }

    private fun deletePostingan(post: Postingan) {
        lifecycleScope.launch(Dispatchers.IO) {
            database.postinganDao().delete(post)  // <-- DAO dipanggil sini
            val data = database.postinganDao().getAllPostingan() // refresh
            withContext(Dispatchers.Main) {
                postinganAdapter.setData(data)
            }
        }
    }

}
