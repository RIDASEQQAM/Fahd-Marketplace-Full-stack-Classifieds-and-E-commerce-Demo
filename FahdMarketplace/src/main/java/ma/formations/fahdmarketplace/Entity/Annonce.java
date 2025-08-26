package ma.formations.fahdmarketplace.Entity;

import jakarta.persistence.*; // Or javax.persistence.* depending on your Spring Boot version
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "annonces") // Maps to the 'annonces' table
@Data // Lombok annotation for getters, setters, toString, equals, hashCode
// Lombok for constructor with all arguments
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    private Long id;

    @Column(name = "titre", nullable = false, length = 255) // Title of the listing
    private String titre;

    @Column(name = "description", columnDefinition = "TEXT") // Description can be longer
    private String description;

    @Column(name = "prix", nullable = false, precision = 10, scale = 2) // Price with precision and scale
    private BigDecimal prix;

    @Column(name = "quantite_stock") // Optional: quantity in stock
    private Integer quantiteStock;

    @Column(name = "image_url") // URL of the product image
    private String imageUrl;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation; // Timestamp of creation

    @Column(name = "date_modification")
    private LocalDateTime dateModification; // Timestamp of last modification

    @Column(name = "statut", nullable = false, length = 50) // e.g., "ACTIVE", "SOLD", "PENDING"
    private String statut;

    // --- Relationships ---

    // Relationship with Utilisateur (Vendeur) - Many Annonces can belong to One Utilisateur
    @ManyToOne(fetch = FetchType.LAZY) // LAZY loading is generally preferred for performance
    @JoinColumn(name = "vendeur_id", nullable = false) // Foreign key column in the 'annonces' table
    private Utilisateur vendeur;

    // Relationship with Categorie - Many Annonces can belong to One Categorie
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    @Column(name = "views", nullable = false)
    private Long views = 0L; // Track number of views

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating; // Average rating (e.g., 4.50 out of 5.00)

    @Column(name = "rating_count")
    private Integer ratingCount = 0; // Number of ratings received

    @Column(name = "quantity_sold")
    private Integer quantitySold = 0; // Track how many units have been sold

    @Column(name = "last_viewed")
    private LocalDateTime lastViewed; // When was this annonce last viewed

    @Column(name = "is_featured")
    private Boolean isFeatured = false; // Premium listing flag

    @Column(name = "boost_expiry")
    private LocalDateTime boostExpiry; // When premium boost expires

// Add these methods to your existing Annonce class:

    /**
     * Increment view count
     */
    public void incrementViews() {
        this.views = (this.views == null ? 0L : this.views) + 1;
        this.lastViewed = LocalDateTime.now();
    }

    /**
     * Add a new rating and update average
     * @param newRating Rating value (1-5)
     */
    public void addRating(BigDecimal newRating) {
        if (newRating == null || newRating.compareTo(BigDecimal.ONE) < 0 || newRating.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new IllegalArgumentException("La note doit être entre 1 et 5");
        }

        if (this.rating == null) {
            this.rating = newRating;
            this.ratingCount = 1;
        } else {
            // Calculate new average: ((currentAvg * currentCount) + newRating) / (currentCount + 1)
            BigDecimal totalRating = this.rating.multiply(BigDecimal.valueOf(this.ratingCount));
            totalRating = totalRating.add(newRating);
            this.ratingCount++;
            this.rating = totalRating.divide(BigDecimal.valueOf(this.ratingCount), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

    /**
     * Record a sale
     * @param quantitySold Number of units sold
     */
    public void recordSale(Integer quantitySold) {
        if (quantitySold == null || quantitySold <= 0) {
            throw new IllegalArgumentException("La quantité vendue doit être positive");
        }

        this.quantitySold = (this.quantitySold == null ? 0 : this.quantitySold) + quantitySold;

        // Update stock if available
        if (this.quantiteStock != null) {
            this.quantiteStock = Math.max(0, this.quantiteStock - quantitySold);

            // Auto-update status if out of stock
            if (this.quantiteStock == 0) {
                this.statut = "SOLD";
            }
        }
    }

    /**
     * Check if this annonce is currently boosted/featured
     */
    public boolean isCurrentlyFeatured() {
        return this.isFeatured != null && this.isFeatured &&
                this.boostExpiry != null && this.boostExpiry.isAfter(LocalDateTime.now());
    }

    /**
     * Set featured status with expiry
     * @param featured Whether to feature this annonce
     * @param durationInDays How many days to feature (null for indefinite)
     */
    public void setFeaturedStatus(boolean featured, Integer durationInDays) {
        this.isFeatured = featured;
        if (featured && durationInDays != null) {
            this.boostExpiry = LocalDateTime.now().plusDays(durationInDays);
        } else {
            this.boostExpiry = null;
        }
    }

// Update your existing getters and setters or add these if not using Lombok:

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

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public LocalDateTime getBoostExpiry() {
        return boostExpiry;
    }

    public void setBoostExpiry(LocalDateTime boostExpiry) {
        this.boostExpiry = boostExpiry;
    }
    public Annonce() {

    }



    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
        this.statut = "ACTIVE"; // Default status
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }

    // --- Constructors and other methods (if not using Lombok Data) ---
    // If you don't use Lombok's @Data, you'll need to add:
    // - Public default constructor
    // - Constructor with all fields (or specific ones)
    // - Getters and setters for all fields
    // - equals() and hashCode() methods
    // - toString() method


    public Annonce(Long id, String titre, String description, BigDecimal prix, Integer quantiteStock, String imageUrl, LocalDateTime dateCreation, LocalDateTime dateModification, String statut, Utilisateur vendeur, Categorie categorie) {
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

    public Utilisateur getVendeur() {
        return vendeur;
    }

    public void setVendeur(Utilisateur vendeur) {
        this.vendeur = vendeur;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Boolean getFeatured() {
        return isFeatured;
    }

    public void setFeatured(Boolean featured) {
        isFeatured = featured;
    }
}