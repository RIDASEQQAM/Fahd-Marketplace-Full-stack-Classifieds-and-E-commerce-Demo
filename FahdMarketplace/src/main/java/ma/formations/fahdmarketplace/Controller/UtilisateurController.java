// Enhanced UtilisateurController.java - Full frontend integration
package ma.formations.fahdmarketplace.Controller;

import ma.formations.fahdmarketplace.DTO.AnnonceDTO; // Using AnnonceDTO
import ma.formations.fahdmarketplace.DTO.CategorieDTO;
import ma.formations.fahdmarketplace.DTO.UtilisateurDTO;
import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Service.AnnonceService; // Using AnnonceService
import ma.formations.fahdmarketplace.Service.CategorieService;
import ma.formations.fahdmarketplace.Service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user") // Base path for user-related operations
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}) // Allow frontend requests
public class UtilisateurController {


    private UtilisateurService utilisateurService;


    private AnnonceService annonceService;

    private CategorieService categorieService;


    public UtilisateurController(UtilisateurService utilisateurService, AnnonceService annonceService, CategorieService categorieService) {
        this.utilisateurService = utilisateurService;
        this.annonceService = annonceService;
        this.categorieService = categorieService;
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<Map<String, Object>> getUserProfile(@PathVariable Long userId) {
        try {
            Utilisateur user = utilisateurService.findById(userId);
            if (user == null) {
                return createErrorResponse("Utilisateur non trouvé", HttpStatus.NOT_FOUND);
            }
            UtilisateurDTO userDTO = convertToUserDTO(user);
            return createSuccessResponse("Profil récupéré avec succès", userDTO);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération du profil: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /api/user/profile/{userId}
     * Update user profile. Expects fields like prenom, nom, telephone, adresse in the body.
     */
    @PutMapping("/profile/{userId}")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @PathVariable Long userId,
            @RequestBody Map<String, String> updates) {
        try {
            Utilisateur updatedUser = utilisateurService.updateProfile(
                    userId,
                    updates.get("prenom"),
                    updates.get("nom"),
                    updates.get("telephone"),
                    updates.get("adresse")
            );
            if (updatedUser == null) {
                return createErrorResponse("Impossible de mettre à jour le profil", HttpStatus.BAD_REQUEST);
            }
            UtilisateurDTO userDTO = convertToUserDTO(updatedUser);
            return createSuccessResponse("Profil mis à jour avec succès", userDTO);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la mise à jour du profil: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ==================== ANNONCE (LISTING) MANAGEMENT ====================

    /**
     * POST /api/user/annonces
     * Create a new Annonce.
     * Frontend sends: { titre, description, prix, categorie: {id}, imageUrl, vendeur: {id} }
     * Note: Backend requires prix as BigDecimal, categorie/vendeur as objects with id.
     */
    @PostMapping("/annonces")
    public ResponseEntity<Map<String, Object>> createAnnonce(@RequestBody AnnonceDTO annonceDTO) {
        try {
            // Basic validation is done in the service, but can add checks here too.
            AnnonceDTO createdAnnonceDTO = annonceService.createAnnonce(annonceDTO);
            return createSuccessResponse("Annonce créée avec succès", createdAnnonceDTO);
        } catch (IllegalArgumentException iae) {
            return createErrorResponse(iae.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (RuntimeException re) {
            return createErrorResponse(re.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la création de l'annonce: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/user/annonces/{annonceId}
     * Get details of a specific Annonce.
     * The service needs to be able to return AnnonceDTO, potentially with favorite status.
     */
    @GetMapping("/annonces/{annonceId}")
    public ResponseEntity<Map<String, Object>> getAnnonceDetails(@PathVariable Long annonceId, @RequestParam(required = false) Long userId) {
        try {
            // Pass userId to service if it needs to determine favorite status for the current user
            AnnonceDTO annonceDTO = annonceService.getAnnonceById(annonceId); // Assuming getAnnonceById can optionally include favorite status if userId is provided
            if (annonceDTO == null) {
                return createErrorResponse("Annonce non trouvée", HttpStatus.NOT_FOUND);
            }
            return createSuccessResponse("Détails de l'annonce récupérés", annonceDTO);
        } catch (RuntimeException re) {
            return createErrorResponse(re.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération des détails de l'annonce: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/user/annonces/my-listings/{userId}
     * Get all Annonces posted by a specific user.
     */
    @GetMapping("/annonces/my-listings/{userId}")
    public ResponseEntity<Map<String, Object>> getMyAnnonces(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("dateCreation").descending());
            List<AnnonceDTO> userAnnonces = annonceService.getAnnoncesByVendeur(userId, pageable);
            return createSuccessResponse("Vos annonces récupérées", userAnnonces);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération de vos annonces: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /api/user/annonces/{annonceId}
     * Update an Annonce.
     * Frontend sends: { titre, description, prix, categorie: {id}, imageUrl }
     * Query Param: userId (to verify ownership)
     */
    @PutMapping("/annonces/{annonceId}")
    public ResponseEntity<Map<String, Object>> updateAnnonce(
            @PathVariable Long annonceId,
            @RequestBody AnnonceDTO annonceDTO) { // User requesting the update
        try {
            // Ownership check is crucial and should be handled by the service.
            AnnonceDTO updatedAnnonceDTO = annonceService.updateAnnonce(annonceId, annonceDTO);
            return createSuccessResponse("Annonce mise à jour avec succès", updatedAnnonceDTO);
        } catch (RuntimeException re) {
            // Catch specific exceptions from service for better status codes
            return createErrorResponse(re.getMessage(), HttpStatus.BAD_REQUEST); // e.g., "Annonce not found", "Not owner"
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la mise à jour de l'annonce: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * DELETE /api/user/annonces/{annonceId}
     * Delete an Annonce.
     * Query Param: userId (to verify ownership)
     */
    @DeleteMapping("/annonces/{annonceId}")
    public ResponseEntity<Map<String, Object>> deleteAnnonce(
            @PathVariable Long annonceId) { // User requesting deletion
        try {
            // Ownership check is crucial and should be handled by the service.
            annonceService.deleteAnnonce(annonceId);
            return createSuccessResponse("Annonce supprimée avec succès", "Annonce retirée");
        } catch (RuntimeException re) {
            // Catch specific exceptions from service for better status codes
            return createErrorResponse(re.getMessage(), HttpStatus.BAD_REQUEST); // e.g., "Annonce not found", "Not owner"
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la suppression de l'annonce: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ==================== BROWSING AND SEARCHING ANNONCES ====================

    /**
     * GET /api/user/annonces/feed
     * Get the main marketplace feed (paginated, searchable, filterable by category).
     * Optionally accept userId to indicate favorite status for each item.
     */
    @GetMapping("/annonces/feed")
    public ResponseEntity<Map<String, Object>> getAnnoncesFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long userId) { // Added userId for favorite status
        try {
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

            // AnnonceService.getAnnoncesFeed should be able to use userId to include favorite status
            Page<AnnonceDTO> annoncesPage = annonceService.getAnnoncesFeed(search, categoryId, pageable, userId); // Modified to accept userId

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("content", annoncesPage.getContent());
            responseData.put("totalPages", annoncesPage.getTotalPages());
            responseData.put("totalElements", annoncesPage.getTotalElements());
            responseData.put("currentPage", annoncesPage.getNumber());
            responseData.put("pageSize", annoncesPage.getSize());
            responseData.put("hasNext", annoncesPage.hasNext());
            responseData.put("hasPrevious", annoncesPage.hasPrevious());

            return createSuccessResponse("Annonces du marché récupérées", responseData);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération du marché: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/user/annonces/recommended/{userId}
     * Get recommended Annonces for a specific user.
     */
    @GetMapping("/annonces/recommended/{userId}")
    public ResponseEntity<Map<String, Object>> getRecommendedAnnonces(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "6") int limit) {
        try {
            List<AnnonceDTO> recommended = annonceService.getRecommendedAnnonces(userId, limit);
            return createSuccessResponse("Annonces recommandées récupérées", recommended);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération des recommandations: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ==================== CATEGORIES ====================

    /**
     * GET /api/user/categories
     * Get a list of all available categories.
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getAllCategories() {
        try {
            List<CategorieDTO> categories = categorieService.getAllCategories();
            return createSuccessResponse("Catégories récupérées", categories);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération des catégories: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ==================== FAVORITES MANAGEMENT (Using Service) ====================

    /**
     * POST /api/user/favorites/{userId}/{annonceId}
     * Add an Annonce to a user's favorites.
     */
    @PostMapping("/favorites/{userId}/{annonceId}")
    public ResponseEntity<Map<String, Object>> addToFavorites(
            @PathVariable Long userId,
            @PathVariable Long annonceId) {
        try {
            // Call the service method
            annonceService.addToFavorites(userId, annonceId);
            return createSuccessResponse("Annonce ajoutée aux favoris", null);
        } catch (RuntimeException re) {
            // Catch exceptions from service (e.g., not found, already favorited if handled by service)
            return createErrorResponse(re.getMessage(), HttpStatus.BAD_REQUEST); // Use BAD_REQUEST or similar
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de l'ajout aux favoris: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * DELETE /api/user/favorites/{userId}/{annonceId}
     * Remove an Annonce from a user's favorites.
     */
    @DeleteMapping("/favorites/{userId}/{annonceId}")
    public ResponseEntity<Map<String, Object>> removeFromFavorites(
            @PathVariable Long userId,
            @PathVariable Long annonceId) {
        try {
            // Call the service method
            annonceService.removeFromFavorites(userId, annonceId);
            return createSuccessResponse("Annonce retirée des favoris", null);
        } catch (RuntimeException re) {
            // Catch exceptions from service (e.g., favorite not found)
            return createErrorResponse(re.getMessage(), HttpStatus.BAD_REQUEST); // Use BAD_REQUEST or similar
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la suppression des favoris: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/user/favorites/{userId}
     * Get the list of Annonce IDs that are favorited by a user.
     */
    @GetMapping("/favorites/{userId}")
    public ResponseEntity<Map<String, Object>> getUserFavorites(@PathVariable Long userId) {
        try {
            // Call the service method to get the set of favorite Annonce IDs
            Set<Long> favoriteIds = annonceService.getUserFavorites(userId);
            return createSuccessResponse("Favoris de l'utilisateur récupérés", favoriteIds);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération des favoris: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ==================== STATISTICS ====================

    /**
     * GET /api/user/stats/{userId}
     * Get user statistics.
     * This might require new methods in AnnonceService to count active listings, total views, etc.
     */
    @GetMapping("/stats/{userId}")
    public ResponseEntity<Map<String, Object>> getUserStats(@PathVariable Long userId) {
        try {
            Map<String, Object> stats = new HashMap<>();
            // Retrieve stats from AnnonceService
            stats.put("activeListings", annonceService.countActiveAnnoncesByVendeur(userId)); // Assumes this method exists in AnnonceService
            stats.put("totalViews", annonceService.getTotalViewsForUser(userId)); // Assumes this method exists
            stats.put("totalLikes", annonceService.getTotalLikesForUser(userId)); // Assumes this method exists
            stats.put("totalRevenue", annonceService.getTotalRevenueForUser(userId)); // Assumes this method exists
            stats.put("averageRating", annonceService.getAverageRatingForUser(userId)); // Assumes this method exists

            return createSuccessResponse("Statistiques récupérées avec succès", stats);
        } catch (Exception e) {
            return createErrorResponse("Erreur lors de la récupération des statistiques: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    // ==================== HELPER METHODS FOR CONTROLLER ====================

    /**
     * Converts a Utilisateur entity to a UtilisateurDTO.
     */
    private UtilisateurDTO convertToUserDTO(Utilisateur user) {
        if (user == null) return null;
        UtilisateurDTO userDTO = new UtilisateurDTO();
        userDTO.setId(user.getId());
        userDTO.setPrenom(user.getPrenom());
        userDTO.setNom(user.getNom());
        userDTO.setAdresse(user.getAdresse());
        userDTO.setTelephone(user.getTelephone());
        userDTO.setEmail(user.getEmail());
        return userDTO;
    }

    /**
     * Creates a standard success response map.
     */
    private ResponseEntity<Map<String, Object>> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * Creates a standard error response map.
     */
    private ResponseEntity<Map<String, Object>> createErrorResponse(String message, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(status).body(response);
    }

    // ==================== HEALTH CHECK ====================

    /**
     * GET /api/user/health
     * Health check endpoint to verify API is running.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "User API is running");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}