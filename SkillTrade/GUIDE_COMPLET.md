# Guide Complet - SkillTrade Maroc

## 📋 Vue d'Ensemble

SkillTrade Maroc est une plateforme web complète permettant l'échange et la vente de compétences entre particuliers. La plateforme met en relation des prestataires de services et des clients cherchant des compétences variées.

## 🎯 Fonctionnalités Principales

### Pour les Prestataires

1. **Gestion de Profil**
   - Création et modification de profil complet
   - Upload de photo de profil
   - Biographie et informations de contact
   - Gestion du mot de passe

2. **Gestion des Services**
   - Publication de services (titre, description, catégorie, prix, localisation)
   - Modification et suppression de services
   - Suivi des statistiques (vues, notes, réservations)

3. **Gestion des Demandes**
   - Visualisation des demandes de réservation reçues
   - Acceptation ou refus des demandes
   - Suivi du statut (en attente, accepté, refusé, complété)

4. **Dashboard Prestataire**
   - Statistiques en temps réel (revenus, vues, notes)
   - Graphiques de performance
   - Services les plus demandés
   - Activités récentes

5. **Évaluations**
   - Réception d'évaluations et commentaires des clients
   - Consultation des avis reçus
   - Calcul automatique de la note moyenne

### Pour les Clients/Utilisateurs

1. **Recherche de Services**
   - Recherche par catégorie
   - Recherche par localisation
   - Recherche par fourchette de prix
   - Filtres combinés

2. **Consultation**
   - Consultation des profils des prestataires
   - Détails complets des services
   - Services similaires suggérés
   - Avis et évaluations

3. **Communication**
   - Chat intégré avec les prestataires
   - Historique des conversations
   - Notifications de nouveaux messages

4. **Réservation**
   - Création de demandes de réservation
   - Suivi des réservations
   - Gestion des statuts

5. **Évaluation**
   - Possibilité de laisser des notes et commentaires
   - Évaluation des services reçus
   - Consultation des évaluations précédentes

### Fonctionnalités Avancées

1. **Système de Recommandation Intelligent**
   - Suggestions basées sur les préférences utilisateur
   - Analyse de l'historique de recherche
   - Recommandations basées sur les interactions (vues, réservations)
   - Services similaires suggérés
   - Score de pertinence multi-critères

2. **Paiement en Ligne**
   - Structure prête pour intégration Stripe/PayPal/CMI
   - Simulation de paiement pour le développement
   - Gestion des transactions
   - Suivi du statut des paiements

## 🏗️ Architecture Technique

### Stack Technologique

- **Backend** : Spring Boot 4.0.0, Java 21
- **Base de données** : PostgreSQL
- **Sécurité** : Spring Security
- **Templates** : Thymeleaf
- **Frontend** : Bootstrap 5, Bootstrap Icons, Chart.js
- **Build** : Maven

### Structure du Projet

```
SkillTrade/
├── src/main/java/com/skill/SkillTrade/
│   ├── config/              # Configuration
│   │   ├── PasswordConfig.java
│   │   └── SecurityConfig.java
│   ├── controllers/         # Contrôleurs MVC
│   │   ├── AuthController.java
│   │   ├── BookingController.java
│   │   ├── CategoryController.java
│   │   ├── EvaluationController.java
│   │   ├── HomeController.java
│   │   ├── MessageController.java
│   │   ├── PaymentController.java
│   │   ├── PrestataireController.java
│   │   ├── ProfileController.java
│   │   ├── ReviewController.java
│   │   ├── ServiceController.java
│   │   └── StaticController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── EvaluationRequest.java
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   └── ServiceRequest.java
│   ├── entities/            # Entités JPA
│   │   ├── Booking.java
│   │   ├── BookingStatus.java
│   │   ├── Category.java
│   │   ├── Conversation.java
│   │   ├── Evaluation.java
│   │   ├── Message.java
│   │   ├── Review.java
│   │   ├── Service.java
│   │   ├── ServiceStatus.java
│   │   ├── UserPreference.java
│   │   ├── UserRole.java
│   │   └── Utilisateur.java
│   ├── repositories/        # Repositories Spring Data
│   │   ├── BookingRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── ConversationRepository.java
│   │   ├── EvaluationRepository.java
│   │   ├── MessageRepository.java
│   │   ├── ReviewRepository.java
│   │   ├── ServiceRepository.java
│   │   ├── UserPreferenceRepository.java
│   │   └── UtilisateurRepository.java
│   ├── services/            # Services métier
│   │   ├── ActivityService.java
│   │   ├── BookingService.java
│   │   ├── CategoryService.java
│   │   ├── ConversationService.java
│   │   ├── EvaluationService.java
│   │   ├── MessageService.java
│   │   ├── PaymentService.java
│   │   ├── RecommendationService.java
│   │   ├── ServiceService.java
│   │   ├── StatisticsService.java
│   │   ├── UserPreferenceService.java
│   │   └── UtilisateurService.java
│   └── SkillTradeApplication.java
├── src/main/resources/
│   ├── static/css/
│   │   └── style.css
│   ├── templates/           # Templates Thymeleaf
│   │   ├── auth/
│   │   ├── bookings/
│   │   ├── categories/
│   │   ├── evaluations/
│   │   ├── messages/
│   │   ├── payment/
│   │   ├── prestataire/
│   │   ├── profile/
│   │   ├── service/
│   │   └── services/
│   └── application.properties
├── database/
│   └── init.sql             # Script SQL d'initialisation
├── pom.xml
├── README.md
├── INSTALLATION.md
└── GUIDE_COMPLET.md
```

## 🔐 Sécurité et Authentification

### Rôles Utilisateur

