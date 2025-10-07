package edu.eci.arep.taller6.service;

import edu.eci.arep.taller6.model.DTO.NewUserDTO;
import edu.eci.arep.taller6.model.DTO.UserDTO;

public interface RegisterService {

    NewUserDTO register(UserDTO user);
}
