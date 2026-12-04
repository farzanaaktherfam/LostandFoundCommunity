package com.example.lostandfoundcommunity

import android.net.Uri
import android.util.Log
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class YourPostsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var adapter: YourPostsAdapter
    private lateinit var imagePickerLauncher: ActivityResultLauncher<String>

    private val posts = mutableListOf<Post>()

    private val database =
        FirebaseDatabase.getInstance().getReference("posts")

    private var postsListener: ValueEventListener? = null
    private var pendingImagePost: Post? = null

    private val cloudName = "rm2tl5y2"
    private val uploadPreset = "lostfound_preset"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_your_posts)

        recyclerView = findViewById(R.id.yourPostsRecyclerView)
        emptyText = findViewById(R.id.emptyPostsText)

        recyclerView.layoutManager = LinearLayoutManager(this)

        imagePickerLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                if (uri != null) {
                    val post = pendingImagePost
                    if (post != null) {
                        uploadImageToCloudinary(uri, post)
                    }
                }
            }

        adapter = YourPostsAdapter(
            posts,


            onChangeImage = { post ->
                pendingImagePost = post
                imagePickerLauncher.launch("image/*")
            },

            // Save Description
            onSave = { post, description ->
                saveDescription(post, description)
            },

            // Delete Post
            onDelete = { post ->
                deletePost(post)
            }
        )

        recyclerView.adapter = adapter

        loadYourPosts()
    }

    private fun loadYourPosts() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(
                this,
                "Please login again",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        postsListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                posts.clear()

                for (child in snapshot.children) {

                    val post =
                        child.getValue(Post::class.java) ?: continue

                    if (post.uid == uid) {
                        post.id = child.key ?: ""
                        posts.add(post)
                    }
                }

                posts.sortByDescending { it.timestamp }

                adapter.notifyDataSetChanged()

                emptyText.visibility =
                    if (posts.isEmpty()) View.VISIBLE else View.GONE

                recyclerView.visibility =
                    if (posts.isEmpty()) View.GONE else View.VISIBLE
            }

            override fun onCancelled(error: DatabaseError) {

                Toast.makeText(
                    this@YourPostsActivity,
                    error.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        database.addValueEventListener(postsListener!!)
    }


    private fun saveDescription(post: Post, description: String) {

        if (post.id.isEmpty()) return

        database.child(post.id)
            .child("caption")
            .setValue(description)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Save successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Update failed: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }


    private fun uploadImageToCloudinary(uri: Uri, post: Post) {

        val oldPublicId = post.publicId.ifEmpty {
            CloudinaryHelper.publicIdFromUrl(post.imageUrl)
        }

        thread {

            try {

                val imageBytes = contentResolver
                    .openInputStream(uri)
                    ?.use { it.readBytes() }
                    ?: throw Exception("Cannot read selected image")

                val boundary = "Boundary-${System.currentTimeMillis()}"

                val connection = URL(
                    "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 30000

                connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                val output = DataOutputStream(connection.outputStream)

                output.writeBytes("--$boundary\r\n")
                output.writeBytes(
                    "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                )
                output.writeBytes("$uploadPreset\r\n")

                output.writeBytes("--$boundary\r\n")
                output.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"image.jpg\"\r\n"
                )
                output.writeBytes(
                    "Content-Type: image/jpeg\r\n\r\n"
                )
                output.write(imageBytes)
                output.writeBytes("\r\n")
                output.writeBytes("--$boundary--\r\n")
                output.flush()
                output.close()

                val responseCode = connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response = responseStream.bufferedReader().use {
                    it.readText()
                }

                connection.disconnect()

                if (responseCode !in 200..299) {
                    throw Exception("Cloudinary upload failed: $response")
                }

                val json = JSONObject(response)
                val imageUrl = json.getString("secure_url")
                val newPublicId = json.getString("public_id")

                runOnUiThread {

                    database.child(post.id)
                        .updateChildren(
                            mapOf(
                                "imageUrl" to imageUrl,
                                "publicId" to newPublicId
                            )
                        )
                        .addOnSuccessListener {


                            removeOldImage(oldPublicId, newPublicId)
                        }
                        .addOnFailureListener {

                            Toast.makeText(
                                this,
                                "Image update failed: ${it.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }

            } catch (e: Exception) {

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Image upload failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Delete Post
    private fun deletePost(post: Post) {

        AlertDialog.Builder(this)
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to delete this post?")
            .setPositiveButton("Delete") { _, _ ->

                if (post.id.isEmpty()) return@setPositiveButton

                val publicId = post.publicId.ifEmpty {
                    CloudinaryHelper.publicIdFromUrl(post.imageUrl)
                }

                Toast.makeText(
                    this,
                    "Deleting post...",
                    Toast.LENGTH_SHORT
                ).show()

                thread {

                    // Delete image from Cloudinary first
                    val result =
                        if (publicId.isEmpty()) {
                            CloudinaryHelper.DeleteResult.NotFound
                        } else {
                            CloudinaryHelper.deleteImage(publicId)
                        }

                    runOnUiThread {

                        if (result is CloudinaryHelper.DeleteResult.Failed) {

                            Toast.makeText(
                                this,
                                "Could not delete image: ${result.reason}. Post not deleted.",
                                Toast.LENGTH_LONG
                            ).show()

                            return@runOnUiThread
                        }

                        // Delete post from Firebase
                        database.child(post.id)
                            .removeValue()
                            .addOnSuccessListener {

                                val message =
                                    if (result is CloudinaryHelper.DeleteResult.Deleted) {
                                        "Post and image deleted successfully"
                                    } else {
                                        "Post deleted (image was already missing in Cloudinary)"
                                    }

                                Toast.makeText(
                                    this,
                                    message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener {

                                Toast.makeText(
                                    this,
                                    "Delete failed: ${it.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun removeOldImage(oldPublicId: String, newPublicId: String) {


        if (oldPublicId.isEmpty() || oldPublicId == newPublicId) {
            return
        }

        thread {

            val result = CloudinaryHelper.deleteImage(oldPublicId)

            Log.d("CloudinaryDelete", "old image $oldPublicId -> $result")


            if (result is CloudinaryHelper.DeleteResult.Failed) {

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Image changed, but old image was not deleted: ${result.reason}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        postsListener?.let {
            database.removeEventListener(it)
        }
    }
}
