package com.example.qcollect.profile.repository;

import com.example.qcollect.profile.entity.LoginActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoginActivityRepository
        extends JpaRepository<LoginActivity, UUID> {

    List<LoginActivity> findByUserIdOrderByLoginTimeDesc(
            UUID userId
    );

    /**
     * Returns every open session for the user. Login creates a new active row
     * without closing prior ones, so this may contain more than one result.
     */
    List<LoginActivity> findByUserIdAndActiveSessionTrue(
            UUID userId
    );

}