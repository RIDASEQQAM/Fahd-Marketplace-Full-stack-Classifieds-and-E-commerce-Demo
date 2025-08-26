package ma.formations.fahdmarketplace.Repository;

import ma.formations.fahdmarketplace.Entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IProduitRepo extends JpaRepository<Produit, Long> {

    // Find products by seller/vendeur
    List<Produit> findByVendeurId(Long vendeurId, Pageable pageable);

    // Find products by category
    List<Produit> findByCategorieId(Long categorieId, Pageable pageable);

    // Search products by name (case insensitive)
    @Query("SELECT p FROM Produit p WHERE LOWER(p.nom) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Produit> findByNomContainingIgnoreCase(@Param("query") String query, Pageable pageable);

    // Search products with filters
    @Query("SELECT p FROM Produit p WHERE " +
            "(:search IS NULL OR LOWER(p.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:categoryId IS NULL OR p.categorie.id = :categoryId)")
    Page<Produit> searchProducts(@Param("search") String search,
                                 @Param("categoryId") Long categoryId,
                                 Pageable pageable);

    // Get latest products
    List<Produit> findTop10ByOrderByIdDesc();

    // Count products by vendeur
    long countByVendeurId(Long vendeurId);

    // Check if user owns product
    @Query("SELECT COUNT(p) > 0 FROM Produit p WHERE p.id = :productId AND p.vendeur.id = :userId")
    boolean existsByIdAndVendeurId(@Param("productId") Long productId, @Param("userId") Long userId);
}