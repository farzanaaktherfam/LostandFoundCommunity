
package com.example.lostandfoundcommunity

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class YourPostsAdapter(
    private val posts: List<Post>,
    private val onChangeImage: (Post) -> Unit,
    private val onSave: (Post, String) -> Unit,
    private val onDelete: (Post) -> Unit
) : RecyclerView.Adapter<YourPostsAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val initial: TextView =
            view.findViewById(R.id.postInitial)

        val username: TextView =
            view.findViewById(R.id.postUsername)

        val date: TextView =
            view.findViewById(R.id.postDate)

        val image: ImageView =
            view.findViewById(R.id.postImage)

        val description: EditText =
            view.findViewById(R.id.postCaption)

        val changeImageButton: Button =
            view.findViewById(R.id.changeImageButton)

        val saveButton: Button =
            view.findViewById(R.id.savePostButton)

        val deleteButton: Button =
            view.findViewById(R.id.deletePostButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PostViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_your_post, parent, false)

        return PostViewHolder(view)
    }

    override fun getItemCount(): Int {
        return posts.size
    }

    override fun onBindViewHolder(
        holder: PostViewHolder,
        position: Int
    ) {

        val post = posts[position]

        // Username
        holder.username.text = post.username

        // Profile Logo - First Letter
        holder.initial.text =
            post.username.firstOrNull()
                ?.uppercase(Locale.ENGLISH) ?: "?"

        // Description
        holder.description.setText(post.caption)

        // Date and Time
        holder.date.text = SimpleDateFormat(
            "dd/MM/yyyy hh:mm:ss",
            Locale.ENGLISH
        ).format(Date(post.timestamp))

        // Post Image
        Glide.with(holder.image.context)
            .load(post.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.image)

        // Change Image
        holder.changeImageButton.setOnClickListener {
            onChangeImage(post)
        }

        // Save Description
        holder.saveButton.setOnClickListener {

            val updatedDescription =
                holder.description.text.toString().trim()

            onSave(post, updatedDescription)
        }

        // Delete Post
        holder.deleteButton.setOnClickListener {
            onDelete(post)
        }
    }
}
