// ProduitDTO.java - Simple product DTO
package ma.formations.fahdmarketplace.DTO;

public class ProduitDTO {
    private Long id;
    private String nom;
    private String description;
    private double prix;
    private int quantiteStock;
    private String imageUrl;
    private CategorieDTO categorie;
    private UtilisateurDTO vendeur;

    public ProduitDTO() {}

    public ProduitDTO(Long id, String nom, String description, double prix, int quantiteStock,
                      String imageUrl, CategorieDTO categorie, UtilisateurDTO vendeur) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
        this.imageUrl = imageUrl;
        this.categorie = categorie;
        this.vendeur = vendeur;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public CategorieDTO getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieDTO categorie) {
        this.categorie = categorie;
    }

    public UtilisateurDTO getVendeur() {
        return vendeur;
    }

    public void setVendeur(UtilisateurDTO vendeur) {
        this.vendeur = vendeur;
    }
}