package com.example.booknook

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Kerri Kuhnke
// Final Project - Book Nook
// 6 December 2026

object BookStorage {

    // Save the book collection
    fun saveBooks(context: Context, books: List<Book>) {

        val preferences = context.getSharedPreferences(
            "BookNookData", Context.MODE_PRIVATE
        )

        val jsonArray = JSONArray()

        for (book in books) {

            val jsonObject = JSONObject()

            jsonObject.put("id", book.id)
            jsonObject.put("title", book.title)
            jsonObject.put("author", book.author)
            jsonObject.put("totalPages", book.totalPages)
            jsonObject.put("pagesRead", book.pagesRead)
            jsonObject.put("readingStatus", book.readingStatus)
            jsonObject.put("rating", book.rating.toDouble())

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString("books", jsonArray.toString())
            .apply()
    }

    // Retrieve saved books
    fun loadBooks(context: Context): MutableList<Book> {

        val preferences = context.getSharedPreferences(
            "BookNookData", Context.MODE_PRIVATE
        )

        val savedBooks = preferences.getString("books", "[]")
            ?: "[]"

        val jsonArray = JSONArray(savedBooks)

        val books = mutableListOf<Book>()

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            val book = Book(
                jsonObject.getString("id"),
                jsonObject.getString("title"),
                jsonObject.getString("author"),
                jsonObject.getInt("totalPages"),
                jsonObject.getInt("pagesRead"),
                jsonObject.optString(
                    "readingStatus", "Not Started"
                ),
                jsonObject.optDouble("rating", 0.0).toFloat()
            )

            books.add(book)
        }

        return books
    }
}