package ma.formations.fahdmarketplace.Entity;

import jakarta.persistence.*; // Or javax.persistence.*
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable; // Needed for composite primary keys
import java.time.LocalDateTime;

// --- Entity for User's Favorites ---
// This entity links a User to an Annonce they have favorited.
// It's essentially a join table for a many-to-many relationship.

@Entity
@Table(name = "user_favorite_annonces") // Name of the join table in the database
@Data // Lombok for getters, setters, toString, etc.

public class UserFavoriteAnnonce {

    // --- Composite Primary Key ---
    // This entity uses a composite primary key consisting of the user and the announcement.
    // This ensures that a user cannot favorite the same announcement multiple times.

    @EmbeddedId // Indicates that this entity has an embedded composite primary key
    private UserFavoriteAnnonceId id;

    // --- Relationships ---

    // Many-to-One relationship with Utilisateur
    // Mapped by the 'userFavoriteAnnonces' field in the Utilisateur entity
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId") // Links this field to the 'userId' part of the composite key
    @JoinColumn(name = "user_id", nullable = false) // Foreign key column pointing to Utilisateur table
    private Utilisateur utilisateur;

    // Many-to-One relationship with Annonce
    // Mapped by the 'userFavoriteAnnonces' field in the Annonce entity
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("annonceId") // Links this field to the 'annonceId' part of the composite key
    @JoinColumn(name = "annonce_id", nullable = false) // Foreign key column pointing to Annonce table
    private Annonce annonce;

    // --- Optional: Add timestamp for when it was favorited ---
    @Column(name = "date_favorited")
    private java.time.LocalDateTime dateFavorited;

    @PrePersist
    protected void onCreate() {
        this.dateFavorited = java.time.LocalDateTime.now();
    }

    // --- Constructors and Setters/Getters ---
    // Lombok's @Data and @AllArgsConstructor handle most of this,
    // but you might need specific constructors or setters to manage the composite key and relationships.

    // Constructor to easily create the entity with associated user and annonce
    public UserFavoriteAnnonce(Utilisateur utilisateur, Annonce annonce) {
        this.utilisateur = utilisateur;
        this.annonce = annonce;
        this.id = new UserFavoriteAnnonceId(utilisateur.getId(), annonce.getId());
        // dateFavorited will be set by @PrePersist
    }

    public UserFavoriteAnnonce() {
    }

    public UserFavoriteAnnonce(UserFavoriteAnnonceId id, Utilisateur utilisateur, Annonce annonce, LocalDateTime dateFavorited) {
        this.id = id;
        this.utilisateur = utilisateur;
        this.annonce = annonce;
        this.dateFavorited = dateFavorited;
    }

    public UserFavoriteAnnonceId getId() {
        return id;
    }

    public void setId(UserFavoriteAnnonceId id) {
        this.id = id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }

    public LocalDateTime getDateFavorited() {
        return dateFavorited;
    }

    public void setDateFavorited(LocalDateTime dateFavorited) {
        this.dateFavorited = dateFavorited;
    }
}