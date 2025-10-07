package edu.eci.arep.taller6.mapper;

import edu.eci.arep.taller6.model.DTO.PropertyDTO;
import edu.eci.arep.taller6.model.Property;

/**
 * Converts PropertyDto to Property
 */
public class PropertyMapper {
    public static Property toProperty(PropertyDTO dto){
        if(dto.getId() != null){
            return new Property(dto.getId(),dto.getAddress(),dto.getPrice(),dto.getSize(),dto.getDescription());
        }
        return new Property(dto.getAddress(),dto.getPrice(),dto.getSize(),dto.getDescription());
    }
}
