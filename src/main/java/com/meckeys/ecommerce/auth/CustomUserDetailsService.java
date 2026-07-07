package com.meckeys.ecommerce.auth;

import com.meckeys.ecommerce.generated.tables.pojos.Roles;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import com.meckeys.ecommerce.repository.RoleRepository;
import com.meckeys.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    @Override
    public @NonNull UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid email or password."));

        Roles role =
                roleRepository.findByIdOrThrow(
                        user.getRoleId());

        return new CustomUserDetails(
                user,
                role.getName());
    }
}
