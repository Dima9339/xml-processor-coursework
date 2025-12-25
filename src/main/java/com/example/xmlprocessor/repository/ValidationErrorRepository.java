package com.example.xmlprocessor.repository;

import com.example.xmlprocessor.model.ValidationError;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationErrorRepository extends JpaRepository<ValidationError, Long> {
}