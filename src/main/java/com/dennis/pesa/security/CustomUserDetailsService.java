package com.dennis.pesa.security;


import com.dennis.pesa.exceptions.NotFoundException;
import com.dennis.pesa.models.Roles;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details by phone number: {}", username);
        UserEntity user = userRepository.findByPhoneNumber(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        log.debug("User details loaded: userId={}, rolesCount={}", user.getId(), user.getRoles() == null ? 0 : user.getRoles().size());

        return new User(user.getPhoneNumber(), user.getPassword() != null ? user.getPassword() : "", mapRolesToAuthorities(user.getRoles()));
    }

    private Collection<GrantedAuthority> mapRolesToAuthorities(List<Roles> roles) {
        return roles.stream().map(role -> new SimpleGrantedAuthority(role.getName())).collect(Collectors.toList());
    }
}
