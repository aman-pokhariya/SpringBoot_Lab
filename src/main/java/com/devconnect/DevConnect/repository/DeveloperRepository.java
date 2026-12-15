package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    @Override
    @EntityGraph(attributePaths = "skills")
    List<Developer> findAll();

    @EntityGraph(attributePaths = "skills")
    @Query("""
            SELECT DISTINCT d FROM Developer d JOIN d.skills s
            WHERE LOWER(s.name) = LOWER(:skillName)
            """)
    List<Developer> findDevelopersBySkill(@Param("skillName") String skill);
}
