package com.hr.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hr.entity.Course;
import com.hr.entity.Lesson;
import com.hr.repository.LessonRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class LessonService {
    @Autowired
    private LessonRepository lessonRepository;

    public List<Lesson> getLessonsByCourse(Course course) {
        return lessonRepository.findByCourseOrderByOrderAsc(course);
    }

    public List<Lesson> getLessonsByCourseId(Long courseId) {
        return lessonRepository.findByCourseId(courseId);
    }

    public Optional<Lesson> getLessonById(Long id) {
        return lessonRepository.findById(id);
    }

    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    public Lesson updateLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return lessonRepository.existsById(id);
    }
}