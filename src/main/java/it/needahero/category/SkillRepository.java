package it.needahero.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SkillRepository extends JpaRepository<Skill, UUID> {
    List<Skill> findByCategoryId(UUID categoryId);
    List<Skill> findByIdIn(Set<UUID> ids);
}
