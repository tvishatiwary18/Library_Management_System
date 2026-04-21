package com.library.config;

import com.library.entity.Book;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepo,
                               BookRepository bookRepo,
                               PasswordEncoder encoder) {
        return args -> {

            // ── Seed Admin ───────────────────────────────────────
            if (!userRepo.existsByEmail("admin@library.com")) {
                userRepo.save(User.builder()
                        .name("Admin User")
                        .email("admin@library.com")
                        .password(encoder.encode("admin123"))
                        .role(User.Role.ADMIN)
                        .active(true)
                        .build());
                System.out.println("✅ Admin seeded → admin@library.com / admin123");
            }

            // ── Seed Sample Member ───────────────────────────────
            if (!userRepo.existsByEmail("member@library.com")) {
                userRepo.save(User.builder()
                        .name("John Member")
                        .email("member@library.com")
                        .password(encoder.encode("member123"))
                        .role(User.Role.MEMBER)
                        .active(true)
                        .build());
                System.out.println("✅ Member seeded → member@library.com / member123");
            }

            // ── Seed Sample Books ────────────────────────────────
            if (bookRepo.count() == 0) {
                bookRepo.save(Book.builder().title("Clean Code").author("Robert C. Martin")
                        .isbn("9780132350884").category("Programming")
                        .publishedYear(2008).totalCopies(5).availableCopies(5)
                        .description("A handbook of agile software craftsmanship.").build());

                bookRepo.save(Book.builder().title("The Pragmatic Programmer").author("Andrew Hunt")
                        .isbn("9780201616224").category("Programming")
                        .publishedYear(1999).totalCopies(4).availableCopies(4)
                        .description("From journeyman to master.").build());

                bookRepo.save(Book.builder().title("Introduction to Algorithms").author("Thomas H. Cormen")
                        .isbn("9780262033848").category("Computer Science")
                        .publishedYear(2009).totalCopies(6).availableCopies(6)
                        .description("The definitive guide to algorithms.").build());

                bookRepo.save(Book.builder().title("Design Patterns").author("Gang of Four")
                        .isbn("9780201633610").category("Software Engineering")
                        .publishedYear(1994).totalCopies(3).availableCopies(3)
                        .description("Elements of reusable object-oriented software.").build());

                bookRepo.save(Book.builder().title("Spring Boot in Action").author("Craig Walls")
                        .isbn("9781617292545").category("Java")
                        .publishedYear(2016).totalCopies(4).availableCopies(4)
                        .description("Build Spring applications faster than ever.").build());

                bookRepo.save(Book.builder().title("React - The Complete Guide").author("Maximilian Schwarzmuller")
                        .isbn("9781234567890").category("Web Development")
                        .publishedYear(2022).totalCopies(5).availableCopies(5)
                        .description("Dive in and learn React from scratch.").build());

                bookRepo.save(Book.builder().title("Database System Concepts").author("Abraham Silberschatz")
                        .isbn("9780078022159").category("Database")
                        .publishedYear(2019).totalCopies(4).availableCopies(4)
                        .description("Comprehensive database textbook.").build());

                bookRepo.save(Book.builder().title("Computer Networks").author("Andrew S. Tanenbaum")
                        .isbn("9780132126953").category("Networking")
                        .publishedYear(2010).totalCopies(3).availableCopies(3)
                        .description("A top-down approach to networking.").build());

                System.out.println("✅ 8 sample books seeded.");
            }
        };
    }
}
