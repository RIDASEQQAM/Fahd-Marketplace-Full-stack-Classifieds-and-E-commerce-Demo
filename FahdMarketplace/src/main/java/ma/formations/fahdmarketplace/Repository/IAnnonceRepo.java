package ma.formations.fahdmarketplace.Repository;

import ma.formations.fahdmarketplace.Entity.Annonce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface IAnnonceRepo extends JpaRepository<Annonce, Long> {

    // Existing methods
    List<Annonce> findAllByOrderByDateCreationDesc();
    List<Annonce> findAllByVendeurId(Long userId);

    // Statistical methods for user analytics

    /**
     * Get total views for all annonces of a specific user
     * Note: This assumes you have a views field in your Annonce entity
     * If you don't have views tracking yet, you'll need to add it
     */
    @Query("SELECT COALESCE(SUM(a.views), 0) FROM Annonce a WHERE a.vendeur.id = :userId")
    Long getTotalViewsByVendeurId(@Param("userId") Long userId);

    /**
     * Get total likes for all annonces of a specific user
     * This counts the number of UserFavoriteAnnonce entries for the user's annonces
     */
    @Query("SELECT COUNT(f) FROM UserFavoriteAnnonce f WHERE f.annonce.vendeur.id = :userId")
    Long getTotalLikesByVendeurId(@Param("userId") Long userId);

    /**
     * Calculate total revenue for a user based on sold annonces
     * This assumes you have a way to track sales - either through order entities or status
     */
    @Query("SELECT COALESCE(SUM(a.prix), 0) FROM Annonce a WHERE a.vendeur.id = :userId AND a.statut = 'SOLD'")
    BigDecimal getTotalRevenueBySoldAnnonces(@Param("userId") Long userId);

    /**
     * Alternative revenue calculation if you have quantity sold tracking
     * This assumes you have a quantitySold field in your Annonce entity
     */
    @Query("SELECT COALESCE(SUM(a.prix * a.quantitySold), 0) FROM Annonce a WHERE a.vendeur.id = :userId")
    BigDecimal getTotalRevenueByQuantitySold(@Param("userId") Long userId);

    /**
     * Get average rating for a user's annonces
     * This assumes you have a rating system - either in Annonce entity or separate Review entity
     */
    @Query("SELECT COALESCE(AVG(a.rating), 0.0) FROM Annonce a WHERE a.vendeur.id = :userId AND a.rating IS NOT NULL")
    Double getAverageRatingByVendeurId(@Param("userId") Long userId);


    // Additional useful statistical methods

    /**
     * Count sold annonces for a user
     */
    @Query("SELECT COUNT(a) FROM Annonce a WHERE a.vendeur.id = :userId AND a.statut = 'SOLD'")
    Long countSoldAnnoncesByVendeurId(@Param("userId") Long userId);

    /**
     * Get most viewed annonce for a user
     */
    @Query("SELECT a FROM Annonce a WHERE a.vendeur.id = :userId ORDER BY a.views DESC LIMIT 1")
    Annonce getMostViewedAnnonceByVendeurId(@Param("userId") Long userId);


}