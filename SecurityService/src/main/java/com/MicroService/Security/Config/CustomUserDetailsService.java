package com.MicroService.Security.Config;



import com.MicroService.Security.Entity.User;
import com.MicroService.Security.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;


@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByUsername(username);

		return new org.springframework.security.core.userdetails.User(
				user.getUsername(),
				user.getPassword(),
				Collections.singleton(new SimpleGrantedAuthority(user.getRole()))
		);
	}
}
/*
	Spring Security requires a non-null collection of GrantedAuthority when building a UserDetails object.

	If it receives null, Spring’s internal authentication logic may fail silently, meaning:

	It doesn't throw a clear error

	Collections.emptyList()  // ✅ means "no roles, but still valid"
*/


/*
The exception bubbles up to Spring’s DispatcherServlet.

DispatcherServlet passes it to Spring Boot’s BasicErrorController.

Spring Boot generates a default JSON error response (if it’s a REST API).*/
