package com.hr.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hr.entity.Course;
import com.hr.entity.Enrollment;
import com.hr.entity.User;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentAndCourse(User student, Course course);
    List<Enrollment> findByStudentAndActiveTrue(User student);
    List<Enrollment> findByCourseAndActiveTrue(Course course);
    boolean existsByStudentAndCourseAndActiveTrue(User student, Course course);
}
