package com.campusoverflow.identity.infrastructure.persistence;

import com.campusoverflow.identity.domain.CourseApplication;
import com.campusoverflow.identity.domain.CourseApplicationRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class CourseApplicationRepositoryAdapter implements CourseApplicationRepository {

    private final CourseApplicationJpaRepository jpa;

    public CourseApplicationRepositoryAdapter(CourseApplicationJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<CourseApplication> findById(Long applicationId) {
        return jpa.findById(applicationId).map(CourseApplicationJpaEntity::toDomain);
    }

    @Override
    public void save(CourseApplication application) {
        jpa.save(new CourseApplicationJpaEntity(application));
    }
}
