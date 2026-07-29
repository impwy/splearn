package yong.splearn.application.curriculum.required;

import org.springframework.data.repository.Repository;

import yong.splearn.domain.curriculum.Lesson;

public interface LessonRepository extends Repository<Lesson, Long> {
    void delete(Lesson lesson);
}
