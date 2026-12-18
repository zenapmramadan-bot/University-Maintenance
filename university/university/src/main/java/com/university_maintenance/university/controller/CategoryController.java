package com.university_maintenance.university.controller;
import com.university_maintenance.university.model.Category;
import com.university_maintenance.university.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryRepository categoryRepository;
    @GetMapping public List<Category> getAll() { return categoryRepository.findAll(); }
}

