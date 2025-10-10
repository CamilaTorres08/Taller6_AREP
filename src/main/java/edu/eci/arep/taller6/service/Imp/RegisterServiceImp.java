package edu.eci.arep.taller6.service.Imp;

import edu.eci.arep.taller6.exception.ConflictException;
import edu.eci.arep.taller6.model.DTO.NewUserDTO;
import edu.eci.arep.taller6.model.DTO.UserDTO;
import edu.eci.arep.taller6.model.SystemUser;
import edu.eci.arep.taller6.repository.UserRepository;
import edu.eci.arep.taller6.service.RegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RegisterServiceImp implements RegisterService {
    private UserRepository userRepository;
    private PasswordEncoder encoder;

    @Autowired
    public RegisterServiceImp(UserRepository userRepository, PasswordEncoder enc) {
        this.userRepository = userRepository;
        this.encoder = enc;
    }

    /**
     * Register new user into the system
     * @param dto User data
     * @return new user
     */
    public NewUserDTO register(UserDTO dto){
        Optional<SystemUser> u = userRepository.findByUsername(dto.getUsername());
        if(u.isPresent()){
            throw new ConflictException("User already exists");
        }
        String encodedPassword = encoder.encode(dto.getPassword());
        SystemUser user = userRepository.save(new SystemUser(dto.getUsername(), encodedPassword));
        return new NewUserDTO(user.getId(), user.getUsername());
    }
}
