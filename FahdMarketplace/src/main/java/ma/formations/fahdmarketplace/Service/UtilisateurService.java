// UtilisateurService.java - Service with authentication methods
package ma.formations.fahdmarketplace.Service;

import ma.formations.fahdmarketplace.Entity.Utilisateur;
import ma.formations.fahdmarketplace.Repository.IUtilisateurRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtilisateurService {

    @Autowired
    IUtilisateurRepo userrepo;

    // Save user
    public void saveuser(Utilisateur user) {
        userrepo.save(user);
    }

    // Update user
    public void updateuser(Utilisateur user, Long id) {
        user.setId(id);
        userrepo.save(user);
    }

    // Delete user
    public void deleteuser(Long id) {
        userrepo.deleteById(id);
    }

    // Find user by email (for login) - FIXED
    public Utilisateur findByEmail(String email) {
        return userrepo.findByEmail(email).orElse(null);
    }

    // Find user by ID
    public Utilisateur findById(Long id) {
        Optional<Utilisateur> user = userrepo.findById(id);
        return user.orElse(null);
    }

    // Get all users
    public List<Utilisateur> getAllUsers() {
        return userrepo.findAll();
    }

    // Check if email exists
    public boolean emailExists(String email) {
        return userrepo.findByEmail(email).isPresent();
    }

    // Authenticate user (login)
    public Utilisateur authenticate(String email, String password) {
        Utilisateur user = findByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    // Register new user
    public Utilisateur registerUser(String prenom, String nom, String email, String telephone, String adresse, String password) {
        // Check if email already exists
        if (emailExists(email)) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }

        // Create new user
        Utilisateur newUser = new Utilisateur();
        newUser.setPrenom(prenom);
        newUser.setNom(nom);
        newUser.setEmail(email);
        newUser.setTelephone(telephone);
        newUser.setAdresse(adresse);
        newUser.setPassword(password); // In production, hash this password

        // Save and return
        userrepo.save(newUser);
        return newUser;
    }

    // Update user profile
    public Utilisateur updateProfile(Long userId, String prenom, String nom, String telephone, String adresse) {
        Utilisateur user = findById(userId);
        if (user == null) {
            throw new RuntimeException("Utilisateur non trouvé");
        }

        // Update fields
        if (prenom != null) user.setPrenom(prenom);
        if (nom != null) user.setNom(nom);
        if (telephone != null) user.setTelephone(telephone);
        if (adresse != null) user.setAdresse(adresse);

        // Save and return
        userrepo.save(user);
        return user;
    }

    // Change password
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        Utilisateur user = findById(userId);
        if (user == null) {
            return false;
        }

        // Check old password
        if (!user.getPassword().equals(oldPassword)) {
            return false;
        }

        // Update password
        user.setPassword(newPassword); // In production, hash this password
        userrepo.save(user);
        return true;
    }

    // Check if user exists by ID
    public boolean userExists(Long id) {
        return userrepo.existsById(id);
    }

    // Get user count
    public long getUserCount() {
        return userrepo.count();
    }
}