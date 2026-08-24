package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.MaterialGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialGroupRepository extends JpaRepository<MaterialGroup, Long> {
    Optional<MaterialGroup> findByNameIgnoreCase(String name);
    List<MaterialGroup> findByNameContainingIgnoreCase(String name);
}
