package com.university_maintenance.university.controller;

import com.university_maintenance.university.model.*;
import com.university_maintenance.university.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:4200",
        allowedHeaders = {"Content-Type", "X-User-Id"})
@RequiredArgsConstructor
public class ReportController {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;

    // Get All Reports
    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestHeader("X-User-Id") Long userId) {

        User current = userRepository.findById(userId).orElse(null);

        if (current == null)
            return ResponseEntity.status(401).body("User not found");

        // STAFF sees all reports
        if ("STAFF".equals(current.getRole())) {
            return ResponseEntity.ok(reportRepository.findAll());
        }

        // STUDENT sees his own reports
        return ResponseEntity.ok(reportRepository.findByUserId(userId));
    }

    // Create Report
    @PostMapping
    public ResponseEntity<?> save(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Report report) {

        User user = userRepository.findById(userId).orElse(null);

        Category category = report.getCategory() == null ? null :
                categoryRepository.findById(report.getCategory().getId())
                        .orElse(null);

        if (user == null || category == null)
            return ResponseEntity.badRequest()
                    .body("Invalid user or category");

        if (!"STUDENT".equals(user.getRole()))
            return ResponseEntity.status(403)
                    .body("Only students can create reports");

        report.setId(null);
        report.setUser(user);
        report.setCategory(category);
        report.setStatus("PENDING");

        return ResponseEntity.ok(reportRepository.save(report));
    }

    // Update Report
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Report data) {

        User current = userRepository.findById(userId).orElse(null);
        Report report = reportRepository.findById(id).orElse(null);

        if (current == null || report == null)
            return ResponseEntity.notFound().build();

        // STUDENT can update only his own report
        // STAFF can update any report
        if (!"STAFF".equals(current.getRole()) &&
                !report.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        if ("STAFF".equals(current.getRole())) {

            // STAFF can change report status
            if (data.getStatus() != null) {
                report.setStatus(data.getStatus());
            }

        } else {

            // STUDENT can edit report details
            report.setTitle(data.getTitle());
            report.setDescription(data.getDescription());
            report.setLocation(data.getLocation());

            if (data.getCategory() != null) {
                categoryRepository.findById(data.getCategory().getId())
                        .ifPresent(report::setCategory);
            }
        }

        return ResponseEntity.ok(reportRepository.save(report));
    }

    // Delete Report
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {

        User current = userRepository.findById(userId).orElse(null);
        Report report = reportRepository.findById(id).orElse(null);

        if (current == null || report == null)
            return ResponseEntity.notFound().build();

        // STAFF can delete any report
        // STUDENT can delete his own report
        if (!"STAFF".equals(current.getRole()) &&
                !report.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        commentRepository.deleteByReportId(id);
        reportRepository.delete(report);

        return ResponseEntity.ok().build();
    }
}