package it.needahero.category;

import it.needahero.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final SkillRepository skillRepository;

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        List<CategoryResponse> categories = categoryRepository.findAllByOrderBySortOrderAsc()
                .stream().map(CategoryResponse::from).toList();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{categoryId}/skills")
    public ResponseEntity<List<SkillResponse>> listSkillsByCategory(@PathVariable UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id " + categoryId);
        }
        List<SkillResponse> skills = skillRepository.findByCategoryId(categoryId)
                .stream().map(SkillResponse::from).toList();
        return ResponseEntity.ok(skills);
    }
}
