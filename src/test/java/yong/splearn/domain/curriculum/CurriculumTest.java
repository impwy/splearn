package yong.splearn.domain.curriculum;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static yong.splearn.domain.curriculum.LessonContent.lesson;
import static yong.splearn.domain.curriculum.SectionContent.section;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;

class CurriculumTest {
    @Test
    void create() {
        Course course = CourseFixture.createCourse();

        Curriculum curriculum = new Curriculum(course);

        assertThat(curriculum.getCourse()).isEqualTo(course);

        assertThatThrownBy(() -> new Curriculum(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void addSection() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();

        Section section = curriCulum.addSection("Section 1");

        assertThat(curriCulum.getSections()).containsExactly(section);
        assertThat(curriCulum.getSections()).extracting(Section::getTitle).containsExactly("Section 1");

        assertThatThrownBy(() -> curriCulum.addSection(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void addSectionWithIndex() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();

        Section section1 = curriCulum.addSection("Section 1");
        Section section2 = curriCulum.addSection("Section 2");

        assertThat(curriCulum.getSections()).containsExactly(section1, section2);

        Section section1_1 = curriCulum.addSection(1, "Section 1_1");

        assertThat(curriCulum.getSections()).containsExactly(section1, section1_1, section2);

        Section section3 = curriCulum.addSection(3, "Section 3");

        assertThat(curriCulum.getSections()).containsExactly(section1, section1_1, section2, section3);

        assertThatThrownBy(() -> curriCulum.addSection(5, "Fail"))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    void addLesson() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");

        Lesson l0 = curriCulum.addLesson(0, "L0");
        Lesson l1 = curriCulum.addLesson(0, "L1");

        assertThat(section0.getLessons()).containsExactly(l0, l1);

        Lesson l2 = curriCulum.addLesson(1, "L2");

        assertThat(section1.getLessons()).containsExactly(l2);
    }

    @Test
    void updateSectionTitle() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        curriCulum.addSection("Section 1");

        curriCulum.updateSectionTitle(0, "S0 Updated");

        assertThat(section0.getTitle()).isEqualTo("S0 Updated");

        curriCulum.updateSectionTitle(1, "S1 Updated");

        assertThat(curriCulum.getSections()).extracting(Section::getTitle)
                                            .containsExactly("S0 Updated", "S1 Updated");
    }

    @Test
    void updateLessonTitle() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l1 = curriCulum.addLesson(1, "L1");

        curriCulum.updateLessonTitle(0, 0, "L0_0 Udt");

        assertThat(l0_0.getTitle()).isEqualTo("L0_0 Udt");

        curriCulum.updateLessonTitle(1, 0, "L1 Udt");

        assertThat(l1.getTitle()).isEqualTo("L1 Udt");

        List<Lesson> lessons = curriCulum.allLessons();

        assertThat(lessons).extracting(Lesson::getTitle).containsExactly("L0_0 Udt", "L0_1", "L1 Udt");
    }

    @Test
    void removeLesson() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l1_0 = curriCulum.addLesson(1, "L1_0");
        Lesson l1_1 = curriCulum.addLesson(1, "L1_1");

        assertThat(curriCulum.allLessons()).extracting(Lesson::getTitle)
                                           .containsExactly("L0_0", "L0_1", "L1_0", "L1_1");

        curriCulum.removeLesson(0, 0);

        assertThat(curriCulum.allLessons()).extracting(Lesson::getTitle)
                                           .containsExactly("L0_1", "L1_0", "L1_1");

        curriCulum.removeLesson(1, 0);

        assertThat(curriCulum.allLessons()).extracting(Lesson::getTitle)
                                           .containsExactly("L0_1", "L1_1");
    }

    @Test
    void removeSection() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Section section2 = curriCulum.addSection("Section 2");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l1_0 = curriCulum.addLesson(1, "L1_0");
        Lesson l1_1 = curriCulum.addLesson(1, "L1_1");
        Lesson l2_0 = curriCulum.addLesson(2, "L2_0");
        Lesson l2_1 = curriCulum.addLesson(2, "L2_1");

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_0"), lesson("L0_1")),
                section("Section 1", lesson("L1_0"), lesson("L1_1")),
                section("Section 2", lesson("L2_0"), lesson("L2_1"))
        );

        curriCulum.removeSection(2);

