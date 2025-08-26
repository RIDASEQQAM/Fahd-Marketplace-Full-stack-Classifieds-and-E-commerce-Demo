package ma.formations.fahdmarketplace.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO for Annonce (Listing) with Statistics Support
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnonceDTO {

    private Long id;
    private String titre;
    private String description;
    private BigDecimal prix;
    private Integer quantiteStock;
    private String imageUrl;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private String statut;

    // --- Related DTOs for Relationships ---
    // We often include simple DTOs or just IDs for related entities
    // to avoid deep nesting and infinite recursion in serialization.

    // Vendeur (User) information
    private UtilisateurDTO vendeur; // Or just Long vendeurId if you prefer

    // Categorie information
    private CategorieDTO categorie; // Or just Long categorieId

    // --- Statistics and Performance Fields ---
    private Long views; // Number of views
    private BigDecimal rating; // Average rating (e.g., 4.50 out of 5.00)
    private Integer ratingCount; // Number of ratings received
    private Integer quantitySold; // Track how many units have been sold
    private LocalDateTime lastViewed; // When was this annonce last viewed
    private Boolean isFeatured; // Premium listing flag
    private LocalDateTime boostExpiry; // When premium boost expires

    // --- Frontend Display Fields ---
    private String formattedPrix; // e.g., "150.00 DH"
    private String postedAgo;     // e.g., "Il y a 2 heures"
    private String categorieNom; // For simpler display in grids
    private String formattedRating; // e.g., "4.5/5 (12 avis)"
    private String viewsDisplay; // e.g., "1.2k vues"
    private Boolean isFavorite; // Whether current user has favorited this
    private Boolean isCurrentlyFeatured; // Computed field for featured status

    // Performance indicators
    private String popularityStatus; // e.g., "Trending", "Hot", "New"
    private Double engagementRate; // Views to likes ratio

    // You could also add a constructor that directly maps from the Entity
    public AnnonceDTO(Long id, String titre, BigDecimal prix, String imageUrl,
                      UtilisateurDTO vendeur, CategorieDTO categorie) {
        this.id = id;
        this.titre = titre;
        this.prix = prix;
        this.imageUrl = imageUrl;
        this.vendeur = vendeur;
        this.categorie = categorie;
    }



    public AnnonceDTO(Long id, String titre, String description, BigDecimal prix, Integer quantiteStock, String imageUrl, LocalDateTime dateCreation, LocalDateTime dateModification, String statut, UtilisateurDTO vendeur, CategorieDTO categorie, Long views, BigDecimal rating, Integer ratingCount, Integer quantitySold, LocalDateTime lastViewed, Boolean isFeatured, LocalDateTime boostExpiry, String formattedPrix, String postedAgo, String categorieNom, String formattedRating, String viewsDisplay, Boolean isFavorite, Boolean isCurrentlyFeatured, String popularityStatus, Double engagementRate) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
        this.imageUrl = imageUrl;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
        this.statut = statut;
        this.vendeur = vendeur;
        this.categorie = categorie;
        this.views = views;
        this.rating = rating;
        this.ratingCount = ratingCount;
        this.quantitySold = quantitySold;
        this.lastViewed = lastViewed;
        this.isFeatured = isFeatured;
        this.boostExpiry = boostExpiry;
        this.formattedPrix = formattedPrix;
        this.postedAgo = postedAgo;
        this.categorieNom = categorieNom;
        this.formattedRating = formattedRating;
        this.viewsDisplay = viewsDisplay;
        this.isFavorite = isFavorite;
        this.isCurrentlyFeatured = isCurrentlyFeatured;
        this.popularityStatus = popularityStatus;
        this.engagementRate = engagementRate;
    }

    public AnnonceDTO() {
    }

    // --- Utility Methods for Computed Fields ---

    /**
     * Get formatted rating string for display
     */
    public String getFormattedRating() {
        if (rating == null || ratingCount == null || ratingCount == 0) {
            return "Pas encore noté";
        }
        return String.format("%.1f/5 (%d avis)", rating.doubleValue(), ratingCount);
    }

    /**
     * Get formatted views string for display
     */
    public String getViewsDisplay() {
        if (views == null || views == 0) {
            return "Aucune vue";
        }

        if (views >= 1000000) {
            return String.format("%.1fM vues", views / 1000000.0);
        } else if (views >= 1000) {
            return String.format("%.1fk vues", views / 1000.0);
        } else {
            return views + " vue" + (views > 1 ? "s" : "");
        }
    }

    /**
     * Determine popularity status based on views and creation date
     */
    public String getPopularityStatus() {
        if (views == null) return null;

        long daysSinceCreation = java.time.temporal.ChronoUnit.DAYS.between(dateCreation, LocalDateTime.now());

        if (daysSinceCreation <= 1) {
            return "Nouveau";
        } else if (views > 1000 && daysSinceCreation <= 7) {
            return "Trending";
        } else if (views > 500) {
            return "Populaire";
        }

        return null;
    }

    /**
     * Check if currently featured (computed field)
     */
    public Boolean getIsCurrentlyFeatured() {
        return isFeatured != null && isFeatured &&
                boostExpiry != null && boostExpiry.isAfter(LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public Integer getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(Integer quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public UtilisateurDTO getVendeur() {
        return vendeur;
    }

    public void setVendeur(UtilisateurDTO vendeur) {
        this.vendeur = vendeur;
    }

    public CategorieDTO getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieDTO categorie) {
        this.categorie = categorie;
    }

    public Long getViews() {
        return views;
    }

    public void setViews(Long views) {
        this.views = views;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Integer ratingCount) {
        this.ratingCount = ratingCount;
    }

    public Integer getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(Integer quantitySold) {
        this.quantitySold = quantitySold;
    }

    public LocalDateTime getLastViewed() {
        return lastViewed;
    }

    public void setLastViewed(LocalDateTime lastViewed) {
        this.lastViewed = lastViewed;
    }

    public Boolean getFeatured() {
        return isFeatured;
    }

    public void setFeatured(Boolean featured) {
        isFeatured = featured;
    }

    public LocalDateTime getBoostExpiry() {
        return boostExpiry;
    }

    public void setBoostExpiry(LocalDateTime boostExpiry) {
        this.boostExpiry = boostExpiry;
    }

    public String getFormattedPrix() {
        return formattedPrix;
    }

    public void setFormattedPrix(String formattedPrix) {
        this.formattedPrix = formattedPrix;
    }

    public String getPostedAgo() {
        return postedAgo;
    }

    public void setPostedAgo(String postedAgo) {
        this.postedAgo = postedAgo;
    }

    public String getCategorieNom() {
        return categorieNom;
    }

    public void setCategorieNom(String categorieNom) {
        this.categorieNom = categorieNom;
    }

    public void setFormattedRating(String formattedRating) {
        this.formattedRating = formattedRating;
    }

    public void setViewsDisplay(String viewsDisplay) {
        this.viewsDisplay = viewsDisplay;
    }

    public Boolean getFavorite() {
        return isFavorite;
    }

    public void setFavorite(Boolean favorite) {
        isFavorite = favorite;
    }

    public Boolean getCurrentlyFeatured() {
        return isCurrentlyFeatured;
    }

    public void setCurrentlyFeatured(Boolean currentlyFeatured) {
        isCurrentlyFeatured = currentlyFeatured;
    }

    public void setPopularityStatus(String popularityStatus) {
        this.popularityStatus = popularityStatus;
    }

    public Double getEngagementRate() {
        return engagementRate;
    }

    public void setEngagementRate(Double engagementRate) {
        this.engagementRate = engagementRate;
    }
}