- **CLIENT** : Utilisateur standard pouvant rechercher et réserver des services
- **PRESTATAIRE** : Utilisateur pouvant publier des services et gérer des réservations

### Configuration de Sécurité

- Authentification via formulaire Spring Security
- Hachage des mots de passe avec BCrypt
- Protection CSRF
- Routes protégées par rôle
- Gestion des sessions

## 📊 Base de Données

### Entités Principales

1. **Utilisateur** : Informations des utilisateurs (clients et prestataires)
2. **Service** : Services proposés par les prestataires
3. **Category** : Catégories de services
4. **Booking** : Réservations de services
5. **Review** : Évaluations et commentaires
6. **Conversation** : Conversations entre utilisateurs
7. **Message** : Messages dans les conversations
8. **UserPreference** : Préférences et historique utilisateur

### Relations

- Utilisateur → Services (One-to-Many)
- Service → Category (Many-to-One)
- Service → Reviews (One-to-Many)
- Service → Bookings (One-to-Many)
- Conversation → Messages (One-to-Many)

## 🚀 Endpoints Principaux

### Pages Publiques
- `GET /` - Page d'accueil avec recherche
- `GET /categories` - Liste des catégories
- `GET /categories/{id}` - Services par catégorie
- `GET /services/services` - Tous les services
- `GET /service/{id}` - Détails d'un service
- `GET /how-it-works` - Comment ça marche
- `GET /contact` - Contact

### Authentification
- `GET /login` - Page de connexion
- `POST /login` - Traitement de la connexion
- `GET /register` - Page d'inscription
- `POST /register` - Traitement de l'inscription
- `POST /logout` - Déconnexion

### Profil
- `GET /profile` - Voir le profil
- `GET /profile/edit` - Modifier le profil
- `POST /profile/update` - Mettre à jour le profil
- `POST /profile/change-password` - Changer le mot de passe

### Services (Prestataire)
- `GET /services/ajout` - Formulaire d'ajout de service
- `POST /services/create` - Créer un service
- `GET /prestataire/dashboard` - Dashboard prestataire
- `GET /prestataire/reviews` - Avis reçus
- `GET /prestataire/revenue` - Revenus et statistiques

### Réservations
- `POST /bookings/create` - Créer une réservation
- `GET /bookings/my` - Mes réservations (client)
- `GET /bookings/requests` - Demandes reçues (prestataire)
- `POST /bookings/{id}/accept` - Accepter une réservation
- `POST /bookings/{id}/reject` - Refuser une réservation

### Messages
- `GET /messages` - Liste des conversations
- `GET /messages/{id}` - Chat avec un utilisateur
- `POST /messages/{id}/send` - Envoyer un message
- `POST /messages/create` - Créer une conversation

### Évaluations
- `GET /evaluations/create/{serviceId}` - Formulaire d'évaluation
- `POST /evaluations/create` - Créer une évaluation

### Paiement
- `GET /payment/booking/{bookingId}` - Page de paiement
- `POST /payment/process/{bookingId}` - Traiter le paiement

## 🎨 Interface Utilisateur

### Design Moderne

- **Gradients colorés** sur tous les éléments principaux
- **Animations fluides** pour une meilleure UX
- **Design responsive** adapté à tous les écrans
- **Thème cohérent** sur toute l'application

### Couleurs et Gradients

- **Primary Gradient**: `#667eea → #764ba2` (Violet/Bleu)
- **Success Gradient**: `#4facfe → #00f2fe` (Bleu clair)
- **Warning Gradient**: `#fa709a → #fee140` (Rose/Jaune)
- **Info Gradient**: `#30cfd0 → #330867` (Cyan/Violet foncé)

## 📝 Utilisation

### Pour un Prestataire

1. **S'inscrire** avec le rôle PRESTATAIRE
2. **Compléter le profil** avec photo et biographie
3. **Publier des services** avec description, prix, catégorie
4. **Gérer les demandes** de réservation reçues
5. **Consulter les statistiques** dans le dashboard
6. **Répondre aux messages** des clients

### Pour un Client

1. **S'inscrire** avec le rôle CLIENT
2. **Rechercher des services** par catégorie, localisation, prix
3. **Consulter les détails** des services et profils prestataires
4. **Contacter les prestataires** via le chat
5. **Réserver un service** avec date et message
6. **Évaluer les services** reçus

## 🔧 Configuration

Voir le fichier `INSTALLATION.md` pour les instructions détaillées d'installation et de configuration.

## 📚 Documentation Supplémentaire

- **README.md** : Documentation principale du projet
- **INSTALLATION.md** : Guide d'installation détaillé
- **database/init.sql** : Script SQL avec données d'exemple

## 🐛 Dépannage

### Problèmes Courants

1. **Erreur de connexion à la base de données**
   - Vérifier que PostgreSQL est démarré
   - Vérifier les identifiants dans `application.properties`

2. **Port déjà utilisé**
   - Changer le port dans `application.properties`

3. **Erreurs de compilation**
   - Vérifier Java 21 et Maven
   - Exécuter `mvn clean install`

## 🚀 Déploiement

### Préparation Production

1. Changer tous les mots de passe par défaut
2. Configurer HTTPS
3. Utiliser des variables d'environnement pour les secrets
4. Désactiver `spring.jpa.hibernate.ddl-auto=update`
5. Configurer les logs appropriés
6. Intégrer un vrai système de paiement (Stripe/PayPal/CMI)

## 📞 Support

Pour toute question ou problème, consultez :
- La documentation dans les fichiers README.md et INSTALLATION.md
- Les logs de l'application
- La documentation Spring Boot

---

**SkillTrade Maroc - Plateforme d'échange de compétences** 🚀









