
package ma.formations.fahdmarketplace.config;

import ma.formations.fahdmarketplace.Entity.Categorie;
import ma.formations.fahdmarketplace.Repository.ICategorieRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class CategoryDataLoader implements CommandLineRunner {

    @Autowired
    private ICategorieRepo categorieRepository;

    @Override
    public void run(String... args) throws Exception {
        // Check if categories already exist to avoid duplicates
        if (categorieRepository.count() == 0) {
            loadInitialCategories();
            System.out.println("✅ Categories loaded successfully!");
        } else {
            System.out.println("ℹ️  Categories already exist, skipping initialization.");
        }
    }

    private void loadInitialCategories() {
        List<String> categoryNames = Arrays.asList(
                "Électronique",
                "Mode",
                "Maison & Jardin",
                "Véhicules",
                "Sports & Loisirs",
                "Livres & Éducation",
                "Informatique",
                "Mobilier",
                "Santé & Beauté",
                "Animaux",
                "Services",
                "Immobilier",
                "Emploi",
                "Art & Collection",
                "Musique & Instruments"
        );

        List<String> categoryDescriptions = Arrays.asList(
                "Smartphones, ordinateurs, télévisions, appareils électroniques",
                "Vêtements, chaussures, accessoires pour hommes et femmes",
                "Mobilier, décoration, jardinage, bricolage",
                "Voitures, motos, pièces détachées, accessoires auto",
                "Équipements sportifs, jeux, loisirs créatifs",
                "Livres, manuels scolaires, formations en ligne",
                "Ordinateurs, logiciels, matériel informatique",
                "Meubles, canapés, tables, chaises, rangement",
                "Produits de beauté, compléments, équipements fitness",
                "Accessoires pour animaux, nourriture, services vétérinaires",
                "Services de réparation, ménage, garde d'enfants",
                "Appartements, maisons, terrains, locations",
                "Offres d'emploi, services freelance, formations",
                "Œuvres d'art, collections, antiquités, objets rares",
                "Instruments de musique, équipements audio, partitions"
        );

        for (int i = 0; i < categoryNames.size(); i++) {
            Categorie categorie = new Categorie();
            categorie.setNom(categoryNames.get(i));
            categorie.setDescription(categoryDescriptions.get(i));
            categorieRepository.save(categorie);
        }
    }
}