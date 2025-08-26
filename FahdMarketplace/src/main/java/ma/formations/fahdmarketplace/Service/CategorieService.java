package ma.formations.fahdmarketplace.Service;

import ma.formations.fahdmarketplace.DTO.CategorieDTO;
import ma.formations.fahdmarketplace.Entity.Categorie;
import ma.formations.fahdmarketplace.Repository.ICategorieRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategorieService {

    @Autowired
    ICategorieRepo categorieRepo;

    // Original methods
    public void savecategorie(Categorie categorie) {
        categorieRepo.save(categorie);
    }

    public void updatecategorie(Categorie categorie, Long id) {
        categorie.setId(id);
        categorieRepo.save(categorie);
    }

    public void deletecategorie(Long id) {
        categorieRepo.deleteById(id);
    }

    // Enhanced methods

    /**
     * Get all categories
     */
    public List<CategorieDTO> getAllCategories() {
        List<Categorie> categories = categorieRepo.findAll();
        return categories.stream().map(this::convertToCategorieDTO).toList();
    }

    /**
     * Find category by ID
     */
    public CategorieDTO findById(Long id) {
        Optional<Categorie> categorie = categorieRepo.findById(id);
        return categorie.map(this::convertToCategorieDTO).orElse(null);
    }

    /**
     * Find category by name
     */
    public CategorieDTO findByName(String nom) {
        Categorie categorie = categorieRepo.findByNom(nom);
        return categorie != null ? convertToCategorieDTO(categorie) : null;
    }

    /**
     * Check if category exists
     */
    public boolean existsById(Long id) {
        return categorieRepo.existsById(id);
    }

    /**
     * Create new category
     */
    public CategorieDTO createCategorie(String nom, String description) {
        Categorie categorie = new Categorie();
        categorie.setNom(nom);
        categorie.setDescription(description);

        Categorie savedCategorie = categorieRepo.save(categorie);
        return convertToCategorieDTO(savedCategorie);
    }

    // Helper method to convert entity to DTO
    private CategorieDTO convertToCategorieDTO(Categorie categorie) {
        return new CategorieDTO(
                categorie.getId(),
                categorie.getNom(),
                categorie.getDescription()
        );
    }
}