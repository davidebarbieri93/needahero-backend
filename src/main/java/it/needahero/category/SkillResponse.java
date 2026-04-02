package it.needahero.category;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class SkillResponse {
    private UUID id;
    private String name;
    private UUID categoryId;

    public static SkillResponse from(Skill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .categoryId(skill.getCategory().getId())
                .build();
    }
}
