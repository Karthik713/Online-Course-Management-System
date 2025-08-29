package com.hr.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;   // ✅ Correct import
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hr.dto.LessonRequest;
import com.hr.dto.LessonResponse;
import com.hr.entity.Course;
import com.hr.entity.Lesson;
import com.hr.entity.User;
import com.hr.service.CourseService;
import com.hr.service.LessonService;
import com.hr.service.ProgressService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ProgressService progressService;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<LessonResponse>> getLessonsByCourse(@PathVariable Long courseId) {
        List<Lesson> lessons = lessonService.getLessonsByCourseId(courseId);
        List<LessonResponse> lessonResponses = lessons.stream()
                .map(LessonResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lessonResponses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonResponse> getLessonById(@PathVariable Long id, Authentication authentication) {
        Optional<Lesson> lessonOpt = lessonService.getLessonById(id);
        if (lessonOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Lesson lesson = lessonOpt.get();
        User user = (User) authentication.getPrincipal();

        if (user.getRole() == User.Role.STUDENT) {
            progressService.updateLastAccessed(user, lesson);
        }

        return ResponseEntity.ok(new LessonResponse(lesson));
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<LessonResponse> createLesson(@PathVariable Long courseId,
                                                       @Valid @RequestBody LessonRequest lessonRequest,
                                                       Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Optional<Course> courseOpt = courseService.getCourseById(courseId);

        if (courseOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Course course = courseOpt.get();

        if (!course.getInstructor().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
            return ResponseEntity.badRequest().build();
        }

        Lesson lesson = new Lesson(lessonRequest.getTitle(), lessonRequest.getContent(), course);
        lesson.setVideoUrl(lessonRequest.getVideoUrl());
        lesson.setOrder(lessonRequest.getOrder());

        Lesson savedLesson = lessonService.createLesson(lesson);
        return ResponseEntity.ok(new LessonResponse(savedLesson));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LessonResponse> updateLesson(@PathVariable Long id,
                                                       @Valid @RequestBody LessonRequest lessonRequest,
                                                       Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Optional<Lesson> lessonOpt = lessonService.getLessonById(id);

        if (lessonOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Lesson lesson = lessonOpt.get();

        if (!lesson.getCourse().getInstructor().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
            return ResponseEntity.badRequest().build();
        }

        lesson.setTitle(lessonRequest.getTitle());
        lesson.setContent(lessonRequest.getContent());
        lesson.setVideoUrl(lessonRequest.getVideoUrl());
        lesson.setOrder(lessonRequest.getOrder());

        Lesson updatedLesson = lessonService.updateLesson(lesson);
        return ResponseEntity.ok(new LessonResponse(updatedLesson));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLesson(@PathVariable Long id, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Optional<Lesson> lessonOpt = lessonService.getLessonById(id);

        if (lessonOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Lesson lesson = lessonOpt.get();

        if (!lesson.getCourse().getInstructor().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
            return ResponseEntity.badRequest().build();
        }

        lessonService.deleteLesson(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{lessonId}/complete")
    public ResponseEntity<?> markLessonAsCompleted(@PathVariable Long lessonId, Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        if (user.getRole() != User.Role.STUDENT) {
            return ResponseEntity.badRequest().body("Only students can mark lessons as completed");
        }

        Optional<Lesson> lessonOpt = lessonService.getLessonById(lessonId);
        if (lessonOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        progressService.markLessonAsCompleted(user, lessonOpt.get());
        return ResponseEntity.ok().build();
    }
}
