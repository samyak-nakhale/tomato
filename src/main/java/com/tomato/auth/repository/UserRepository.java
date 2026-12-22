package com.tomato.auth.repository;

import com.tomato.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query(value = "SELECT EXISTS(SELECT * FROM users WHERE email = :email)", nativeQuery = true)
    public boolean existsByEmail(String email);

    @Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
    public User findsByEmail(String email);
}
