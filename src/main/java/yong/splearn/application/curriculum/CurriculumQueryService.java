package yong.splearn.application.curriculum;

import java.util.Optional;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.curriculum.provided.CurriculumFinder;
import yong.splearn.application.curriculum.required.CurriculumRepository;
import yong.splearn.domain.curriculum.Curriculum;
import yong.splearn.domain.curriculum.Lesson;
import yong.splearn.support.stereotype.ApplicationService;

@ApplicationService
@RequiredArgsConstructor
public class CurriculumQueryService implements CurriculumFinder {
    private final CurriculumRepository curriculumRepository;

    @Override
    public Curriculum find(Long curriculumId) {
        return this.curriculumRepository.findById(curriculumId).orElseThrow(() ->
                new IllegalArgumentException("커리큘럼을 찾을 수 없습니다. ID: " + curriculumId));
    }

    @Override
    public Curriculum findWithSections(Long curriculumId) {
        return this.curriculumRepository.findWithSectionsById(curriculumId).orElseThrow(
                () -> new IllegalArgumentException("커리큘럼을 찾을 수 없습니다. ID: " + curriculumId)
        );
    }

    @Override
    public Curriculum findByCourse(Long courseId) {
        return curriculumRepository.findByCourseId(courseId).orElseThrow(
                () -> new IllegalArgumentException("커리큘럼을 찾을 수 없습니다. CourseID: " + courseId));
    }

    @Override
    public Optional<Lesson> firstLesson(Long curriculumId) {
        return this.findWithSections(curriculumId).firstLesson();
    }

    @Override
    public Optional<Lesson> nextLesson(Long curriculumId, Long lessonId) {
        return this.findWithSections(curriculumId).nextLesson(lessonId);
    }
}
