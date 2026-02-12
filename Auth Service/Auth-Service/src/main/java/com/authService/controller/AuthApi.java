package com.authService.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import com.authService.Utility.JwtUtil;
import com.authService.dto.AuthRequest;
import com.authService.dto.CustomerDto;
import com.authService.exception.CustomException;
import com.authService.service.CustomerServiceImpl;

@RestController
@RequestMapping("/auth")
public class AuthApi {

	
	
	    @Autowired
	    private CustomerServiceImpl customerServiceImpl;

	    @Autowired
	    private AuthenticationManager authenticationManager;
	    
	    
		@Autowired
		private JwtUtil jwtUtil;
	    

		@PostMapping("/register")
		public ResponseEntity<String> registerCustomer(@RequestBody CustomerDto customerDto) throws CustomException {

			String registerCustomer = customerServiceImpl.registerCustomer(customerDto);

			return new ResponseEntity<String>(registerCustomer, HttpStatus.CREATED);
		}


	     @GetMapping("/user/{emailId}")
	     public ResponseEntity<Boolean> checkUserExists(@PathVariable String emailId) throws CustomException {

		  System.out.println(emailId);
		   Boolean userExists = customerServiceImpl.checkUserExists(emailId);
		   return new ResponseEntity<>(userExists,HttpStatus.OK);
	      }

	@GetMapping("/user/msg")
	public ResponseEntity<String> msg()  {


			String msg="Welcome Auth service";
//		System.out.println(emailId);
//		Boolean userExists = customerServiceImpl.checkUserExists(emailId);
		return new ResponseEntity<String>(msg,HttpStatus.OK);
	}



	    @PostMapping("/token")
	    public String getToken(@RequestBody AuthRequest authRequest) {
	        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
	        if (authenticate.isAuthenticated()) {
	        	
	        	String role = authenticate.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst()
	    				.orElse(null);
	            return jwtUtil.generateToken(authRequest.getUsername(),role);
	        } else {
	            throw new RuntimeException("invalid access");
	        }
	    }

	    @GetMapping("/validate")
	    public String validateToken(@RequestParam("token") String token) {
	    	
	   
	        jwtUtil.validateToken(token);
	        return "Token is valid";
	    }
}
