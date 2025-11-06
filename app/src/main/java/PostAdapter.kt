package com.nemesis.post5pmob

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.nemesis.post5pmob.databinding.ItemPostBinding

class PostAdapter(
    private var posts: List<DataInstagram>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    interface OnItemClickListener {
        fun onEditClick(post: DataInstagram)
        fun onDeleteClick(post: DataInstagram)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount() = posts.size

    inner class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: DataInstagram) {
            binding.tvUsernamePost.text = post.username
            binding.tvCaption.text = post.caption

            if (post.postImage.isNotEmpty()) {
                binding.ivPostImage.setImageURI(Uri.parse(post.postImage))
            } else {
                binding.ivPostImage.setImageResource(android.R.drawable.ic_menu_gallery) // Default image
            }
            
            // You can implement similar logic for userAvatar if you have an ImageView for it
            // if (post.userAvatar.isNotEmpty()) { ... }

            binding.ivMenuPost.setOnClickListener { showPopupMenu(it, post) }
        }

        private fun showPopupMenu(view: View, post: DataInstagram) {
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.inflate(R.menu.post_menu)
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_edit -> {
                        listener.onEditClick(post)
                        true
                    }
                    R.id.menu_delete -> {
                        listener.onDeleteClick(post)
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    fun updatePosts(newPosts: List<DataInstagram>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}