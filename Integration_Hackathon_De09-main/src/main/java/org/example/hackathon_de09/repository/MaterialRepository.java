package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByNameContainingIgnoreCase(String name);

    Optional<Material> findByNameIgnoreCase(String name);

    @Query("SELECT m FROM Material m WHERE LOWER(m.materialGroup.name) LIKE LOWER(CONCAT('%', :groupName, '%'))")
    List<Material> findByMaterialGroupNameContainingIgnoreCase(@Param("groupName") String groupName);

    List<Material> findByMaterialGroupId(Long materialGroupId);
}
