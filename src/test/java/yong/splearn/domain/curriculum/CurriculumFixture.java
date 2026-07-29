package yong.splearn.domain.curriculum;

import yong.splearn.domain.course.CourseFixture;

public class CurriculumFixture {
    public static Curriculum createCurriCulum() {
        return new Curriculum(CourseFixture.createCourse());
    }
}
