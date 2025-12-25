package com.example.xmlprocessor.repository;

import com.example.xmlprocessor.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}