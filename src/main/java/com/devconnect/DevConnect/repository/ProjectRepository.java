package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Duplicate rule: one owner cannot have two projects with the same title (case-insensitive). */
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    /** Same rule for updates, ignoring the project being updated. */
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);

    /** Projects whose tech stack contains the skill (case-insensitive); DISTINCT avoids join duplicates. */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findByTechStackSkillName(@Param("skillName") String skillName);

    /** Projects a developer owns OR is a member of; DISTINCT avoids duplicate rows from the join. */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
