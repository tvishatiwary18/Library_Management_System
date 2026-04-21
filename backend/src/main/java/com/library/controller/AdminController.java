package com.library.controller;

import com.library.entity.*;
import com.library.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin", description = "Admin dashboard and user management")
public class AdminController {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public AdminController(BookRepository bookRepository,
                           UserRepository userRepository,
                           BorrowRecordRepository borrowRecordRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    @GetMapping("/stats")
    @Operation(summary = "Get system-wide statistics")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBooks", bookRepository.count());
        stats.put("totalMembers", userRepository.findByRole(User.Role.MEMBER).size());
        stats.put("activeBorrows", borrowRecordRepository.countActiveBorrows());
        stats.put("overdueCount", borrowRecordRepository.findByStatus(BorrowRecord.Status.OVERDUE).size());
        stats.put("totalBorrowRecords", borrowRecordRepository.count());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/members")
    @Operation(summary = "Get all registered members")
    public ResponseEntity<List<User>> getAllMembers() {
        return ResponseEntity.ok(userRepository.findByRole(User.Role.MEMBER));
    }

    @DeleteMapping("/members/{id}")
    @Operation(summary = "Deactivate a member account")
    public ResponseEntity<Map<String, String>> deactivateMember(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new com.library.exception.ResourceNotFoundException("User not found"));
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Member deactivated successfully."));
    }
}
