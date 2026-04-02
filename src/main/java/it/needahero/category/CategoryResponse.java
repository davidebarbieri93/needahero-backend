package it.needahero.category;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CategoryResponse {
    private UUID id;
    private String name;
    private String description;
    private String iconUrl;
    private int sortOrder;
    private int skillCount;

    public static CategoryResponse from(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .sortOrder(category.getSortOrder())
                .skillCount(category.getSkills() != null ? category.getSkills().size() : 0)
                .build();
    }
}
