package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Session;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    @Query("select s from Session s join s.users u where u.id = ?1")
    Iterable<Session> findByUserId(Long userId);
}