        assertThat(curriCulum.getSections()).containsExactly(section0, section1);
        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_0"), lesson("L0_1")),
                section("Section 1", lesson("L1_0"), lesson("L1_1"), lesson("L2_0"), lesson("L2_1"))
        );

        curriCulum.removeSection(0);

        assertThat(curriCulum.getSections()).containsExactly(section1);
        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 1", lesson("L0_0"), lesson("L0_1"),
                        lesson("L1_0"), lesson("L1_1"), lesson("L2_0"), lesson("L2_1"))
        );

        assertThatThrownBy(() -> curriCulum.removeSection(0)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void moveLesson() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Section section2 = curriCulum.addSection("Section 2");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l0_2 = curriCulum.addLesson(0, "L0_2");
        Lesson l1_0 = curriCulum.addLesson(1, "L1_0");
        Lesson l1_1 = curriCulum.addLesson(1, "L1_1");
        Lesson l2_0 = curriCulum.addLesson(2, "L2_0");
        Lesson l2_1 = curriCulum.addLesson(2, "L2_1");

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_0"), lesson("L0_1"), lesson("L0_2")),
                section("Section 1", lesson("L1_0"), lesson("L1_1")),
                section("Section 2", lesson("L2_0"), lesson("L2_1"))
        );

        curriCulum.moveLesson(0, 0, 0, 1);

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_1"), lesson("L0_0"), lesson("L0_2")),
                section("Section 1", lesson("L1_0"), lesson("L1_1")),
                section("Section 2", lesson("L2_0"), lesson("L2_1"))
        );

        curriCulum.moveLesson(0, 2, 0, 0);

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_2"), lesson("L0_1"), lesson("L0_0")),
                section("Section 1", lesson("L1_0"), lesson("L1_1")),
                section("Section 2", lesson("L2_0"), lesson("L2_1"))
        );

        curriCulum.moveLesson(0, 1, 1, 2);

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_2"), lesson("L0_0")),
                section("Section 1", lesson("L1_0"), lesson("L1_1"), lesson("L0_1")),
                section("Section 2", lesson("L2_0"), lesson("L2_1"))
        );
        assertThat(l0_1.getSection()).isEqualTo(section1);

        curriCulum.moveLesson(2, 1, 0, 1);

        assertThat(SectionContent.from(curriCulum)).containsExactly(
                section("Section 0", lesson("L0_2"), lesson("L2_1"), lesson("L0_0")),
                section("Section 1", lesson("L1_0"), lesson("L1_1"), lesson("L0_1")),
                section("Section 2", lesson("L2_0"))
        );
        assertThat(l2_1.getSection()).isEqualTo(section0);
    }

    @Test
    void validate() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();

        assertThatThrownBy(() -> curriCulum.validate()).isInstanceOf(InvalidCurriculumException.class);

        curriCulum.addSection("Section 0");

        assertThatThrownBy(() -> curriCulum.validate()).isInstanceOf(InvalidCurriculumException.class);

        curriCulum.addLesson(0, "L0_0");

        curriCulum.validate();

        curriCulum.addSection("Section 1");
        curriCulum.addLesson(1, "L1_0");

        curriCulum.validate();

        curriCulum.removeLesson(1, 0);
        assertThatThrownBy(() -> curriCulum.validate()).isInstanceOf(InvalidCurriculumException.class);
    }

    @Test
    void firstLesson() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");

        assertThat(curriCulum.firstLesson()).isEmpty();

        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l1_0 = curriCulum.addLesson(1, "L1_0");
        Lesson l1_1 = curriCulum.addLesson(1, "L1_1");

        assertThat(curriCulum.firstLesson().orElseThrow()).isEqualTo(l0_0);
    }

    @Test
    void next() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        Lesson l0_2 = curriCulum.addLesson(1, "L0_2");

        Lesson lesson = curriCulum.firstLesson().orElseThrow();

        lesson = curriCulum.nextLesson(lesson).orElseThrow();
        assertThat(lesson).isEqualTo(l0_1);

        lesson = curriCulum.nextLesson(lesson).orElseThrow();
        assertThat(lesson).isEqualTo(l0_2);

        assertThat(curriCulum.nextLesson(lesson)).isEmpty();
    }

    @Test
    void nextId() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Section section1 = curriCulum.addSection("Section 1");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");
        assignId(l0_0, 10L);
        Lesson l0_1 = curriCulum.addLesson(0, "L0_1");
        assignId(l0_1, 11L);
        Lesson l0_2 = curriCulum.addLesson(1, "L0_2");
        assignId(l0_2, 12L);

        assertThat(curriCulum.nextLesson(10L).orElseThrow()).isEqualTo(l0_1);
    }

    @Test
    void unmodifiableSessionsAndLessons() {
        Curriculum curriCulum = CurriculumFixture.createCurriCulum();
        Section section0 = curriCulum.addSection("Section 0");
        Lesson l0_0 = curriCulum.addLesson(0, "L0_0");

        assertThatThrownBy(() -> curriCulum.getSections().add(new Section(curriCulum, "Fail")))
                .isInstanceOf(UnsupportedOperationException.class);

        Section section = curriCulum.getSections().getFirst();

        assertThatThrownBy(() -> section.getLessons().add(new Lesson(section, "Fail")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private void assignId(Lesson lesson, Long id) {
        ReflectionTestUtils.setField(lesson, "id", id);
    }
}