package ma.formations.fahdmarketplace.Repository;

import ma.formations.fahdmarketplace.Entity.UserFavoriteAnnonce;
import ma.formations.fahdmarketplace.Entity.UserFavoriteAnnonceId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IUserFavoriteAnnonce extends JpaRepository<UserFavoriteAnnonce, UserFavoriteAnnonceId> {
    // Find all favorite entries for a given user
    List<UserFavoriteAnnonce> findByUtilisateur_Id(Long userId);

    // Check if a user has favorited a specific announcement
    boolean existsByUtilisateur_IdAndAnnonce_Id(Long userId, Long annonceId);

    // Delete a favorite entry by user and announcement ID
    long deleteByUtilisateur_IdAndAnnonce_Id(Long userId, Long annonceId);

    void deleteByAnnonceId(Long id);
}