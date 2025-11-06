package com.nemesis.post5pmob

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nemesis.post5pmob.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity(), PostAdapter.OnItemClickListener {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var dao: InstagramDao
    private lateinit var postAdapter: PostAdapter

    private var selectedImageUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            val dialogView = currentFocus?.rootView
            dialogView?.findViewById<ImageView>(R.id.iv_post_preview)?.apply {
                setImageURI(it)
                visibility = View.VISIBLE
            }
        }
    }

    private val randomUsernames = listOf("andini_rahma", "budi_sanjaya", "citra_lestari", "doni_wijaya", "eka_putri", "fahmi_akbar", "gita_permata")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)
        dao = db.instagramDao()

        setupStoryRecyclerView()
        setupPostRecyclerView()

        binding.fabAdd.setOnClickListener {
            showAddOrEditPostDialog(null)
        }

        dao.getAllPosts().observe(this, Observer { posts ->
            postAdapter.updatePosts(posts)
        })
    }

    private fun setupStoryRecyclerView() {
        val stories = mutableListOf<Story>()
        repeat(5) {
            stories.add(Story(randomUsernames.random(), android.R.drawable.ic_menu_add))
        }

        val storyAdapter = StoryAdapter(stories)
        binding.rvStories.apply {
            adapter = storyAdapter
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
        }
    }

    private fun setupPostRecyclerView() {
        postAdapter = PostAdapter(emptyList(), this)
        binding.rvPosts.apply {
            adapter = postAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    override fun onEditClick(post: DataInstagram) {
        showAddOrEditPostDialog(post)
    }

    override fun onDeleteClick(post: DataInstagram) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Post")
            .setMessage("Apakah Anda yakin ingin menghapus post ini?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    dao.delete(post)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddOrEditPostDialog(post: DataInstagram?) {
        val isEditMode = post != null
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (isEditMode) "Edit Post" else "Tambah Post Baru")

        val view = layoutInflater.inflate(R.layout.dialog_add_post, null)
        builder.setView(view)

        val etUsername = view.findViewById<EditText>(R.id.et_username)
        val etCaption = view.findViewById<EditText>(R.id.et_caption)
        val btnAddImage = view.findViewById<Button>(R.id.btn_add_image)
        val ivPreview = view.findViewById<ImageView>(R.id.iv_post_preview)

        if (isEditMode) {
            etUsername.setText(post!!.username)
            etCaption.setText(post.caption)
            if (post.postImage.isNotEmpty()) {
                selectedImageUri = Uri.parse(post.postImage)
                ivPreview.setImageURI(selectedImageUri)
                ivPreview.visibility = View.VISIBLE
            }
        }

        btnAddImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        builder.setPositiveButton("Simpan") { _, _ ->
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Username dan caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }

            lifecycleScope.launch(Dispatchers.IO) {
                val imageUriString = selectedImageUri?.toString() ?: (if (isEditMode) post!!.postImage else "")

                val newOrUpdatedPost = (post ?: DataInstagram())
                    .copy(
                        username = username,
                        caption = caption,
                        postImage = imageUriString,
                        userAvatar = "" // Avatar handling not implemented
                    )

                if (isEditMode) {
                    dao.update(newOrUpdatedPost)
                } else {
                    dao.insert(newOrUpdatedPost)
                }
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.setOnDismissListener {
            selectedImageUri = null // Reset URI when dialog is dismissed
        }
        builder.create().show()
    }
}