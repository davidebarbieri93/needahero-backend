package it.needahero.hero;

import it.needahero.user.HeroProfile;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class HeroSpecification {

    private HeroSpecification() {}

    public static Specification<HeroProfile> withFilters(
            UUID categoryId, List<UUID> skillIds, String city, String province,
            Double minRating, String search) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<?, ?> userJoin = root.join("user", JoinType.LEFT);

            if (skillIds != null && !skillIds.isEmpty()) {
                Join<?, ?> skillsJoin = root.join("skills", JoinType.LEFT);
                predicates.add(skillsJoin.get("id").in(skillIds));
                if (categoryId == null) {
                    query.distinct(true);
                }
            }
            if (categoryId != null) {
                Join<?, ?> skillsJoin = root.join("skills", JoinType.LEFT);
                predicates.add(cb.equal(skillsJoin.get("category").get("id"), categoryId));
                query.distinct(true);
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.toLowerCase()));
            }
            if (province != null && !province.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("province")), province.toLowerCase()));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), minRating));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(userJoin.get("firstName")), pattern),
                        cb.like(cb.lower(userJoin.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("headline")), pattern),
                        cb.like(cb.lower(root.get("bio")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
