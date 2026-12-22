package com.example.stand_up_app.security;

import com.example.stand_up_app.model.Utilizator;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Ii spune lui Spring Security de unde ia contul, hash-ul parolei si rolul. */
@Service
public class ServiciuAutentificare implements UserDetailsService {

    private final UtilizatorRepository utilizatorRepo;

    public ServiciuAutentificare(UtilizatorRepository utilizatorRepo) {
        this.utilizatorRepo = utilizatorRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Utilizator utilizator = utilizatorRepo.gasesteDupaUsername(username);
        if (utilizator == null) {
            throw new UsernameNotFoundException("Utilizator inexistent");
        }
        return User.withUsername(utilizator.getUsername())
                .password(utilizator.getParola())
                .roles(utilizator.getRol())
                .build();
    }
}
