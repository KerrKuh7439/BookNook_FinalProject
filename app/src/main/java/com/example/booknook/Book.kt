package com.example.booknook

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

data class Book(
    val id: String,
    var title: String,
    var author: String,
    var totalPages: Int,
    var pagesRead: Int = 0,
    var readingStatus: String = "Not Started",
    var rating: Float = 0f
) {

    // Calculate reading progress
    fun getProgress(): Int {
        return if (totalPages > 0) {
            ((pagesRead.toDouble() / totalPages) * 100).toInt()
        } else {
            0
        }
    }

    // Determine reading status
    fun getStatus(): String {
        return when {
            pagesRead >= totalPages -> "Completed"
            pagesRead > 0 -> "Currently Reading"
            else -> readingStatus
        }
    }
}