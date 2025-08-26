package ma.formations.fahdmarketplace.Repository;

import ma.formations.fahdmarketplace.Entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICategorieRepo extends JpaRepository<Categorie, Long> {

    // Find category by name
    Categorie findByNom(String nom);

    // Get categories with product count
    @Query("SELECT c, COUNT(p) FROM Categorie c LEFT JOIN c.produits p GROUP BY c")
    List<Object[]> findCategoriesWithProductCount();
}
