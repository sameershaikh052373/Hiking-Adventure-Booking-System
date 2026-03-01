package com.example.HikingAdventuresProject.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.HikingAdventuresProject.Entity.User;



public interface UserRepository extends JpaRepository<User,Integer> 
{
	
	 User findByUsernameAndPassword(String username,String password);
	 

	    User findByEmail(String email);
}
