package com.reservehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Users;

@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {

}