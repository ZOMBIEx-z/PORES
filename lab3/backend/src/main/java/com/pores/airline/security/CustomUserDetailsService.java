package com.pores.airline.security;

import com.pores.airline.dao.UserDao;
import com.pores.airline.domain.UserAccount;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserDao userDao;

    public CustomUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        UserAccount account = userDao.findByUsernameOrEmail(login.trim())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + login));
        return new UserPrincipal(account);
    }
}
