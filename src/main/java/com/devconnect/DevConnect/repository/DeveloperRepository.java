package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Inherited from JpaRepository: save, findById, findAll, existsById, ...

    Optional<Developer> findByEmail(String email);

    /** Duplicate check on create: email OR phone already used. */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /** Duplicate checks on update: another developer (different id) already uses the value. */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    /**
     * Skill search (JPQL, parameter-bound). Case-insensitive on the skill name;
     * DISTINCT prevents the same developer appearing once per matching skill row.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);
}
