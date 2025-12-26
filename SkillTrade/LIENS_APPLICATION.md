# 🔗 Liens HTTP - SkillTrade Maroc

## 📍 URL de Base
```
http://localhost:8080
```

---

## 🌐 Pages Publiques (Accessibles sans connexion)

### Page d'Accueil
```
http://localhost:8080/
```
Page principale avec recherche de services et services recommandés

### Catégories
```
http://localhost:8080/categories
```
Liste de toutes les catégories de services

### Services par Catégorie
```
http://localhost:8080/categories/{id}
```
Exemple : `http://localhost:8080/categories/1` (Cours particuliers)

### Tous les Services
```
http://localhost:8080/services/services
```
Liste complète de tous les services disponibles

### Détails d'un Service
```
http://localhost:8080/service/{id}
```
Exemple : `http://localhost:8080/service/1`

### Comment ça marche
```
http://localhost:8080/how-it-works
```
Page explicative sur le fonctionnement de la plateforme

### Contact
```
http://localhost:8080/contact
```
Page de contact

---

## 🔐 Authentification

### Connexion
```
http://localhost:8080/login
```
Page de connexion

### Inscription
```
http://localhost:8080/register
```
Page d'inscription

### Déconnexion
```
http://localhost:8080/logout
```
Déconnexion (POST)

---

## 👤 Profil Utilisateur (Nécessite connexion)

### Voir mon Profil
```
http://localhost:8080/profile
```
Page de visualisation du profil

### Modifier mon Profil
```
http://localhost:8080/profile/edit
```
Page d'édition du profil

---

## 🎯 Services (Prestataire)

### Ajouter un Service
```
http://localhost:8080/services/ajout
```
Formulaire d'ajout de service (nécessite rôle PRESTATAIRE)

### Dashboard Prestataire
```
http://localhost:8080/prestataire/dashboard
```
Tableau de bord avec statistiques (nécessite rôle PRESTATAIRE)

### Avis Reçus
```
http://localhost:8080/prestataire/reviews
```
Liste des évaluations reçues (nécessite rôle PRESTATAIRE)

### Revenus et Statistiques
```
http://localhost:8080/prestataire/revenue
```
Page des revenus et statistiques (nécessite rôle PRESTATAIRE)

---

## 📅 Réservations

### Mes Réservations (Client)
```
http://localhost:8080/bookings/my
```
Liste des réservations du client connecté

### Demandes Reçues (Prestataire)
```
http://localhost:8080/bookings/requests
```
Liste des demandes de réservation reçues (nécessite rôle PRESTATAIRE)

---

## 💬 Messages / Chat

### Liste des Conversations
```
http://localhost:8080/messages
```
Liste de toutes les conversations

### Chat avec un Utilisateur
```
http://localhost:8080/messages/{id}
```
Exemple : `http://localhost:8080/messages/1`

---

## ⭐ Évaluations

### Créer une Évaluation
```
http://localhost:8080/evaluations/create/{serviceId}
```
Exemple : `http://localhost:8080/evaluations/create/1`

---

## 💳 Paiement

### Page de Paiement
```
http://localhost:8080/payment/booking/{bookingId}
```
Exemple : `http://localhost:8080/payment/booking/1`

---

## 🔍 Recherche avec Paramètres

### Recherche par Catégorie
```
http://localhost:8080/?categoryId=1
```

### Recherche par Localisation
```
http://localhost:8080/?location=Casablanca
```

### Recherche par Prix Minimum
```
http://localhost:8080/?minPrice=100
```

### Recherche par Prix Maximum
```
http://localhost:8080/?maxPrice=500
```

### Recherche Combinée
```
http://localhost:8080/?categoryId=1&location=Casablanca&minPrice=100&maxPrice=500
```

---

## 📋 Exemples de Liens Complets

### Exemple 1 : Service ID 1
```
http://localhost:8080/service/1
```

### Exemple 2 : Catégorie ID 2 (Design)
```
http://localhost:8080/categories/2
```

### Exemple 3 : Conversation ID 1
```
http://localhost:8080/messages/1
```

### Exemple 4 : Réservation ID 1
```
http://localhost:8080/payment/booking/1
```

---

## 🎯 Parcours Utilisateur Typique

### Pour un Client

1. **Accueil** : `http://localhost:8080/`
2. **Recherche** : `http://localhost:8080/?categoryId=1&location=Casablanca`
3. **Détails Service** : `http://localhost:8080/service/1`
4. **Chat** : `http://localhost:8080/messages/1`
5. **Mes Réservations** : `http://localhost:8080/bookings/my`
6. **Évaluer** : `http://localhost:8080/evaluations/create/1`
7. **Mon Profil** : `http://localhost:8080/profile`

### Pour un Prestataire

1. **Dashboard** : `http://localhost:8080/prestataire/dashboard`
2. **Ajouter Service** : `http://localhost:8080/services/ajout`
3. **Demandes Reçues** : `http://localhost:8080/bookings/requests`
4. **Avis Reçus** : `http://localhost:8080/prestataire/reviews`
5. **Revenus** : `http://localhost:8080/prestataire/revenue`
6. **Messages** : `http://localhost:8080/messages`
7. **Mon Profil** : `http://localhost:8080/profile`

---

## ⚠️ Notes Importantes

1. **Port par défaut** : `8080` (peut être changé dans `application.properties`)
2. **Authentification requise** : Certaines pages nécessitent d'être connecté
3. **Rôles** : Certaines pages nécessitent le rôle PRESTATAIRE
4. **IDs** : Remplacez `{id}` par l'ID réel de l'entité

---

## 🚀 Après le Démarrage

Une fois l'application lancée avec `mvn spring-boot:run`, accédez à :

```
http://localhost:8080
```

---

## 📝 Comptes de Test (après exécution de init.sql)

### Prestataire
- **Email** : `ahmed@example.com`
- **Mot de passe** : `password123`
- **Lien connexion** : `http://localhost:8080/login`

### Client
- **Email** : `sara@example.com`
- **Mot de passe** : `password123`
- **Lien connexion** : `http://localhost:8080/login`

---

**Tous ces liens fonctionnent une fois l'application démarrée sur `http://localhost:8080`** 🎉









