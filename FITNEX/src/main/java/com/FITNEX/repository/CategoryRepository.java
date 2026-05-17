package com.FITNEX.repository;

import java.util.Locale;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.FITNEX.model.Category;
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Locale.Category> findByName(String name);
}
