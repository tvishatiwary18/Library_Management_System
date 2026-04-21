package com.library.service;

import com.library.entity.Book;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    public List<Book> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategoryIgnoreCase(category);
    }

    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }

    @Transactional
    public Book addBook(Book book) {
        if (bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                book.getIsbn(), book.getIsbn()).stream()
                .anyMatch(b -> b.getIsbn().equalsIgnoreCase(book.getIsbn()))) {
            throw new BadRequestException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        book.setAvailableCopies(book.getTotalCopies());
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(Long id, Book updatedBook) {
        Book existing = getBookById(id);
        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setIsbn(updatedBook.getIsbn());
        existing.setCategory(updatedBook.getCategory());
        existing.setPublishedYear(updatedBook.getPublishedYear());
        existing.setTotalCopies(updatedBook.getTotalCopies());
        existing.setAvailableCopies(Math.max(0, updatedBook.getTotalCopies() - borrowedCopies));
        existing.setDescription(updatedBook.getDescription());
        existing.setCoverImageUrl(updatedBook.getCoverImageUrl());
        return bookRepository.save(existing);
    }

    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }
}
