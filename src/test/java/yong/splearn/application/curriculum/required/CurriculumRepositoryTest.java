package yong.splearn.application.curriculum.required;

import static org.assertj.core.api.Assertions.assertThat;
import static yong.splearn.domain.curriculum.LessonContent.lesson;
import static yong.splearn.domain.curriculum.SectionContent.from;
import static yong.splearn.domain.curriculum.SectionContent.section;

import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import lombok.RequiredArgsConstructor;
import yong.splearn.domain.curriculum.Curriculum;
import yong.splearn.domain.curriculum.Lesson;
import yong.splearn.domain.curriculum.Section;
import yong.splearn.domain.curriculum.SectionContent;
import yong.splearn.support.test.BaseRepositoryTest;

@DataJpaTest
@RequiredArgsConstructor
class CurriculumRepositoryTest extends BaseRepositoryTest {
    final CurriculumRepository curriculumRepository;
    final LessonRepository lessonRepository;
    final SectionRepository sectionRepository;

    @Test
    void saveAndFindById() {
        Long curriculumId = saveCurriculum();

        Statistics statistics = prepareStatistics();

        Curriculum found = curriculumRepository.findById(curriculumId).orElseThrow();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);

        assertThat(found.getId()).isEqualTo(curriculumId);

        found.allLessons();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(4);
    }

    @Test
    void saveAndFindWithSectionsById() {
        Long curriculumId = saveCurriculum();

        Statistics statistics = prepareStatistics();

        Curriculum found = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);

        assertThat(found.getId()).isEqualTo(curriculumId);

        found.allLessons();

        assertThat(from(found)).containsExactly(
                section("s1", lesson("l1"), lesson("l2")),
                section("s2", lesson("l3"))
        );

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void removeLesson() {
        Long curriculumId = saveCurriculum();
        Curriculum curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();

        Lesson lesson = curriculum.removeLesson(0, 0);
        lessonRepository.delete(lesson);

        curriculumRepository.save(curriculum);

        entityManager.flush();
        entityManager.clear();

        curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();

        assertThat(from(curriculum)).containsExactly(
                section("s1", lesson("l2")),
                section("s2", lesson("l3"))
        );
    }

    @Test
    void removeSection() {
        Long curriculumId = saveCurriculum();
        Curriculum curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();

        Section section = curriculum.removeSection(0);

        sectionRepository.delete(section);

        entityManager.flush();
        entityManager.clear();

        curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();
        assertThat(SectionContent.from(curriculum)).containsExactly(
                section("s2", lesson("l1"), lesson("l2"), lesson("l3"))
        );
    }

    @Test
    void moveLesson() {
        Long curriculumId = saveCurriculum();
        Curriculum curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();

        curriculum.moveLesson(0, 0, 1, 1);

        entityManager.flush();
        entityManager.clear();

        curriculum = curriculumRepository.findWithSectionsById(curriculumId).orElseThrow();
        assertThat(SectionContent.from(curriculum)).containsExactly(
                section("s1", lesson("l2")),
                section("s2", lesson("l3"), lesson("l1"))
        );
    }

    private Long saveCurriculum() {
        Curriculum curriculum = new Curriculum(prepareCourse());

        curriculum = curriculumRepository.save(curriculum);
        curriculum.addSection("s1");
        curriculum.addLesson(0, "l1");
        curriculum.addLesson(0, "l2");
        curriculum.addSection("s2");
        curriculum.addLesson(1, "l3");

        entityManager.flush();
        entityManager.clear();
        return curriculum.getId();
    }
}