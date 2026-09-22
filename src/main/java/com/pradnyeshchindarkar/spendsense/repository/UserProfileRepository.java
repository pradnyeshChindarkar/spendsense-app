package com.pradnyeshchindarkar.spendsense.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;

public interface UserProfileRepository extends JpaRepository<UserProfileEntity,Long>{
    Optional<UserProfileEntity> findByEmail(String email);
    Optional<UserProfileEntity> findByActivationToken(String activationToken);

}
