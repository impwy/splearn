package yong.splearn.application.curriculum.required;

import org.springframework.data.repository.Repository;

import yong.splearn.domain.curriculum.Section;

public interface SectionRepository extends Repository<Section, Long> {
    void delete(Section section);
}
