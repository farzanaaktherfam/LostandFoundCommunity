
package com.example.lostandfoundcommunity

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FeedAdapter(
    private val posts: List<Post>
) : RecyclerView.Adapter<FeedAdapter.VH>() {

    private val fmt = SimpleDateFormat(
        "dd/MM/yyyy hh:mm:ss",
        Locale.ENGLISH
    )

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val initial: TextView = v.findViewById(R.id.postInitial)
        val username: TextView = v.findViewById(R.id.postUsername)
        val date: TextView = v.findViewById(R.id.postDate)
        val image: ImageView = v.findViewById(R.id.postImage)
        val caption: TextView = v.findViewById(R.id.postCaption)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feed, parent, false)

        return VH(view)
    }

    override fun getItemCount(): Int = posts.size

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {
        val post = posts[position]

        holder.username.text = post.username

        holder.initial.text =
            post.username.firstOrNull()
                ?.uppercase(Locale.ENGLISH) ?: "?"

        holder.date.text =
            fmt.format(Date(post.timestamp))

        holder.caption.text = post.caption

        Glide.with(holder.image.context)
            .load(post.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.image)
    }
}
