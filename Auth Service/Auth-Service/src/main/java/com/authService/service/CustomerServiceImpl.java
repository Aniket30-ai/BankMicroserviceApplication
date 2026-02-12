package com.authService.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.authService.dto.CustomerDto;
import com.authService.entity.Customer;
import com.authService.entity.Roles;
import com.authService.exception.CustomException;
import com.authService.repository.CustomerRepository;

@Service
public class CustomerServiceImpl implements UserDetailsService {

	@Autowired
	private CustomerRepository customerRepository;

	public String registerCustomer(CustomerDto customerDto) throws CustomException {
		// TODO Auto-generated method stub

		Optional<Customer> mobileNumber = customerRepository.findByMobileNumber(customerDto.getMobileNumber());

		if (mobileNumber.isPresent()) {
			throw new CustomException("Customer_Present");
		}

		Customer customer = new Customer();

		customer.setEmailId(customerDto.getEmailId());
		customer.setMobileNumber(customerDto.getMobileNumber());

		customer.setRole(Roles.User);
//		customer.setPassword(customerDto.getPassword());

		customer.setPassword(new BCryptPasswordEncoder().encode(customerDto.getPassword()));

		String newCustomerId = generateCustomerId();
//	        customer.setCustomerId(newCustomerId);

		customer.setCustomerId(newCustomerId);

		customerRepository.save(customer);
		return "User Added";
	}



	public Boolean checkUserExists(String emailId) throws CustomException {


		Optional<Customer> byEmailId = customerRepository.findByEmailId(emailId);


		if(byEmailId.isEmpty()){
			throw  new CustomException("Customer Not found");
		}

		return true;
	}



	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub

		Optional<Customer> byEmailId = customerRepository.findByEmailId(username);

		if (byEmailId.get().getPassword() == null) {
			throw new UsernameNotFoundException("Enter password not present in db");
		}

		if (byEmailId.get() == null) {
			throw new UsernameNotFoundException("User Not found this username");
		}

		Roles role = byEmailId.get().getRole();

		System.out.println(role);

		return new CustomUserDetails(byEmailId.get());
	}

	public CustomerDto login(String emailID, String password) throws CustomException {
		// TODO Auto-generated method stub

		System.out.println(emailID);
		Optional<Customer> byEmailId = customerRepository.findByEmailId(emailID);

		Customer customer = byEmailId.orElseThrow(() -> new CustomException("Invalid Email id"));

		String password2 = customer.getPassword();

		System.out.println(password2);
		if (!customer.getPassword().equals(password)) {
			throw new CustomException("Invalid Password");
		}

		CustomerDto customerDto = new CustomerDto();
		customerDto.setRole(customer.getRole());
		customerDto.setEmailId(customer.getEmailId());

		return customerDto;
	}

	private String generateCustomerId() {
		Optional<Customer> lastCustomer = customerRepository.findTopByOrderByIdDesc();

		int nextId = 1;
		if (lastCustomer.isPresent()) {
			String lastCustomerId = lastCustomer.get().getCustomerId(); // e.g., CH003
			if (lastCustomerId != null && lastCustomerId.startsWith("CH")) {
				String numericPart = lastCustomerId.substring(2); // remove 'CH'
				try {
					nextId = Integer.parseInt(numericPart) + 1;
				} catch (NumberFormatException e) {
					// log warning and use 1 as fallback
					nextId = 1;
				}
			}
		}

		return String.format("CH%03d", nextId); // CH001, CH0
	}

}
