package edu.eci.arep.taller6.service.Imp;

import edu.eci.arep.taller6.exception.NotFoundException;
import edu.eci.arep.taller6.model.SystemUser;
import edu.eci.arep.taller6.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailsServiceImp implements UserDetailsService {

    private UserRepository userRepository;

    @Autowired
    public UserDetailsServiceImp(UserRepository uRep){
        this.userRepository = uRep;
    }

    /**
     * Gets an existing user by username
     * @param username name of the user
     * @return the user if exist
     */
    public UserDetails loadUserByUsername(String username) {
        Optional<SystemUser> u = userRepository.findByUsername(username);
        if(!u.isPresent()){
            throw new NotFoundException("User not found");
        }
        SystemUser user = u.get();
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }
}
