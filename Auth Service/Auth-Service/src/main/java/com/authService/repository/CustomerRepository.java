package com.authService.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.authService.entity.Customer;


public interface CustomerRepository extends CrudRepository<Customer, Long> {

	
	Optional<Customer> findByMobileNumber(Long mobileNumber);
	
	Optional<Customer> findByEmailId(String emailId);

	Optional<Customer> findByCustomerId(String customerId);

	Optional<Customer> findTopByOrderByIdDesc();
}
