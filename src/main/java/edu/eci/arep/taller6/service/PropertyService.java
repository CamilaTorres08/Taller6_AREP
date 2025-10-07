package edu.eci.arep.taller6.service;

import edu.eci.arep.taller6.model.DTO.PropertyDTO;
import edu.eci.arep.taller6.model.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface PropertyService {
    List<Property> getAll();
    Property getById(Long id);
    Property save(PropertyDTO property);
    Property update(Long id, PropertyDTO property);
    void delete(Long id);
    Page<Property> getPaginatedProperties(String location, Double price, Double sizeProperty,Pageable pageable);
}
