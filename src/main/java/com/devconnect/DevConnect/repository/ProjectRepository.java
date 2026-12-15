package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Override
    @EntityGraph(attributePaths = "members")
    List<Project> findAll();

    @Query("""
            select distinct p from Project p
            left join p.members m
            where p.owner.developerId = :developerId or m.developer.developerId = :developerId
            """)
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    // Projects have no direct skills collection. Match skills of the owner or any member.
    @Query("""
            select distinct p from Project p
            left join p.owner.skills ownerSkill
            left join p.members m
            left join m.developer memberDeveloper
            left join memberDeveloper.skills memberSkill
            where lower(ownerSkill.name) = lower(:skill) or lower(memberSkill.name) = lower(:skill)
            """)
    List<Project> findProjectsBySkill(@Param("skill") String skill);
}
