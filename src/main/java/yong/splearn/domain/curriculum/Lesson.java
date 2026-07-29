package yong.splearn.domain.curriculum;

import static java.util.Objects.requireNonNull;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import yong.splearn.domain.AbstractEntity;

@Entity
@Getter
@ToString(callSuper = true, exclude = {"section"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lesson extends AbstractEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Section section;

    @Column(length = 200)
    private String title;

    Lesson(Section section, String title) {
        this.section = section;
        this.title = requireNonNull(title);
    }

    void updateTitle(String title) {
        this.title = requireNonNull(title);
    }

    void moveTo(Section section) {
        this.section = section;
    }
}
