package com.university_maintenance.university.repository;
import com.university_maintenance.university.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
