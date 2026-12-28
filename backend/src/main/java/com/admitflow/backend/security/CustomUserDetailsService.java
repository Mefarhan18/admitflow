package com.admitflow.backend.security;

import com.admitflow.backend.entity.Institution;
import com.admitflow.backend.entity.User;
import com.admitflow.backend.repository.InstitutionRepository;
import com.admitflow.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final InstitutionRepository institutionRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String[] parts = username.split("\\|", 2);

        if (parts.length != 2
                || parts[0].isBlank()
                || parts[1].isBlank()) {
            throw new UsernameNotFoundException("Invalid credentials");
        }

        String institutionCode = parts[0];
        String email = parts[1];

        Institution institution = institutionRepository
                .findByCode(institutionCode)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Invalid credentials"));

        User user = userRepository
                .findByEmailAndInstitution_Id(email, institution.getId())
                .orElseThrow(() ->
                    new UsernameNotFoundException("Invalid credentials"));

        return new StaffPrincipal(
                user.getId(),
                institution.getId(),
                username,
                user.getPasswordHash(),
                user.getRole().getName(),
                user.isActive() && institution.isActive()
        );
    }
}