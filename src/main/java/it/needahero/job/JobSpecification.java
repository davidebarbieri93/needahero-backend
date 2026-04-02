package it.needahero.job;

import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class JobSpecification {

    private JobSpecification() {}

    public static Specification<JobRequest> withFilters(
            UUID categoryId, List<UUID> skillIds, String city, String province,
            Boolean remote, BigDecimal budgetMin, BigDecimal budgetMax,
            JobStatus status, String search) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (skillIds != null && !skillIds.isEmpty()) {
                Join<?, ?> skillsJoin = root.join("skills", JoinType.LEFT);
                predicates.add(skillsJoin.get("id").in(skillIds));
                query.distinct(true);
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.toLowerCase()));
            }
            if (province != null && !province.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("province")), province.toLowerCase()));
            }
            if (remote != null) {
                predicates.add(cb.equal(root.get("remote"), remote));
            }
            if (budgetMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("budgetMax"), budgetMin));
            }
            if (budgetMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("budgetMin"), budgetMax));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            } else {
                // Default: only show OPEN jobs in public search
                predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
