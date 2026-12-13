package com.example.booknook

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

class MainActivity : AppCompatActivity() {

    private lateinit var lstBooks: LinearLayout
    private lateinit var selFilter: Spinner

    private var books = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Connect the UI components
        lstBooks = findViewById(R.id.lstBooks)
        selFilter = findViewById(R.id.selFilter)

        val btnAddBook = findViewById<Button>(R.id.btnAddBook)

        // Navigate to the Add Book activity
        btnAddBook.setOnClickListener {

            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }

        // Filter books when a selection is made
        selFilter.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    displayBooks()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }
    }

    // Refresh the bookshelf when returning to this activity
    override fun onResume() {
        super.onResume()

        books = BookStorage.loadBooks(this)

        displayBooks()
    }

    // Display books based on the selected filter
    private fun displayBooks() {

        lstBooks.removeAllViews()

        val selectedFilter =
            selFilter.selectedItem?.toString()?.lowercase() ?: ""

        val filteredBooks = when (selectedFilter) {

            "currently reading", "reading", "in progress" ->
                books.filter {
                    it.getStatus() == "Currently Reading"
                }

            "completed", "finished" ->
                books.filter {
                    it.getStatus() == "Completed"
                }

            "not started", "want to read", "to read" ->
                books.filter {
                    it.getStatus() == "Not Started"
                }

            else -> books
        }

        // Display a message if there are no books
        if (filteredBooks.isEmpty()) {

            val message = TextView(this)

            message.text = "No books to display."
            message.textSize = 16f
            message.setTextColor(
                getColor(R.color.muted_text)
            )

            message.setPadding(12, 20, 12, 20)

            lstBooks.addView(message)

            return
        }

        // Create a card for each saved book
        for (book in filteredBooks) {

            createBookCard(book)
        }
    }

    // Create an individual book card
    private fun createBookCard(book: Book) {

        val card = LinearLayout(this)

        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = android.view.Gravity.CENTER_VERTICAL

        card.setBackgroundResource(R.drawable.book_card)

        card.setPadding(dp(12), dp(12), dp(12), dp(12))

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        cardParams.bottomMargin = dp(14)
        card.layoutParams = cardParams

        // Create the book cover image
        val imgBook = ImageView(this)

        imgBook.setImageResource(R.drawable.book_placeholder)

        imgBook.layoutParams = LinearLayout.LayoutParams(
            dp(70),
            dp(95)
        )

        imgBook.scaleType = ImageView.ScaleType.FIT_CENTER
        imgBook.contentDescription = book.title

        card.addView(imgBook)

        // Create a container for book information
        val bookInfo = LinearLayout(this)

        bookInfo.orientation = LinearLayout.VERTICAL

        val infoParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )

        infoParams.marginStart = dp(12)
        bookInfo.layoutParams = infoParams

        // Display the book title
        val txtBookTitle = TextView(this)

        txtBookTitle.text = book.title
        txtBookTitle.textSize = 17f

        txtBookTitle.setTextColor(
            getColor(R.color.deep_teal)
        )

        txtBookTitle.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        bookInfo.addView(txtBookTitle)

        // Display the author
        val txtBookAuthor = TextView(this)

        txtBookAuthor.text = book.author
        txtBookAuthor.textSize = 14f

        txtBookAuthor.setTextColor(
            getColor(R.color.muted_text)
        )

        bookInfo.addView(txtBookAuthor)

        // Display the reading status
        val txtBookStatus = TextView(this)

        txtBookStatus.text = book.getStatus()
        txtBookStatus.textSize = 14f

        txtBookStatus.setTextColor(
            getColor(R.color.dark_sage)
        )

        txtBookStatus.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        bookInfo.addView(txtBookStatus)

        // Display the reading progress
        val txtBookProgress = TextView(this)

        txtBookProgress.text =
            "${book.pagesRead} of ${book.totalPages} pages " +
                    "(${book.getProgress()}%)"

        txtBookProgress.textSize = 13f

        txtBookProgress.setTextColor(
            getColor(R.color.muted_text)
        )

        bookInfo.addView(txtBookProgress)

        card.addView(bookInfo)

        // Open the selected book's detail page
        card.setOnClickListener {

            val intent = Intent(
                this,
                BookDetailActivity::class.java
            )

            intent.putExtra("bookId", book.id)

            startActivity(intent)
        }

        lstBooks.addView(card)
    }

    // Convert density-independent pixels
    private fun dp(value: Int): Int {

        return (value * resources.displayMetrics.density)
            .toInt()
    }
}