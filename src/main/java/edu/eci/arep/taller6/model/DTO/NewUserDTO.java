package edu.eci.arep.taller6.model.DTO;

public class NewUserDTO {

    String username;
    Long id;

    public NewUserDTO(Long id, String username){
        this.id = id;
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public Long getId() {
        return id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
