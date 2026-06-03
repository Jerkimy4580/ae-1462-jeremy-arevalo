package com.pucetec.ae1473exam1.service

import com.pucetec.ae1473exam1.dto.BookRequest
import com.pucetec.ae1473exam1.dto.BookResponse
import com.pucetec.ae1473exam1.entity.Book
import com.pucetec.ae1473exam1.repository.BookRepository
import org.springframework.stereotype.Service

@Service
class BookService(private val bookRepository: BookRepository) {

    fun createBook(request: BookRequest): BookResponse {
        val normalizedTitle = normalizeText(request.title)
        val normalizedAuthor = normalizeText(request.author)

        val book = Book(
            title = normalizedTitle,
            author = normalizedAuthor,
            priceUsd = request.priceUsd
        )

        val savedBook = bookRepository.save(book)
        return mapToResponse(savedBook)
    }

    fun getAllBooks(): List<BookResponse> {
        return bookRepository.findAll()
            .map { mapToResponse(it) }
            .sortedBy { it.title }
    }

    private fun mapToResponse(book: Book): BookResponse {
        val slug = generateSlug(book.title)
        val finalPrice = calculateFinalPrice(book.priceUsd)

        return BookResponse(
            id = book.id,
            title = book.title,
            author = book.author,
            slug = slug,
            priceUsd = book.priceUsd,
            finalPrice = finalPrice
        )
    }

    private fun normalizeText(text: String): String {
        return text.trim()
            .split(" ")
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { it.uppercase() }
            }
    }

    private fun generateSlug(title: String): String {
        return title.lowercase().replace(" ", "-")
    }

    private fun calculateFinalPrice(priceUsd: Double): Double {
        return priceUsd * 1.12
    }
}
