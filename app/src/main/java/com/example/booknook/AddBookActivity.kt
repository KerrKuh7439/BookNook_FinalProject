package com.example.booknook

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.UUID

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

class AddBookActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        // Connect the UI components
        val txtAddBook =
            findViewById<TextView>(R.id.txtAddBook)

        val txtBookTitle =
            findViewById<EditText>(R.id.txtBookTitle)

        val txtAuthor =
            findViewById<EditText>(R.id.txtAuthor)

        val numTotalPages =
            findViewById<EditText>(R.id.numTotalPages)

        val selStatus =
            findViewById<Spinner>(R.id.selStatus)

        val btnSaveBook =
            findViewById<Button>(R.id.btnSaveBook)

        val btnCancel =
            findViewById<Button>(R.id.btnCancel)

        // Retrieve the book ID if editing
        val bookId = intent.getStringExtra("bookId")

        val books = BookStorage.loadBooks(this)

        val existingBook = books.find {
            it.id == bookId
        }

        // Verify the book exists when editing
        if (bookId != null && existingBook == null) {

            Toast.makeText(
                this,
                "Book not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Convert Spinner selections to standard statuses
        fun normalizeStatus(value: String): String {

            return when (value.trim().lowercase()) {

                "completed", "finished" -> "Completed"

                "currently reading", "reading",
                "in progress" -> "Currently Reading"

                else -> "Not Started"
            }
        }

        // Populate the fields when editing a book
        if (existingBook != null) {

            txtAddBook.text = "Edit Book"

            btnSaveBook.text = "Save Changes"

            txtBookTitle.setText(existingBook.title)

            txtAuthor.setText(existingBook.author)

            numTotalPages.setText(
                existingBook.totalPages.toString()
            )

            // Select the book's current reading status
            for (i in 0 until selStatus.count) {

                val item = selStatus.getItemAtPosition(i)
                    .toString()

                if (normalizeStatus(item) ==
                    existingBook.getStatus()) {

                    selStatus.setSelection(i)
                    break
                }
            }
        }

        // Save a new book or update an existing book
        btnSaveBook.setOnClickListener {

            val title =
                txtBookTitle.text.toString().trim()

            val author =
                txtAuthor.text.toString().trim()

            val totalPages = numTotalPages.text
                .toString().trim().toIntOrNull()

            val status = normalizeStatus(
                selStatus.selectedItem.toString()
            )

            // Validate the book title
            if (title.isBlank()) {

                txtBookTitle.error = "Enter a book title"
                txtBookTitle.requestFocus()

                return@setOnClickListener
            }

            // Validate the author
            if (author.isBlank()) {

                txtAuthor.error = "Enter the author's name"
                txtAuthor.requestFocus()

                return@setOnClickListener
            }

            // Validate the total number of pages
            if (totalPages == null || totalPages <= 0) {

                numTotalPages.error =
                    "Enter a valid number of pages"

                numTotalPages.requestFocus()

                return@setOnClickListener
            }

            if (existingBook != null) {

                // Update the existing book
                existingBook.title = title
                existingBook.author = author
                existingBook.totalPages = totalPages
                existingBook.readingStatus = status

                // Adjust reading progress based on status
                existingBook.pagesRead = when (status) {

                    "Completed" -> totalPages

                    "Not Started" -> 0

                    else -> existingBook.pagesRead
                        .coerceIn(0, totalPages - 1)
                }

                BookStorage.saveBooks(this, books)

                Toast.makeText(
                    this,
                    "Book updated successfully!",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Create a new book
                val newBook = Book(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    author = author,
                    totalPages = totalPages,
                    pagesRead = if (status == "Completed") {
                        totalPages
                    } else {
                        0
                    },
                    readingStatus = status
                )

                books.add(newBook)

                BookStorage.saveBooks(this, books)

                Toast.makeText(
                    this,
                    "Book added successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Return to the previous screen
            finish()
        }

        // Cancel without saving any changes
        btnCancel.setOnClickListener {
            finish()
        }
    }
}