
package com.siva.bank_api.service;

import java.util.Locale;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.CustomerEntity;
import com.siva.bank_api.model.UserEntity;
import com.siva.bank_api.repository.CustomerRepository;
import com.siva.bank_api.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String register(
            String email,
            String phoneNumber,
            String username,
            String password) {

        email = email.trim().toLowerCase(Locale.ROOT);
        phoneNumber = phoneNumber.trim();
        username = username.trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        CustomerEntity customer = customerRepository
                .findByEmailAndPhoneNumber(email, phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer details do not match our records"
                ));

        if (userRepository.existsByCustomer_Id(customer.getId())) {
            throw new IllegalArgumentException(
                    "This customer already has an online banking login"
            );
        }

        UserEntity user = new UserEntity(
                username,
                passwordEncoder.encode(password),
                customer.getFullName(),
                customer.getEmail(),
                Set.of("USER")
        );

        user.setCustomer(customer);

        userRepository.save(user);

        return "Online banking registration successful";
    }
}
