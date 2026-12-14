
package com.siva.bank_api.service;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.dto.AdminUserDto;
import com.siva.bank_api.model.UserEntity;
import com.siva.bank_api.repository.UserRepository;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<AdminUserDto> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new AdminUserDto(
                        user.getUsername(),
                        user.getFullName()
                ))
                .toList();
    }
}
