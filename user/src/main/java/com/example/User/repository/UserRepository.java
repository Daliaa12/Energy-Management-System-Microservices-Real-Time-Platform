package com.example.User.repository;

import com.example.User.model.AppUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<AppUser, Long> {
    Optional<AppUser> findByName(String name);
    Optional<AppUser> findByNameAndPassword(String name, String password);
}

