package yong.splearn.application.course.provided;

import java.util.List;

import yong.splearn.domain.course.Course;

public interface CourseFinder {
    Course find(Long courseId);

    List<Course> findByTile(String keyword);

    List<Course> findByInstructor(Long instructorId);
}
