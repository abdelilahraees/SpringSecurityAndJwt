package com.kida.springsecuritywithjwt.service;

import com.kida.springsecuritywithjwt.dao.UserAccountRepo;
import com.kida.springsecuritywithjwt.entity.UserAccount;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailsServiceImp implements UserDetailsService {

    private UserAccountRepo userAccountRepo;


    public UserDetailsServiceImp(UserAccountRepo userAccountRepo) {
        this.userAccountRepo = userAccountRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserAccount> userAccount = this.userAccountRepo.findByUsername(username);
        if (userAccount.isEmpty()) {
            throw new BadCredentialsException("Invalid username or password");
        }
        return User.builder().username(userAccount.get().getUsername()).authorities(userAccount.get().getAuthorities()).password(userAccount.get().getPassword()).build();
    }
}
