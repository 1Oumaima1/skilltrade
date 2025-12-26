package com.skill.SkillTrade.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.CategoryRepository;
import com.skill.SkillTrade.repositories.UtilisateurRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoryRepository categoryRepository,
                          UtilisateurRepository utilisateurRepository,
                          PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Créer un compte admin par défaut si aucun utilisateur n'existe
        if (utilisateurRepository.count() == 0) {
            createDefaultAdmin();
        }

        // Initialiser les catégories si elles n'existent pas
        if (categoryRepository.count() == 0) {
            createDefaultCategories();
        }
    }

    private void createDefaultAdmin() {
        Utilisateur admin = new Utilisateur();
        admin.setNomComplet("Administrateur");
        admin.setEmail("admin@skilltrade.ma");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setVille("Casablanca");
        admin.setRole("ADMIN");
        admin.setCreatedAt(java.time.LocalDateTime.now());

        utilisateurRepository.save(admin);
        System.out.println("Compte admin par défaut créé: admin@skilltrade.ma / admin123");
    }

    private void createDefaultCategories() {
        Category cat1 = new Category();
        cat1.setName("Cours particuliers");
        cat1.setIcon("bi-book-fill");
        categoryRepository.save(cat1);

        Category cat2 = new Category();
        cat2.setName("Design");
        cat2.setIcon("bi-palette-fill");
        categoryRepository.save(cat2);

        Category cat3 = new Category();
        cat3.setName("Programmation");
        cat3.setIcon("bi-code-slash");
        categoryRepository.save(cat3);

        Category cat4 = new Category();
        cat4.setName("Musique");
        cat4.setIcon("bi-music-note-beamed");
        categoryRepository.save(cat4);

        Category cat5 = new Category();
        cat5.setName("Photographie");
        cat5.setIcon("bi-camera-fill");
        categoryRepository.save(cat5);

        Category cat6 = new Category();
        cat6.setName("Cuisine");
        cat6.setIcon("bi-egg-fried");
        categoryRepository.save(cat6);

        Category cat7 = new Category();
        cat7.setName("Sport & Fitness");
        cat7.setIcon("bi-heart-pulse-fill");
        categoryRepository.save(cat7);

        Category cat8 = new Category();
        cat8.setName("Langues");
        cat8.setIcon("bi-translate");
        categoryRepository.save(cat8);

        Category cat9 = new Category();
        cat9.setName("Bricolage");
        cat9.setIcon("bi-tools");
        categoryRepository.save(cat9);

        Category cat10 = new Category();
        cat10.setName("Beauté & Bien-être");
        cat10.setIcon("bi-scissors");
        categoryRepository.save(cat10);
    }
}
