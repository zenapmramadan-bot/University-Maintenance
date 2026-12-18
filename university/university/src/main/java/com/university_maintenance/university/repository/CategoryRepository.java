package com.university_maintenance.university.repository;

import com.university_maintenance.university.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
