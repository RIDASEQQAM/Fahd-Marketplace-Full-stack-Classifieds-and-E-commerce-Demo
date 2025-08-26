package ma.formations.fahdmarketplace.Service;

import ma.formations.fahdmarketplace.DTO.CategorieDTO;
import ma.formations.fahdmarketplace.DTO.ProduitDTO;
import ma.formations.fahdmarketplace.DTO.UtilisateurDTO;
import ma.formations.fahdmarketplace.Entity.Categorie;
import ma.formations.fahdmarketplace.Entity.Produit;
import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Repository.ICategorieRepo;
import ma.formations.fahdmarketplace.Repository.IProduitRepo;
import ma.formations.fahdmarketplace.Repository.IUtilisateurRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProduitService {

    @Autowired
    IProduitRepo produitRepo;

    @Autowired
    IUtilisateurRepo utilisateurRepo;

    @Autowired
    ICategorieRepo categorieRepo;

    // Original methods
    public void saveproduit(Produit produit) {
        produitRepo.save(produit);
    }

    public void updateproduit(Produit produit, Long id) {
        produit.setId(id);
        produitRepo.save(produit);
    }

    public void deleteproduit(Long id) {
        produitRepo.deleteById(id);
    }

    // Enhanced methods for marketplace functionality

    /**
     * Create a new product
     */
    public ProduitDTO createProduct(String nom, String description, double prix,
                                    int quantite, String imageUrl, Long categorieId, Long vendeurId) {
        // Validate vendeur exists
        Optional<Utilisateur> vendeur = utilisateurRepo.findById(vendeurId);
        if (!vendeur.isPresent()) {
            throw new RuntimeException("Vendeur not found");
        }

        // Validate category exists
        Optional<Categorie> categorie = categorieRepo.findById(categorieId);
        if (!categorie.isPresent()) {
            throw new RuntimeException("Category not found");
        }

        Produit product = new Produit();
        product.setNom(nom);
        product.setDescription(description);
        product.setPrix(prix);
        product.setQuantiteStock(quantite);
        product.setImageUrl(imageUrl);
        product.setCategorie(categorie.get());
        product.setVendeur(vendeur.get());

        Produit savedProduct = produitRepo.save(product);
        return convertToProduitDTO(savedProduct);
    }

    /**
     * Update existing product - using Map for flexible updates
     */
    public ProduitDTO updateProduct(Long productId, String nom, String description,
                                    Double prix, Integer quantiteStock, String imageUrl, Long categorieId) {
        Optional<Produit> existingProduct = produitRepo.findById(productId);
        if (!existingProduct.isPresent()) {
            throw new RuntimeException("Product not found");
        }

        Produit product = existingProduct.get();

        // Update fields if provided
        if (nom != null && !nom.isEmpty()) {
            product.setNom(nom);
        }
        if (description != null) {
            product.setDescription(description);
        }
        if (prix != null) {
            product.setPrix(prix);
        }
        if (quantiteStock != null) {
            product.setQuantiteStock(quantiteStock);
        }
        if (imageUrl != null) {
            product.setImageUrl(imageUrl);
        }
        if (categorieId != null) {
            Optional<Categorie> categorie = categorieRepo.findById(categorieId);
            if (categorie.isPresent()) {
                product.setCategorie(categorie.get());
            }
        }

        Produit savedProduct = produitRepo.save(product);
        return convertToProduitDTO(savedProduct);
    }

    /**
     * Delete product
     */
    public void deleteProduct(Long productId) {
        produitRepo.deleteById(productId);
    }

    /**
     * Find product by ID
     */
    public ProduitDTO findById(Long id) {
        Optional<Produit> product = produitRepo.findById(id);
        return product.map(this::convertToProduitDTO).orElse(null);
    }

    /**
     * Get products by vendeur/seller
     */
    public List<ProduitDTO> getProductsByVendeur(Long vendeurId, Pageable pageable) {
        List<Produit> products = produitRepo.findByVendeurId(vendeurId, pageable);
        return products.stream().map(this::convertToProduitDTO).toList();
    }

    /**
     * Check if user owns the product
     */
    public boolean isProductOwner(Long productId, Long userId) {
        return produitRepo.existsByIdAndVendeurId(productId, userId);
    }

    /**
     * Search products with filters - returns paginated results
     */
    public Page<ProduitDTO> searchProducts(String search, Long categoryId, Pageable pageable) {
        Page<Produit> productsPage = produitRepo.searchProducts(search, categoryId, pageable);
        return productsPage.map(this::convertToProduitDTO);
    }

    /**
     * Search products by name
     */
    public List<ProduitDTO> searchProductsByName(String query, Pageable pageable) {
        List<Produit> products = produitRepo.findByNomContainingIgnoreCase(query, pageable);
        return products.stream().map(this::convertToProduitDTO).toList();
    }

    /**
     * Get products by category
     */
    public List<ProduitDTO> getProductsByCategory(Long categoryId, Pageable pageable) {
        List<Produit> products = produitRepo.findByCategorieId(categoryId, pageable);
        return products.stream().map(this::convertToProduitDTO).toList();
    }

    /**
     * Get recommended products (simplified - can be enhanced with ML)
     */
    public List<ProduitDTO> getRecommendedProducts(Long userId, int limit) {
        // Simple recommendation: latest products excluding user's own
        Pageable pageable = PageRequest.of(0, limit * 2); // Get more to filter
        Page<Produit> allProducts = produitRepo.findAll(pageable);

        List<ProduitDTO> recommended = new ArrayList<>();
        for (Produit product : allProducts.getContent()) {
            if (!product.getVendeur().getId().equals(userId) && recommended.size() < limit) {
                recommended.add(convertToProduitDTO(product));
            }
        }

        return recommended;
    }

    /**
     * Get latest products
     */
    public List<ProduitDTO> getLatestProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("id").descending());
        Page<Produit> page = produitRepo.findAll(pageable);
        return page.getContent().stream().map(this::convertToProduitDTO).toList();
    }

    /**
     * Get user statistics - using existing DTOs
     */
    public UtilisateurDTO getUserStats(Long userId) {
        Optional<Utilisateur> user = utilisateurRepo.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found");
        }

        // Just return user info - you can extend this later
        return convertToUtilisateurDTO(user.get());
    }

    /**
     * Add to favorites (simplified - just validate for now)
     */
    public void addToFavorites(Long userId, Long productId) {
        if (!utilisateurRepo.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        if (!produitRepo.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }
        // TODO: Implement favorites table/relationship
        System.out.println("Added product " + productId + " to favorites for user " + userId);
    }

    /**
     * Remove from favorites
     */
    public void removeFromFavorites(Long userId, Long productId) {
        // TODO: Implement favorites removal
        System.out.println("Removed product " + productId + " from favorites for user " + userId);
    }

    /**
     * Get user favorites
     */
    public List<ProduitDTO> getUserFavorites(Long userId) {
        // TODO: Implement favorites retrieval
        // For now, return empty list
        return new ArrayList<>();
    }

    /**
     * Get all products
     */
    public Page<ProduitDTO> getAllProducts(Pageable pageable) {
        Page<Produit> productsPage = produitRepo.findAll(pageable);
        return productsPage.map(this::convertToProduitDTO);
    }

    // Helper methods to convert entities to DTOs
    private ProduitDTO convertToProduitDTO(Produit product) {
        CategorieDTO categorieDTO = new CategorieDTO(
                product.getCategorie().getId(),
                product.getCategorie().getNom(),
                product.getCategorie().getDescription()
        );

        UtilisateurDTO vendeurDTO = new UtilisateurDTO(
                product.getVendeur().getId(),
                product.getVendeur().getPrenom(),
                product.getVendeur().getNom(),
                product.getVendeur().getAdresse(),
                product.getVendeur().getTelephone(),
                product.getVendeur().getEmail()
        );

        return new ProduitDTO(
                product.getId(),
                product.getNom(),
                product.getDescription(),
                product.getPrix(),
                product.getQuantiteStock(),
                product.getImageUrl(),
                categorieDTO,
                vendeurDTO
        );
    }

    private UtilisateurDTO convertToUtilisateurDTO(Utilisateur user) {
        return new UtilisateurDTO(
                user.getId(),
                user.getPrenom(),
                user.getNom(),
                user.getAdresse(),
                user.getTelephone(),
                user.getEmail()
        );
    }
}