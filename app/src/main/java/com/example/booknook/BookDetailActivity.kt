package com.example.booknook

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

class BookDetailActivity : AppCompatActivity() {

    private var bookId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        // Retrieve the selected book ID
        bookId = intent.getStringExtra("bookId") ?: ""

        // Connect the buttons
        val btnBack =
            findViewById<Button>(R.id.btnBack)

        val btnUpdateProgress =
            findViewById<Button>(R.id.btnUpdateProgress)

        val btnEdit =
            findViewById<Button>(R.id.btnEdit)

        val btnDelete =
            findViewById<Button>(R.id.btnDelete)

        // Return to the bookshelf
        btnBack.setOnClickListener {
            finish()
        }

        // Navigate to the Update Progress activity
        btnUpdateProgress.setOnClickListener {

            val intent = Intent(
                this,
                UpdateProgressActivity::class.java
            )

            intent.putExtra("bookId", bookId)

            startActivity(intent)
        }

        // Navigate to the Add Book screen in edit mode
        btnEdit.setOnClickListener {

            val intent = Intent(
                this,
                AddBookActivity::class.java
            )

            intent.putExtra("bookId", bookId)

            startActivity(intent)
        }

        // Delete the selected book
        btnDelete.setOnClickListener {
            deleteBook()
        }
    }

    // Refresh the information when returning
    override fun onResume() {
        super.onResume()

        displayBookDetails()
    }

    // Display the selected book information
    private fun displayBookDetails() {

        val books = BookStorage.loadBooks(this)

        val book = books.find {
            it.id == bookId
        }

        // Verify that the selected book exists
        if (book == null) {

            Toast.makeText(
                this,
                "Book not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Connect the TextViews
        val txtDetailTitle =
            findViewById<TextView>(R.id.txtDetailTitle)

        val txtDetailAuthor =
            findViewById<TextView>(R.id.txtDetailAuthor)

        val txtDetailPages =
            findViewById<TextView>(R.id.txtDetailPages)

        val txtDetailStatus =
            findViewById<TextView>(R.id.txtDetailStatus)

        val txtProgress =
            findViewById<TextView>(R.id.txtProgress)

        val barProgress =
            findViewById<ProgressBar>(R.id.barProgress)

        val ratingDetails =
            findViewById<RatingBar>(R.id.ratingDetails)

        val txtRating =
            findViewById<TextView>(R.id.txtRating)

        // Display book information
        txtDetailTitle.text = book.title

        txtDetailAuthor.text = book.author

        txtDetailPages.text =
            "${book.totalPages} pages"

        txtDetailStatus.text = book.getStatus()

        // Display reading progress
        txtProgress.text =
            "${book.pagesRead} of ${book.totalPages} pages " +
                    "(${book.getProgress()}%)"

        barProgress.max = 100

        barProgress.progress = book.getProgress()

        // Display the saved rating
        ratingDetails.rating = book.rating

        txtRating.text = if (book.rating == 0f) {

            "Not yet rated"

        } else {

            "${book.rating.toInt()} out of 5 stars"
        }
    }

    // Confirm and delete the selected book
    private fun deleteBook() {

        AlertDialog.Builder(this)
            .setTitle("Delete Book")
            .setMessage(
                "Are you sure you want to delete this book?"
            )

            .setPositiveButton("Delete") { _, _ ->

                val books = BookStorage.loadBooks(this)

                books.removeAll {
                    it.id == bookId
                }

                BookStorage.saveBooks(this, books)

                Toast.makeText(
                    this,
                    "Book deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }

            .setNegativeButton("Cancel", null)

            .show()
    }
}