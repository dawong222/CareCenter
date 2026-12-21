package io.github.dawong222.carecenter.caregiver.repository;

import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaregiverRepository extends JpaRepository<Caregiver, Long> {}
