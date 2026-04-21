package com.library.repository;

import com.library.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserId(Long userId);
    List<BorrowRecord> findByBookId(Long bookId);
    List<BorrowRecord> findByStatus(BorrowRecord.Status status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowRecord.Status status);

    @Query("SELECT COUNT(b) FROM BorrowRecord b WHERE b.status = 'BORROWED' OR b.status = 'OVERDUE'")
    Long countActiveBorrows();
}
