package ma.formations.fahdmarketplace.Controller;

import ma.formations.fahdmarketplace.DTO.AnnonceDTO;
import ma.formations.fahdmarketplace.DTO.CategorieDTO;
import ma.formations.fahdmarketplace.DTO.UtilisateurDTO;
import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Service.AnnonceService;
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
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminController {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private AnnonceService annonceService;

    @Autowired
    private CategorieService categorieService;

    // ==================== DASHBOARD STATISTICS ====================

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();

            // Get basic counts
            long totalUsers = utilisateurService.getUserCount();
            List<AnnonceDTO> allAnnonces = annonceService.getAllAnnonces();
            long totalListings = allAnnonces.size();
            long activeListings = allAnnonces.stream()
                    .mapToLong(a -> "ACTIVE".equals(a.getStatut()) ? 1 : 0)
                    .sum();
            List<CategorieDTO> allCategories = categorieService.getAllCategories();
            long totalCategories = allCategories.size();

            stats.put("totalUsers", totalUsers);
            stats.put("totalListings", totalListings);
            stats.put("activeListings", activeListings);
            stats.put("totalCategories", totalCategories);

            // Calculate growth percentages (mock data for now)
            stats.put("usersGrowth", "+12%");
            stats.put("listingsGrowth", "+8%");
            stats.put("categoriesGrowth", "+2");

            return ResponseEntity.ok(Map.of("success", true, "data", stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get users count endpoint
     */
    @GetMapping("/users/count")
    public ResponseEntity<Map<String, Object>> getUsersCount() {
        try {
            long total = utilisateurService.getUserCount();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", Map.of("total", total)
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get annonces count endpoint
     */
    @GetMapping("/annonces/count")
    public ResponseEntity<Map<String, Object>> getAnnoncesCount() {
        try {
            List<AnnonceDTO> allAnnonces = annonceService.getAllAnnonces();
            long total = allAnnonces.size();
            long active = allAnnonces.stream()
                    .mapToLong(a -> "ACTIVE".equals(a.getStatut()) ? 1 : 0)
                    .sum();

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", Map.of("total", total, "active", active)
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get categories count endpoint
     */
    @GetMapping("/categories/count")
    public ResponseEntity<Map<String, Object>> getCategoriesCount() {
        try {
            long total = categorieService.getAllCategories().size();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", Map.of("total", total)
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== RECENT ACTIVITY ====================

    /**
     * Get recent activity
     */
    @GetMapping("/activity/recent")
    public ResponseEntity<Map<String, Object>> getRecentActivity(@RequestParam(defaultValue = "5") int limit) {
        try {
            List<Map<String, Object>> activities = new ArrayList<>();

            // Get recent users (mock implementation)
            List<Utilisateur> recentUsers = utilisateurService.getAllUsers().stream()
                    .sorted((u1, u2) -> Long.compare(u2.getId(), u1.getId()))
                    .limit(limit/2)
                    .collect(Collectors.toList());

            for (Utilisateur user : recentUsers) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("type", "user");
                activity.put("description", "Nouvel utilisateur: " + user.getPrenom() + " " + user.getNom());
                activity.put("timestamp", LocalDateTime.now().minusHours(new Random().nextInt(24)));
                activities.add(activity);
            }

            // Get recent annonces
            List<AnnonceDTO> recentAnnonces = annonceService.getAllAnnonces().stream()
                    .sorted((a1, a2) -> a2.getDateCreation().compareTo(a1.getDateCreation()))
                    .limit(limit/2)
                    .collect(Collectors.toList());

            for (AnnonceDTO annonce : recentAnnonces) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("type", "listing");
                activity.put("description", "Nouvelle annonce: " + annonce.getTitre());
                activity.put("timestamp", annonce.getDateCreation());
                activities.add(activity);
            }

            // Sort by timestamp
            activities.sort((a1, a2) ->
                    ((LocalDateTime) a2.get("timestamp")).compareTo((LocalDateTime) a1.get("timestamp")));

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", activities.stream().limit(limit).collect(Collectors.toList())
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== PENDING LISTINGS ====================

    /**
     * Get pending listings
     */
    @GetMapping("/annonces/pending")
    public ResponseEntity<Map<String, Object>> getPendingListings(@RequestParam(defaultValue = "5") int limit) {
        try {
            List<AnnonceDTO> pendingListings = annonceService.getAllAnnonces().stream()
                    .filter(a -> "PENDING".equals(a.getStatut()) || "INACTIVE".equals(a.getStatut()))
                    .sorted((a1, a2) -> a2.getDateCreation().compareTo(a1.getDateCreation()))
                    .limit(limit)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("success", true, "data", pendingListings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Approve a listing
     */
    @PutMapping("/annonces/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveListing(@PathVariable Long id) {
        try {
            AnnonceDTO annonce = annonceService.getAnnonceById(id);
            if (annonce == null) {
                return ResponseEntity.notFound().build();
            }

            annonce.setStatut("ACTIVE");
            annonceService.updateAnnonce(id, annonce);

            return ResponseEntity.ok(Map.of("success", true, "message", "Annonce approuvée"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== USERS MANAGEMENT ====================

    /**
     * Get users with pagination and filters
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String dateFilter) {
        try {
            List<Utilisateur> allUsers = utilisateurService.getAllUsers();

            // Apply filters
            List<Utilisateur> filteredUsers = allUsers.stream()
                    .filter(user -> {
                        if (search != null && !search.isEmpty()) {
                            String searchLower = search.toLowerCase();
                            return user.getPrenom().toLowerCase().contains(searchLower) ||
                                    user.getNom().toLowerCase().contains(searchLower) ||
                                    user.getEmail().toLowerCase().contains(searchLower);
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            // Pagination
            int totalElements = filteredUsers.size();
            int totalPages = (int) Math.ceil((double) totalElements / size);
            int fromIndex = Math.min(page * size, totalElements);
            int toIndex = Math.min((page + 1) * size, totalElements);

            List<Utilisateur> pagedUsers = filteredUsers.subList(fromIndex, toIndex);

            // Convert to DTOs
            List<Map<String, Object>> userDTOs = pagedUsers.stream()
                    .map(this::convertUserToAdminDTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("content", userDTOs);
            response.put("page", page);
            response.put("size", size);
            response.put("totalElements", totalElements);
            response.put("totalPages", totalPages);

            return ResponseEntity.ok(Map.of("success", true, "data", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get user by ID
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        try {
            Utilisateur user = utilisateurService.findById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(Map.of("success", true, "data", convertUserToAdminDTO(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Update user
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> userData) {
        try {
            Utilisateur user = utilisateurService.findById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            // Update user fields
            if (userData.containsKey("prenom")) {
                user.setPrenom((String) userData.get("prenom"));
            }
            if (userData.containsKey("nom")) {
                user.setNom((String) userData.get("nom"));
            }
            if (userData.containsKey("email")) {
                user.setEmail((String) userData.get("email"));
            }
            if (userData.containsKey("telephone")) {
                user.setTelephone((String) userData.get("telephone"));
            }
            if (userData.containsKey("adresse")) {
                user.setAdresse((String) userData.get("adresse"));
            }

            utilisateurService.updateuser(user, id);

            return ResponseEntity.ok(Map.of("success", true, "message", "Utilisateur mis à jour"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Delete user
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        try {
            if (!utilisateurService.userExists(id)) {
                return ResponseEntity.notFound().build();
            }

            utilisateurService.deleteuser(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Utilisateur supprimé"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Bulk delete users
     */
    @DeleteMapping("/users/bulk-delete")
    public ResponseEntity<Map<String, Object>> bulkDeleteUsers(@RequestBody Map<String, List<Long>> request) {
        try {
            List<Long> userIds = request.get("userIds");
            if (userIds == null || userIds.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Aucun utilisateur spécifié"));
            }

            int deletedCount = 0;
            for (Long userId : userIds) {
                if (utilisateurService.userExists(userId)) {
                    utilisateurService.deleteuser(userId);
                    deletedCount++;
                }
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", deletedCount + " utilisateur(s) supprimé(s)"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== LISTINGS MANAGEMENT ====================

    /**
     * Get listings with pagination and filters
     */
    @GetMapping("/annonces")
    public ResponseEntity<Map<String, Object>> getListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) BigDecimal minPrix,
            @RequestParam(required = false) BigDecimal maxPrix) {
        try {
            List<AnnonceDTO> allAnnonces = annonceService.getAllAnnonces();

            // Apply filters
            List<AnnonceDTO> filteredAnnonces = allAnnonces.stream()
                    .filter(annonce -> {
                        // Search filter
                        if (search != null && !search.isEmpty()) {
                            String searchLower = search.toLowerCase();
                            return annonce.getTitre().toLowerCase().contains(searchLower) ||
                                    (annonce.getDescription() != null && annonce.getDescription().toLowerCase().contains(searchLower));
                        }
                        return true;
                    })
                    .filter(annonce -> {
                        // Status filter
                        if (statut != null && !statut.isEmpty()) {
                            return statut.equals(annonce.getStatut());
                        }
                        return true;
                    })
                    .filter(annonce -> {
                        // Category filter
                        if (categorieId != null) {
                            return annonce.getCategorie() != null && categorieId.equals(annonce.getCategorie().getId());
                        }
                        return true;
                    })
                    .filter(annonce -> {
                        // Price range filter
                        if (minPrix != null && annonce.getPrix().compareTo(minPrix) < 0) {
                            return false;
                        }
                        if (maxPrix != null && annonce.getPrix().compareTo(maxPrix) > 0) {
                            return false;
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            // Pagination
            int totalElements = filteredAnnonces.size();
            int totalPages = (int) Math.ceil((double) totalElements / size);
            int fromIndex = Math.min(page * size, totalElements);
            int toIndex = Math.min((page + 1) * size, totalElements);

            List<AnnonceDTO> pagedAnnonces = filteredAnnonces.subList(fromIndex, toIndex);

            Map<String, Object> response = new HashMap<>();
            response.put("content", pagedAnnonces);
            response.put("page", page);
            response.put("size", size);
            response.put("totalElements", totalElements);
            response.put("totalPages", totalPages);

            return ResponseEntity.ok(Map.of("success", true, "data", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get listing by ID
     */
    @GetMapping("/annonces/{id}")
    public ResponseEntity<Map<String, Object>> getListingById(@PathVariable Long id) {
        try {
            AnnonceDTO annonce = annonceService.getAnnonceById(id);
            if (annonce == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(Map.of("success", true, "data", annonce));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Update listing
     */
    @PutMapping("/annonces/{id}")
    public ResponseEntity<Map<String, Object>> updateListing(@PathVariable Long id, @RequestBody AnnonceDTO annonceDTO) {
        try {
            AnnonceDTO updatedAnnonce = annonceService.updateAnnonce(id, annonceDTO);
            return ResponseEntity.ok(Map.of("success", true, "data", updatedAnnonce));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Delete listing
     */
    @DeleteMapping("/annonces/{id}")
    public ResponseEntity<Map<String, Object>> deleteListing(@PathVariable Long id) {
        try {
            annonceService.deleteAnnonce(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Annonce supprimée"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== CATEGORIES MANAGEMENT ====================

    /**
     * Get all categories
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        try {
            List<CategorieDTO> categories = categorieService.getAllCategories();

            // Add annonces count for each category
            List<Map<String, Object>> categoriesWithCount = categories.stream()
                    .map(category -> {
                        Map<String, Object> categoryMap = new HashMap<>();
                        categoryMap.put("id", category.getId());
                        categoryMap.put("nom", category.getNom());
                        categoryMap.put("description", category.getDescription());

                        // Count annonces in this category
                        long count = annonceService.getAllAnnonces().stream()
                                .filter(a -> a.getCategorie() != null && a.getCategorie().getId().equals(category.getId()))
                                .count();
                        categoryMap.put("nombreAnnonces", count);

                        return categoryMap;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("success", true, "data", categoriesWithCount));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Create category
     */
    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> createCategory(@RequestBody Map<String, String> categoryData) {
        try {
            String nom = categoryData.get("nom");
            String description = categoryData.get("description");

            if (nom == null || nom.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Le nom de la catégorie est requis"));
            }

            CategorieDTO newCategory = categorieService.createCategorie(nom, description);
            return ResponseEntity.ok(Map.of("success", true, "data", newCategory));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Delete category
     */
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
        try {
            if (!categorieService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            categorieService.deletecategorie(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Catégorie supprimée"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== ANALYTICS ====================

    /**
     * Get users analytics
     */
    @GetMapping("/analytics/users")
    public ResponseEntity<Map<String, Object>> getUsersAnalytics(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            // Mock analytics data
            List<Map<String, Object>> data = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                Map<String, Object> point = new HashMap<>();
                point.put("date", LocalDateTime.now().minusDays(6-i).toLocalDate().toString());
                point.put("count", new Random().nextInt(20) + 5);
                data.add(point);
            }

            return ResponseEntity.ok(Map.of("success", true, "data", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Get listings analytics
     */
    @GetMapping("/analytics/listings")
    public ResponseEntity<Map<String, Object>> getListingsAnalytics(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            // Mock analytics data
            List<Map<String, Object>> data = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                Map<String, Object> point = new HashMap<>();
                point.put("date", LocalDateTime.now().minusDays(6-i).toLocalDate().toString());
                point.put("count", new Random().nextInt(15) + 3);
                data.add(point);
            }

            return ResponseEntity.ok(Map.of("success", true, "data", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== EXPORT METHODS ====================

    /**
     * Export users
     */
    @GetMapping("/users/export")
    public ResponseEntity<Map<String, Object>> exportUsers() {
        try {
            List<Utilisateur> users = utilisateurService.getAllUsers();
            List<Map<String, Object>> exportData = users.stream()
                    .map(user -> {
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("ID", user.getId());
                        userData.put("Prénom", user.getPrenom());
                        userData.put("Nom", user.getNom());
                        userData.put("Email", user.getEmail());
                        userData.put("Téléphone", user.getTelephone());
                        userData.put("Adresse", user.getAdresse());
                        return userData;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("success", true, "data", exportData));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * Export listings
     */
    @GetMapping("/annonces/export")
    public ResponseEntity<Map<String, Object>> exportListings() {
        try {
            List<AnnonceDTO> annonces = annonceService.getAllAnnonces();
            List<Map<String, Object>> exportData = annonces.stream()
                    .map(annonce -> {
                        Map<String, Object> annonceData = new HashMap<>();
                        annonceData.put("ID", annonce.getId());
                        annonceData.put("Titre", annonce.getTitre());
                        annonceData.put("Description", annonce.getDescription());
                        annonceData.put("Prix", annonce.getPrix());
                        annonceData.put("Statut", annonce.getStatut());
                        annonceData.put("Catégorie", annonce.getCategorie() != null ? annonce.getCategorie().getNom() : "");
                        annonceData.put("Vendeur", annonce.getVendeur() != null ? annonce.getVendeur().getPrenom() + " " + annonce.getVendeur().getNom() : "");
                        annonceData.put("Date de création", annonce.getDateCreation());
                        return annonceData;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("success", true, "data", exportData));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Convert User entity to Admin DTO
     */
    private Map<String, Object> convertUserToAdminDTO(Utilisateur user) {
        Map<String, Object> userDTO = new HashMap<>();
        userDTO.put("id", user.getId());
        userDTO.put("prenom", user.getPrenom());
        userDTO.put("nom", user.getNom());
        userDTO.put("email", user.getEmail());
        userDTO.put("telephone", user.getTelephone());
        userDTO.put("adresse", user.getAdresse());
        userDTO.put("statut", "active"); // Default status

        // Count user's annonces
        long nombreAnnonces = annonceService.getAllAnnonces().stream()
                .filter(a -> a.getVendeur() != null && a.getVendeur().getId().equals(user.getId()))
                .count();
        userDTO.put("nombreAnnonces", nombreAnnonces);

        // Mock date creation (you should add this field to your User entity)
        userDTO.put("dateCreation", LocalDateTime.now().minusDays(new Random().nextInt(365)));

        return userDTO;
    }

    // ==================== ERROR HANDLING ====================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "success", false,
                        "message", "Erreur interne du serveur: " + e.getMessage()
                ));
    }
}