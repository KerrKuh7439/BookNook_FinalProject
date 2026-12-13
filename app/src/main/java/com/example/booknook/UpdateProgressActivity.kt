package com.example.booknook

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

class UpdateProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_progress)

        // Connect the UI components
        val txtProgressTitle =
            findViewById<TextView>(R.id.txtProgressTitle)

        val txtProgressAuthor =
            findViewById<TextView>(R.id.txtProgressAuthor)

        val txtProgressTotalPages =
            findViewById<TextView>(R.id.txtProgressTotalPages)

        val numCurrentPage =
            findViewById<EditText>(R.id.numCurrentPage)

        val txtPageRule =
            findViewById<TextView>(R.id.txtPageRule)

        val selProgressStatus =
            findViewById<Spinner>(R.id.selProgressStatus)

        val ratingBook =
            findViewById<RatingBar>(R.id.ratingBook)

        val btnSaveChanges =
            findViewById<Button>(R.id.btnSaveChanges)

        val btnCancelProgress =
            findViewById<Button>(R.id.btnCancelProgress)

        // Retrieve the selected book ID
        val bookId = intent.getStringExtra("bookId")

        // Load the saved books
        val books = BookStorage.loadBooks(this)

        // Find the selected book
        val book = books.find {
            it.id == bookId
        }

        // Verify that the book exists
        if (book == null) {

            Toast.makeText(
                this,
                "Book not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Display the selected book information
        txtProgressTitle.text = book.title

        txtProgressAuthor.text = book.author

        txtProgressTotalPages.text =
            "${book.totalPages} pages"

        // Display previously saved reading progress
        numCurrentPage.setText(
            book.pagesRead.toString()
        )

        // Display the valid page range
        txtPageRule.text =
            "Enter a page number between 0 and ${book.totalPages}."

        // Display the previously saved rating
        ratingBook.rating = book.rating

        // Convert Spinner selections to standard statuses
        fun normalizeStatus(value: String): String {

            return when (value.trim().lowercase()) {

                "completed", "finished" -> "Completed"

                "currently reading", "reading",
                "in progress" -> "Currently Reading"

                else -> "Not Started"
            }
        }

        // Display the previously saved reading status
        for (i in 0 until selProgressStatus.count) {

            val item = selProgressStatus
                .getItemAtPosition(i).toString()

            if (normalizeStatus(item) == book.getStatus()) {

                selProgressStatus.setSelection(i)
                break
            }
        }

        // Save the updated reading progress
        btnSaveChanges.setOnClickListener {

            val currentPage = numCurrentPage.text
                .toString().trim().toIntOrNull()

            // Validate the page number
            if (currentPage == null ||
                currentPage < 0 ||
                currentPage > book.totalPages
            ) {

                numCurrentPage.error =
                    "Enter a number from 0 to ${book.totalPages}"

                numCurrentPage.requestFocus()

                return@setOnClickListener
            }

            // Retrieve the selected reading status
            val selectedStatus = normalizeStatus(
                selProgressStatus.selectedItem.toString()
            )

            // Update reading progress
            book.pagesRead = currentPage

            // Automatically determine the reading status
            book.readingStatus = when {

                currentPage == book.totalPages ->
                    "Completed"

                currentPage > 0 ->
                    "Currently Reading"

                selectedStatus == "Currently Reading" ->
                    "Currently Reading"

                else ->
                    "Not Started"
            }

            // Save the selected star rating
            book.rating = ratingBook.rating

            // Save the updated book collection
            BookStorage.saveBooks(this, books)

            // Display a confirmation message
            Toast.makeText(
                this,
                "Reading progress updated successfully!",
                Toast.LENGTH_SHORT
            ).show()

            // Return to the Book Detail activity
            finish()
        }

        // Cancel without saving changes
        btnCancelProgress.setOnClickListener {
            finish()
        }
    }
}