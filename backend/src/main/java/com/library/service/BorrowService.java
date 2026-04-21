package com.library.service;

import com.library.entity.*;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowService {

    private static final double FINE_PER_DAY = 5.0; // Rs. 5 per overdue day
    private static final int BORROW_DURATION_DAYS = 14;

    private final BorrowRecordRepository borrowRepo;
    private final BookRepository bookRepo;
    private final UserRepository userRepo;

    public BorrowService(BorrowRecordRepository borrowRepo,
                         BookRepository bookRepo,
                         UserRepository userRepo) {
        this.borrowRepo = borrowRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (book.getAvailableCopies() < 1) {
            throw new BadRequestException("No copies available for: " + book.getTitle());
        }
        if (borrowRepo.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowRecord.Status.BORROWED)) {
            throw new BadRequestException("You have already borrowed this book and have not returned it yet.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepo.save(book);

        BorrowRecord record = BorrowRecord.builder()
                .user(user)
                .book(book)
                .borrowDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(BORROW_DURATION_DAYS))
                .status(BorrowRecord.Status.BORROWED)
                .fineAmount(0.0)
                .build();

        return borrowRepo.save(record);
    }

    @Transactional
    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = borrowRepo.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + recordId));

        if (record.getStatus() == BorrowRecord.Status.RETURNED) {
            throw new BadRequestException("This book has already been returned.");
        }

        LocalDate today = LocalDate.now();
        record.setReturnDate(today);
        record.setStatus(BorrowRecord.Status.RETURNED);

        // Calculate fine if overdue
        if (today.isAfter(record.getDueDate())) {
            long daysLate = record.getDueDate().until(today).getDays();
            record.setFineAmount(daysLate * FINE_PER_DAY);
        }

        // Return the copy to available stock
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepo.save(book);

        return borrowRepo.save(record);
    }

    public List<BorrowRecord> getUserBorrowHistory(Long userId) {
        return borrowRepo.findByUserId(userId);
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRepo.findAll();
    }

    public List<BorrowRecord> getOverdueRecords() {
        updateOverdueStatuses();
        return borrowRepo.findByStatus(BorrowRecord.Status.OVERDUE);
    }

    @Transactional
    public void updateOverdueStatuses() {
        List<BorrowRecord> active = borrowRepo.findByStatus(BorrowRecord.Status.BORROWED);
        LocalDate today = LocalDate.now();
        for (BorrowRecord r : active) {
            if (today.isAfter(r.getDueDate())) {
                long days = r.getDueDate().until(today).getDays();
                r.setStatus(BorrowRecord.Status.OVERDUE);
                r.setFineAmount(days * FINE_PER_DAY);
                borrowRepo.save(r);
            }
        }
    }
}
