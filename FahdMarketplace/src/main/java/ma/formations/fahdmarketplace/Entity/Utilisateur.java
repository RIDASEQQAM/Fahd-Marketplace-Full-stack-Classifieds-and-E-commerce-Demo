package ma.formations.fahdmarketplace.Entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Utilisateur {
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Id
    private Long id;
    private String prenom;
    private String nom;
    private String adresse;
    private String telephone;
    private String email;
    private String password;
    private Role role;
    @OneToMany(mappedBy = "vendeur")
    private List<Produit> produits;


    public Utilisateur(Long id, String prenom, String nom, String adresse, String telephone, String email, String password, List<Produit> produits) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
        this.password = password;
        this.produits = produits;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Utilisateur() {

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<Produit> getProduits() {
        return produits;
    }

    public void setProduits(List<Produit> produits) {
        this.produits = produits;
    }
}
