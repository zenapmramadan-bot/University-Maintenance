package com.university_maintenance.university.controller;

import com.university_maintenance.university.model.*;
import com.university_maintenance.university.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "http://localhost:4200",
        allowedHeaders = {"Content-Type", "X-User-Id"})
@RequiredArgsConstructor
public class CommentController {

    private final CommentRepository commentRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    // Get Comments By Report
    @GetMapping("/report/{reportId}")
    public ResponseEntity<?> getByReport(
            @PathVariable Long reportId,
            @RequestHeader("X-User-Id") Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        Report report = reportRepository.findById(reportId).orElse(null);

        if (user == null || report == null)
            return ResponseEntity.notFound().build();

        // STAFF can see comments on all reports
        // STUDENT can see comments on his own reports
        if (!"STAFF".equals(user.getRole()) &&
                (!"STUDENT".equals(user.getRole()) ||
                        !report.getUser().getId().equals(userId))) {

            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                commentRepository.findByReportId(reportId));
    }

    // STAFF Send Comment To Student
    @PostMapping
    public ResponseEntity<?> save(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Comment comment) {

        User user = userRepository.findById(userId).orElse(null);

        Report report = comment.getReport() == null ? null :
                reportRepository.findById(
                        comment.getReport().getId()).orElse(null);

        if (user == null || report == null)
            return ResponseEntity.badRequest()
                    .body("Invalid user or report");


        if (!"STAFF".equals(user.getRole()))
            return ResponseEntity.status(403)
                    .body("Only STAFF can send comments");

        comment.setId(null);
        comment.setUser(user);
        comment.setReport(report);

        return ResponseEntity.ok(commentRepository.save(comment));
    }

    // STAFF Update His Comment
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Comment data) {

        User user = userRepository.findById(userId).orElse(null);

        Comment comment = commentRepository.findById(id).orElse(null);

        if (user == null || comment == null)
            return ResponseEntity.notFound().build();

        // Only STAFF can update comments
        if (!"STAFF".equals(user.getRole()))
            return ResponseEntity.status(403).build();

        // STAFF can update only his own comments
        if (!comment.getUser().getId().equals(userId))
            return ResponseEntity.status(403).build();

        comment.setContent(data.getContent());

        return ResponseEntity.ok(commentRepository.save(comment));
    }

    // STAFF Delete His Comment
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        Comment comment = commentRepository.findById(id).orElse(null);

        if (user == null || comment == null)
            return ResponseEntity.notFound().build();

        // Only STAFF can delete comments
        if (!"STAFF".equals(user.getRole()))
            return ResponseEntity.status(403).build();

        // STAFF can delete only his own comments
        if (!comment.getUser().getId().equals(userId))
            return ResponseEntity.status(403).build();

        commentRepository.delete(comment);

        return ResponseEntity.ok().build();
    }
}