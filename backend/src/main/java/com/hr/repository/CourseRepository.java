package com.hr.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hr.entity.Course;
import com.hr.entity.User;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructor(User instructor);
    List<Course> findByActiveTrue();
    
    @Query("SELECT c FROM Course c JOIN c.enrollments e WHERE e.student.id = :studentId AND e.active = true")
    List<Course> findEnrolledCoursesByStudentId(@Param("studentId") Long studentId);
    
    @Query("SELECT c FROM Course c WHERE c.active = true AND c.id NOT IN " +
           "(SELECT e.course.id FROM Enrollment e WHERE e.student.id = :studentId AND e.active = true)")
    List<Course> findAvailableCoursesForStudent(@Param("studentId") Long studentId);
}
