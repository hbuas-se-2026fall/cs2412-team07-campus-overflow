package com.campusoverflow.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseApplicationJpaRepository extends JpaRepository<CourseApplicationJpaEntity, Long> {
}
