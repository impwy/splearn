package yong.splearn.application.curriculum;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.curriculum.provided.CurriculumCoordinator;
import yong.splearn.application.curriculum.provided.CurriculumFinder;
import yong.splearn.application.curriculum.required.CurriculumRepository;
import yong.splearn.application.curriculum.required.LessonRepository;
import yong.splearn.application.curriculum.required.SectionRepository;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.curriculum.Curriculum;
import yong.splearn.domain.curriculum.InvalidCurriculumException;
import yong.splearn.domain.curriculum.Lesson;
import yong.splearn.domain.curriculum.Section;
import yong.splearn.support.stereotype.ValidatedApplicationService;

@ValidatedApplicationService
@RequiredArgsConstructor
public class CurriculumModifyService implements CurriculumCoordinator {
    private final CurriculumRepository curriculumRepository;
    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;
    private final CurriculumFinder curriculumFinder;

    @Override
    public Long createCurriculum(Course course) {
        Curriculum curriculum = new Curriculum(course);

        return curriculumRepository.save(curriculum).getId();
    }

    @Override
    public Curriculum addSection(Long curriculumId, String title) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.addSection(title);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum addSection(Long curriculumId, int sectionIndex, String title) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.addSection(sectionIndex, title);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum addLesson(Long curriculumId, int sectionIndex, String title) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.addLesson(sectionIndex, title);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum updateSectionTitle(Long curriculumId, int sectionIndex, String title) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.updateSectionTitle(sectionIndex, title);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum updateLessonTitle(Long curriculumId, int sectionIndex, int lessonIndex, String title) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.updateLessonTitle(sectionIndex, lessonIndex, title);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum removeSection(Long curriculumId, int sectionIndex) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        Section section = curriculum.removeSection(sectionIndex);
        sectionRepository.delete(section);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum removeLesson(Long curriculumId, int sectionIndex, int lessonIndex) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        Lesson lesson = curriculum.removeLesson(sectionIndex, lessonIndex);
        lessonRepository.delete(lesson);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public Curriculum moveLesson(Long curriculumId, int fromSectionIndex, int fromLessonIndex,
                                 int toSectionIndex, int toLessonIndex) {
        Curriculum curriculum = curriculumFinder.find(curriculumId);

        curriculum.moveLesson(fromSectionIndex, fromLessonIndex, toSectionIndex, toLessonIndex);

        return curriculumRepository.save(curriculum);
    }

    @Override
    public void validate(Long courseId) throws InvalidCurriculumException {
        Curriculum curriculum = curriculumFinder.findByCourse(courseId);

        curriculum.validate();
    }
}
