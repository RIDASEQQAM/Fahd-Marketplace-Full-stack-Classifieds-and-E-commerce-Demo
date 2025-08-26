package ma.formations.fahdmarketplace.Service;

import ma.formations.fahdmarketplace.DTO.AnnonceDTO;
import ma.formations.fahdmarketplace.DTO.CategorieDTO;
import ma.formations.fahdmarketplace.DTO.UtilisateurDTO;
import ma.formations.fahdmarketplace.Entity.Annonce;
import ma.formations.fahdmarketplace.Entity.Categorie;
import ma.formations.fahdmarketplace.Entity.UserFavoriteAnnonce; // Import the new entity

import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Repository.IAnnonceRepo;
import ma.formations.fahdmarketplace.Repository.ICategorieRepo;
import ma.formations.fahdmarketplace.Repository.IUserFavoriteAnnonce;

import ma.formations.fahdmarketplace.Repository.IUtilisateurRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnnonceService {

    @Autowired
    private IAnnonceRepo annonceRepo;

    @Autowired
    private IUtilisateurRepo utilisateurRepo;

    @Autowired
    private ICategorieRepo categorieRepo;

    @Autowired
    private IUserFavoriteAnnonce userFavoriteAnnonceRepo; // Inject the new repository

    // REMOVED: The in-memory 'userFavorites' map is no longer needed.

    // ==================== CREATE / UPDATE / DELETE ANNONCE ====================
    // (Your existing methods for createAnnonce, updateAnnonce, deleteAnnonce go here.
    // They should remain largely the same, ensuring they use annonceRepo correctly.)

    @Transactional
    public AnnonceDTO createAnnonce(AnnonceDTO annonceDTO) {
        if (annonceDTO == null || !StringUtils.hasText(annonceDTO.getTitre()) || annonceDTO.getPrix() == null || annonceDTO.getVendeur() == null || annonceDTO.getCategorie() == null) {
            throw new IllegalArgumentException("Les champs titre, prix, vendeur et catégorie sont requis.");
        }
        if (annonceDTO.getPrix().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif.");
        }

        Annonce annonce = mapToAnnonceEntity(annonceDTO);

        annonce.setDateCreation(LocalDateTime.now());
        annonce.setStatut("ACTIVE");

        Utilisateur vendeur = utilisateurRepo.findById(annonceDTO.getVendeur().getId())
                .orElseThrow(() -> new RuntimeException("Vendeur non trouvé avec l'ID: " + annonceDTO.getVendeur().getId()));
        annonce.setVendeur(vendeur);

        Categorie categorie = categorieRepo.findById(annonceDTO.getCategorie().getId())
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'ID: " + annonceDTO.getCategorie().getId()));
        annonce.setCategorie(categorie);

        Annonce savedAnnonce = annonceRepo.save(annonce);

        return mapToAnnonceDTO(savedAnnonce);
    }

    @Transactional
    public AnnonceDTO updateAnnonce(Long id, AnnonceDTO annonceDTO) {
        Annonce existingAnnonce = annonceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Annonce non trouvée avec l'ID: " + id));

        if (StringUtils.hasText(annonceDTO.getTitre())) {
            existingAnnonce.setTitre(annonceDTO.getTitre());
        }
        if (StringUtils.hasText(annonceDTO.getDescription())) {
            existingAnnonce.setDescription(annonceDTO.getDescription());
        }
        if (annonceDTO.getPrix() != null && annonceDTO.getPrix().compareTo(BigDecimal.ZERO) >= 0) {
            existingAnnonce.setPrix(annonceDTO.getPrix());
        } else if (annonceDTO.getPrix() != null && annonceDTO.getPrix().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif.");
        }
        if (annonceDTO.getQuantiteStock() != null) {
            existingAnnonce.setQuantiteStock(annonceDTO.getQuantiteStock());
        }
        if (StringUtils.hasText(annonceDTO.getImageUrl())) {
            existingAnnonce.setImageUrl(annonceDTO.getImageUrl());
        }
        if (StringUtils.hasText(annonceDTO.getStatut())) {
            existingAnnonce.setStatut(annonceDTO.getStatut());
        }
        if (annonceDTO.getCategorie() != null && annonceDTO.getCategorie().getId() != null) {
            Categorie categorie = categorieRepo.findById(annonceDTO.getCategorie().getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie non trouvée pour la mise à jour."));
            existingAnnonce.setCategorie(categorie);
        }

        existingAnnonce.setDateModification(LocalDateTime.now());

        Annonce updatedAnnonce = annonceRepo.save(existingAnnonce);

        return mapToAnnonceDTO(updatedAnnonce);
    }

    @Transactional
    public void deleteAnnonce(Long id) {
        if (!annonceRepo.existsById(id)) {
            throw new RuntimeException("Annonce non trouvée avec l'ID: " + id);
        }
        // Important: Before deleting an Annonce, you should also delete associated favorite entries
        // to maintain data integrity and avoid orphaned records or FK constraint issues.
        userFavoriteAnnonceRepo.deleteByAnnonceId(id); // Delete all favorites related to this annonce

        annonceRepo.deleteById(id);
    }

    // ==================== RETRIEVAL METHODS ====================
    // (Your existing retrieval methods like getAnnonceById, getAllAnnonces, getAnnoncesFeed, etc. go here.)
    // Ensure they map entities to DTOs correctly.

    public AnnonceDTO getAnnonceById(Long id) {
        Annonce annonce = annonceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Annonce non trouvée avec l'ID: " + id));
        return mapToAnnonceDTO(annonce);
    }

    public List<AnnonceDTO> getAllAnnonces() {
        List<Annonce> annonces = annonceRepo.findAll();
        return annonces.stream()
                .map(this::mapToAnnonceDTO)
                .collect(Collectors.toList());
    }

    public Page<AnnonceDTO> getAnnoncesFeed(String search, Long categoryId, Pageable pageable, Long userId) {
        // Implement using repository methods with specifications for efficiency
        // For now, using a simplified in-memory approach (not for production with large data)
        List<Annonce> allAnnonces = annonceRepo.findAll();

        List<Annonce> filteredAnnonces = allAnnonces.stream()
                .filter(annonce -> {
                    boolean matchesSearch = (search == null || search.isEmpty() ||
                            annonce.getTitre().toLowerCase().contains(search.toLowerCase()) ||
                            (annonce.getDescription() != null && annonce.getDescription().toLowerCase().contains(search.toLowerCase())));
                    boolean matchesCategory = (categoryId == null || annonce.getCategorie() == null || annonce.getCategorie().getId().equals(categoryId));
                    return matchesSearch && matchesCategory;
                })
                .collect(Collectors.toList());

        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int totalElements = filteredAnnonces.size();

        int fromIndex = Math.min(pageNumber * pageSize, totalElements);
        int toIndex = Math.min((pageNumber + 1) * pageSize, totalElements);

        List<AnnonceDTO> annonceDTOs = filteredAnnonces.subList(fromIndex, toIndex)
                .stream()
                .map(this::mapToAnnonceDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(annonceDTOs, pageable, totalElements);
    }

    public List<AnnonceDTO> getAnnoncesByVendeur(Long vendeurId, Pageable pageable) {
        // Idealmente, use repository method like: Page<Annonce> annoncesPage = annonceRepo.findByVendeurId(vendeurId, pageable);
        List<Annonce> annonces = annonceRepo.findAll(); // Replace with specific query
        List<AnnonceDTO> filteredDTOs = annonces.stream()
                .filter(a -> a.getVendeur() != null && a.getVendeur().getId().equals(vendeurId))
                .map(this::mapToAnnonceDTO)
                .collect(Collectors.toList());

        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int totalElements = filteredDTOs.size();
        int fromIndex = Math.min(pageNumber * pageSize, totalElements);
        int toIndex = Math.min((pageNumber + 1) * pageSize, totalElements);

        List<AnnonceDTO> pagedDTOs = filteredDTOs.subList(fromIndex, toIndex);
        return pagedDTOs;
    }

    public List<AnnonceDTO> getRecommendedAnnonces(Long userId, int limit) {
        List<Annonce> recentAnnonces = annonceRepo.findAllByOrderByDateCreationDesc(); // Assumes this method exists in IAnnonceRepo

        return recentAnnonces.stream()
                .limit(limit)
                .map(this::mapToAnnonceDTO)
                .collect(Collectors.toList());
    }

    // Method to count active listings for stats - might need a dedicated repository method
    public long countActiveAnnoncesByVendeur(Long userId) {
        // Example: Implement this in IAnnonceRepo:
        // long countByVendeurIdAndStatut(Long userId, String statut);
        // return annonceRepo.countByVendeurIdAndStatut(userId, "ACTIVE");
        // For now, a simple count of all by user (as placeholder)
        return annonceRepo.findAllByVendeurId(userId).size(); // Assumes findAllByVendeurId exists
    }


    // ==================== FAVORITES MANAGEMENT (USING REPOSITORY) ====================

    /**
     * Get the Set of Annonce IDs that a user has favorited.
     * @param userId The ID of the user.
     * @return A Set of Longs representing the IDs of favorited Annonces.
     */
    public Set<Long> getUserFavorites(Long userId) {
        // Fetch all favorite entries for the user from the database
        List<UserFavoriteAnnonce> favorites = userFavoriteAnnonceRepo.findByUtilisateur_Id(userId);
        // Extract the annonce IDs from these entries
        return favorites.stream()
                .map(fav -> fav.getAnnonce().getId()) // Get the ID of the favorited Annonce
                .collect(Collectors.toSet());
    }

    /**
     * Add an Annonce to a user's favorites.
     * @param userId The ID of the user.
     * @param annonceId The ID of the Annonce to favorite.
     */
    @Transactional
    public void addToFavorites(Long userId, Long annonceId) {
        // 1. Validate User and Annonce existence
        Utilisateur utilisateur = utilisateurRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé pour l'ajout aux favoris."));
        Annonce annonce = annonceRepo.findById(annonceId)
                .orElseThrow(() -> new RuntimeException("Annonce non trouvée pour l'ajout aux favoris."));

        // 2. Check if already favorited using the repository method
        if (userFavoriteAnnonceRepo.existsByUtilisateur_IdAndAnnonce_Id(userId, annonceId)) {
            // If already favorited, we can simply return or throw an exception indicating so.
            // For this example, we'll just return to avoid an error.
            return;
        }

        // 3. Create the UserFavoriteAnnonce entity
        UserFavoriteAnnonce favorite = new UserFavoriteAnnonce(utilisateur, annonce);
        // dateFavorited is set automatically by @PrePersist in the entity

        // 4. Save the favorite entry to the database
        userFavoriteAnnonceRepo.save(favorite);
    }

    /**
     * Remove an Annonce from a user's favorites.
     * @param userId The ID of the user.
     * @param annonceId The ID of the Annonce to unfavorite.
     */
    @Transactional
    public void removeFromFavorites(Long userId, Long annonceId) {
        // Use the repository method to delete directly by user and annonce IDs
        long deletedCount = userFavoriteAnnonceRepo.deleteByUtilisateur_IdAndAnnonce_Id(userId, annonceId);

        // Check if the favorite entry actually existed and was deleted
        if (deletedCount == 0) {
            // Throw an exception if the favorite entry wasn't found, indicating a potential issue
            throw new RuntimeException("Le favori spécifié n'a pas été trouvé pour l'utilisateur ou l'annonce.");
        }
    }

    // ==================== MAPPING METHODS (Entity <-> DTO) ====================
    // These methods are crucial for translating between your JPA entities and the DTOs.
    // Ensure they are comprehensive and handle all necessary fields and relationships.

    public AnnonceDTO mapToAnnonceDTO(Annonce annonce) {
        if (annonce == null) {
            return null;
        }
        AnnonceDTO annonceDTO = new AnnonceDTO();
        annonceDTO.setId(annonce.getId());
        annonceDTO.setTitre(annonce.getTitre());
        annonceDTO.setDescription(annonce.getDescription());
        annonceDTO.setPrix(annonce.getPrix());
        annonceDTO.setQuantiteStock(annonce.getQuantiteStock());
        annonceDTO.setImageUrl(annonce.getImageUrl());
        annonceDTO.setDateCreation(annonce.getDateCreation());
        annonceDTO.setDateModification(annonce.getDateModification());
        annonceDTO.setStatut(annonce.getStatut());

        // Map related entities to their DTOs
        if (annonce.getVendeur() != null) {
            annonceDTO.setVendeur(mapToUtilisateurDTO(annonce.getVendeur()));
        }
        if (annonce.getCategorie() != null) {
            annonceDTO.setCategorie(mapToCategorieDTO(annonce.getCategorie()));
        }

        // Add frontend-specific formatting
        annonceDTO.setFormattedPrix(annonce.getPrix() != null ? annonce.getPrix().toString() + " DH" : "N/A");
        if (annonce.getCategorie() != null) {
            annonceDTO.setCategorieNom(annonce.getCategorie().getNom());
        }
        // You might want to add a flag here like 'isFavorite' if you fetch favorite status
        // when listing items. This would require passing the userId to this method.
        // For example: annonceDTO.setIsFavorite(checkIfFavorite(annonce.getId(), userId));

        return annonceDTO;
    }

    public Annonce mapToAnnonceEntity(AnnonceDTO annonceDTO) {
        if (annonceDTO == null) {
            return null;
        }
        Annonce annonce = new Annonce();
        if (annonceDTO.getId() != null) {
            annonce.setId(annonceDTO.getId());
        }
        annonce.setTitre(annonceDTO.getTitre());
        annonce.setDescription(annonceDTO.getDescription());
        annonce.setPrix(annonceDTO.getPrix());
        annonce.setQuantiteStock(annonceDTO.getQuantiteStock());
        annonce.setImageUrl(annonceDTO.getImageUrl());
        annonce.setStatut(annonceDTO.getStatut());

        // Note: Relationships (vendeur, categorie) are typically managed by setting
        // the actual entity objects in the create/update methods, not directly from DTO mapping here,
        // unless the DTO contains the full related entity DTOs and you map those too.
        return annonce;
    }

    // Helper mapping for Utilisateur to UtilisateurDTO
    private UtilisateurDTO mapToUtilisateurDTO(Utilisateur user) {
        if (user == null) return null;
        UtilisateurDTO dto = new UtilisateurDTO();
        dto.setId(user.getId());
        dto.setPrenom(user.getPrenom());
        dto.setNom(user.getNom());
        dto.setEmail(user.getEmail());
        dto.setAdresse(user.getAdresse());
        dto.setTelephone(user.getTelephone());
        return dto;
    }

    // Helper mapping for Categorie to CategorieDTO
    private CategorieDTO mapToCategorieDTO(Categorie category) {
        if (category == null) return null;
        CategorieDTO dto = new CategorieDTO();
        dto.setId(category.getId());
        dto.setNom(category.getNom());
        dto.setDescription(category.getDescription());
        return dto;
    }

    // --- Utility method to check if an annonce is a favorite for a given user ---
    // This is useful if you want to include favorite status directly in the AnnonceDTO.
    // You would call this within mapToAnnonceDTO if you add an 'isFavorite' field to AnnonceDTO.
    private boolean checkIfFavorite(Long annonceId, Long userId) {
        if (userId == null || annonceId == null) {
            return false; // Cannot be a favorite if user or annonce is not specified
        }
        // Directly query the existence of the favorite record
        return userFavoriteAnnonceRepo.existsByUtilisateur_IdAndAnnonce_Id(userId, annonceId);
    }


    // Add these methods to your AnnonceService class

    /**
     * Get total views across all annonces for a specific user
     * @param userId The ID of the user/vendor
     * @return Total number of views
     */
    public Long getTotalViewsForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur ne peut pas être null");
        }

        // Validate user exists
        if (!utilisateurRepo.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        return annonceRepo.getTotalViewsByVendeurId(userId);
    }

    /**
     * Get total likes (favorites) across all annonces for a specific user
     * @param userId The ID of the user/vendor
     * @return Total number of likes/favorites
     */
    public Long getTotalLikesForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur ne peut pas être null");
        }

        // Validate user exists
        if (!utilisateurRepo.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        return annonceRepo.getTotalLikesByVendeurId(userId);
    }

    /**
     * Calculate total revenue for a user based on sold annonces
     * @param userId The ID of the user/vendor
     * @return Total revenue as BigDecimal
     */
    public BigDecimal getTotalRevenueForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur ne peut pas être null");
        }

        // Validate user exists
        if (!utilisateurRepo.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        // You can choose between these two approaches depending on your business logic:

        // Option 1: Revenue based on sold annonces (each annonce sold once at full price)
        BigDecimal revenue = annonceRepo.getTotalRevenueBySoldAnnonces(userId);

        // Option 2: Revenue based on quantity sold (if you track partial sales)
        // BigDecimal revenue = annonceRepo.getTotalRevenueByQuantitySold(userId);

        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    /**
     * Get average rating across all rated annonces for a specific user
     * @param userId The ID of the user/vendor
     * @return Average rating as Double (0.0 if no ratings)
     */
    public Double getAverageRatingForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("L'ID de l'utilisateur ne peut pas être null");
        }

        // Validate user exists
        if (!utilisateurRepo.existsById(userId)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId);
        }

        // Choose between these approaches based on your rating system:

        // Option 1: Ratings stored directly in Annonce entity
        Double averageRating = annonceRepo.getAverageRatingByVendeurId(userId);

        // Option 2: Ratings stored in separate Review entity
        // Double averageRating = annonceRepo.getAverageRatingFromReviewsByVendeurId(userId);

        return averageRating != null ? averageRating : 0.0;
    }

    /**
     * Get comprehensive statistics for a user
     * @param userId The ID of the user/vendor
     * @return Map containing all statistics
     */
    public Map<String, Object> getUserStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Basic counts
            stats.put("totalAnnonces", countActiveAnnoncesByVendeur(userId));
            stats.put("soldAnnonces", annonceRepo.countSoldAnnoncesByVendeurId(userId));

            // Performance metrics
            stats.put("totalViews", getTotalViewsForUser(userId));
            stats.put("totalLikes", getTotalLikesForUser(userId));
            stats.put("totalRevenue", getTotalRevenueForUser(userId));
            stats.put("averageRating", getAverageRatingForUser(userId));

            // Calculated metrics
            Long totalViews = (Long) stats.get("totalViews");
            Long totalAnnonces = (Long) stats.get("totalAnnonces");

            if (totalAnnonces > 0) {
                stats.put("averageViewsPerAnnonce", totalViews.doubleValue() / totalAnnonces.doubleValue());
            } else {
                stats.put("averageViewsPerAnnonce", 0.0);
            }

            // Success rate (sold vs total)
            Long soldAnnonces = (Long) stats.get("soldAnnonces");
            Long activeAnnonces = totalAnnonces;
            Long totalListings = soldAnnonces + activeAnnonces;

            if (totalListings > 0) {
                stats.put("successRate", (soldAnnonces.doubleValue() / totalListings.doubleValue()) * 100);
            } else {
                stats.put("successRate", 0.0);
            }

        } catch (Exception e) {
            // Log the error and return empty stats
            // logger.error("Error calculating user statistics for userId: " + userId, e);
            stats.put("error", "Erreur lors du calcul des statistiques");
        }

        return stats;
    }

    /**
     * Get performance insights for a user
     * @param userId The ID of the user/vendor
     * @return Map containing insights and recommendations
     */
    public Map<String, Object> getUserPerformanceInsights(Long userId) {
        Map<String, Object> insights = new HashMap<>();
        Map<String, Object> stats = getUserStatistics(userId);

        // Get most performed annonce
        Annonce mostViewed = annonceRepo.getMostViewedAnnonceByVendeurId(userId);
        if (mostViewed != null) {
            insights.put("bestPerformingAnnonce", mapToAnnonceDTO(mostViewed));
        }

        // Performance analysis
        Double averageRating = (Double) stats.get("averageRating");
        Long totalViews = (Long) stats.get("totalViews");
        Long totalLikes = (Long) stats.get("totalLikes");

        List<String> recommendations = new ArrayList<>();

        if (averageRating < 3.0) {
            recommendations.add("Améliorez la qualité de vos descriptions et images");
        }
        if (totalViews < 100) {
            recommendations.add("Optimisez vos titres pour améliorer la visibilité");
        }
        if (totalLikes < 10) {
            recommendations.add("Ajustez vos prix pour être plus compétitif");
        }

        insights.put("recommendations", recommendations);
        insights.put("statistics", stats);

        return insights;
    }
}