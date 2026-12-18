package com.university_maintenance.university.service;

import com.university_maintenance.university.model.Category;
import com.university_maintenance.university.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public List<Category> getAll() { return categoryRepository.findAll(); }
    public Category getById(Long id) { return categoryRepository.findById(id).orElse(null); }
    public Category save(Category category) { return categoryRepository.save(category); }
    public void delete(Long id) { categoryRepository.deleteById(id); }
}
