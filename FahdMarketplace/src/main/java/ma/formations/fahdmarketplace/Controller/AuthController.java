// AuthController.java - Authentication API
package ma.formations.fahdmarketplace.Controller;

import ma.formations.fahdmarketplace.DTO.UtilisateurDTO;
import ma.formations.fahdmarketplace.Entity.Role;
import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UtilisateurService utilisateurService;

    // Login endpoint using email and password
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getPassword() == null) {
                return ResponseEntity.badRequest().body(new AuthResponse(false, "Email et mot de passe requis"));
            }

            // Find user by email
            Utilisateur user = utilisateurService.findByEmail(request.getEmail());

            if (user == null) {
                return ResponseEntity.badRequest().body(new AuthResponse(false, "Email ou mot de passe incorrect"));
            }

            // Check password (you should use BCrypt in production)
            if (!user.getPassword().equals(request.getPassword())) {
                return ResponseEntity.badRequest().body(new AuthResponse(false, "Email ou mot de passe incorrect"));
            }

            // Convert to DTO (without password)
            UtilisateurDTO userDTO = convertToDTO(user);

            return ResponseEntity.ok(new AuthResponse(true, "Connexion réussie", userDTO));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, "Erreur lors de la connexion"));
        }
    }

    // Register endpoint
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Check if user already exists
            if (utilisateurService.findByEmail(request.getEmail()) != null) {
                return ResponseEntity.badRequest().body(new AuthResponse(false, "Un utilisateur avec cet email existe déjà"));
            }

            // Create new user
            Utilisateur newUser = new Utilisateur();
            newUser.setPrenom(request.getPrenom());
            newUser.setNom(request.getNom());
            newUser.setEmail(request.getEmail());
            newUser.setTelephone(request.getTelephone());
            newUser.setAdresse(request.getAdresse());
            newUser.setPassword(request.getPassword());
            newUser.setRole(Role.Utilisateur);// Hash this in production

            // Save user
            utilisateurService.saveuser(newUser);

            // Convert to DTO
            UtilisateurDTO userDTO = convertToDTO(newUser);

            return ResponseEntity.ok(new AuthResponse(true, "Inscription réussie", userDTO));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, "Erreur lors de l'inscription"));
        }
    }

    // Get user profile
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        try {
            Utilisateur user = utilisateurService.findById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            UtilisateurDTO userDTO = convertToDTO(user);
            return ResponseEntity.ok(new AuthResponse(true, "Profil récupéré", userDTO));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, "Erreur lors de la récupération du profil"));
        }
    }

    // Helper method to convert Entity to DTO
    private UtilisateurDTO convertToDTO(Utilisateur user) {
        return new UtilisateurDTO(
                user.getId(),
                user.getPrenom(),
                user.getNom(),
                user.getAdresse(),
                user.getTelephone(),
                user.getEmail()
        );
    }

    // Inner classes for requests and responses
    public static class LoginRequest {
        private String email;
        private String password;

        // Constructors
        public LoginRequest() {}

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String prenom;
        private String nom;
        private String email;
        private String telephone;
        private String adresse;
        private String password;

        // Constructors
        public RegisterRequest() {}

        // Getters and Setters
        public String getPrenom() { return prenom; }
        public void setPrenom(String prenom) { this.prenom = prenom; }

        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getTelephone() { return telephone; }
        public void setTelephone(String telephone) { this.telephone = telephone; }

        public String getAdresse() { return adresse; }
        public void setAdresse(String adresse) { this.adresse = adresse; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private boolean success;
        private String message;
        private UtilisateurDTO user;

        // Constructors
        public AuthResponse() {}

        public AuthResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public AuthResponse(boolean success, String message, UtilisateurDTO user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public UtilisateurDTO getUser() { return user; }
        public void setUser(UtilisateurDTO user) { this.user = user; }
    }
}