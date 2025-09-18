package com.meratodo.user_service.repository;

import com.meratodo.user_service.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
     UserProfile findByEmail(String email);
}
