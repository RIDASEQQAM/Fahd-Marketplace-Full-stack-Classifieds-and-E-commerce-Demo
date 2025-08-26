package ma.formations.fahdmarketplace.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable // Marks this class as an embeddable value type (used for composite keys)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserFavoriteAnnonceId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "annonce_id", nullable = false)
    private Long annonceId;

    // --- Override equals() and hashCode() ---
    // These are essential for JPA to correctly identify and manage entities
    // with composite primary keys. Lombok's @Data usually generates these,
    // but it's good practice to be explicit when dealing with IDs.

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserFavoriteAnnonceId that = (UserFavoriteAnnonceId) o;
        return Objects.equals(userId, that.userId) &&
                Objects.equals(annonceId, that.annonceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, annonceId);
    }

    public UserFavoriteAnnonceId() {
    }

    public UserFavoriteAnnonceId(Long userId, Long annonceId) {
        this.userId = userId;
        this.annonceId = annonceId;
    }
}