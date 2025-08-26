// UtilisateurDTO.java - Simple user DTO without password
package ma.formations.fahdmarketplace.DTO;

import ma.formations.fahdmarketplace.Entity.Role;

public class UtilisateurDTO {
    private Long id;
    private String prenom;
    private String nom;
    private String adresse;
    private String telephone;
    private String email;
    private Role role;

    public UtilisateurDTO() {}

    public UtilisateurDTO(Long id, String prenom, String nom, String adresse, String telephone, String email) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}