# Guide d'Installation - SkillTrade Maroc

Ce guide vous permettra d'installer et d'exécuter la plateforme SkillTrade Maroc sur votre machine locale.

## 📋 Prérequis

Avant de commencer, assurez-vous d'avoir installé :

- **Java 21** ou supérieur ([Télécharger Java](https://www.oracle.com/java/technologies/downloads/))
- **Maven 3.6+** ([Télécharger Maven](https://maven.apache.org/download.cgi))
- **PostgreSQL 12+** ([Télécharger PostgreSQL](https://www.postgresql.org/download/))
- **IDE** (IntelliJ IDEA, Eclipse, ou VS Code recommandé)

## 🗄️ Configuration de la Base de Données

### 1. Installer PostgreSQL

Installez PostgreSQL sur votre système et notez le mot de passe du superutilisateur `postgres`.

### 2. Créer la Base de Données

Ouvrez un terminal ou l'invite de commande PostgreSQL (`psql`) et exécutez :

```sql
CREATE DATABASE db_skilltrade;
```

### 3. Configurer les Identifiants

Ouvrez le fichier `src/main/resources/application.properties` et modifiez les paramètres de connexion :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/db_skilltrade
spring.datasource.username=postgres
spring.datasource.password=VOTRE_MOT_DE_PASSE_POSTGRES
```

Remplacez `VOTRE_MOT_DE_PASSE_POSTGRES` par votre mot de passe PostgreSQL.

## 🚀 Installation et Exécution

### Option 1 : Avec Maven (Recommandé)

1. **Cloner ou télécharger le projet**

2. **Ouvrir un terminal dans le répertoire du projet**

3. **Compiler le projet** :
   ```bash
   mvn clean install
   ```

4. **Lancer l'application** :
   ```bash
   mvn spring-boot:run
   ```

### Option 2 : Avec un IDE

1. **Ouvrir le projet dans votre IDE** (IntelliJ IDEA, Eclipse, etc.)

2. **Importer le projet Maven** (si nécessaire)

3. **Configurer la base de données** dans `application.properties`

4. **Lancer l'application** :
   - IntelliJ IDEA : Clic droit sur `SkillTradeApplication.java` → Run
   - Eclipse : Clic droit sur le projet → Run As → Spring Boot App

### Option 3 : Exécuter le JAR

1. **Compiler et créer le JAR** :
   ```bash
   mvn clean package
   ```

2. **Exécuter le JAR** :
   ```bash
   java -jar target/SkillTrade-0.0.1-SNAPSHOT.jar
   ```

## 📊 Initialisation des Données

L'application créera automatiquement les tables grâce à la configuration `spring.jpa.hibernate.ddl-auto=update`.

Pour insérer des données d'exemple, vous pouvez exécuter le script SQL :

```bash
psql -U postgres -d db_skilltrade -f database/init.sql
```

Ou manuellement via `psql` :

```bash
psql -U postgres -d db_skilltrade
\i database/init.sql
```

## 🌐 Accéder à l'Application

Une fois l'application lancée, ouvrez votre navigateur et accédez à :

```
http://localhost:8080
```

## 👤 Comptes de Test

Après avoir exécuté le script `init.sql`, vous pouvez vous connecter avec :

### Prestataire
- **Email** : `ahmed@example.com`
- **Mot de passe** : `password123`
- **Rôle** : PRESTATAIRE

### Client
- **Email** : `sara@example.com`
- **Mot de passe** : `password123`
- **Rôle** : CLIENT

**⚠️ IMPORTANT** : Changez ces mots de passe en production !

## 🔧 Configuration Avancée

### Changer le Port

Modifiez dans `application.properties` :
```properties
server.port=8080
```

### Désactiver le Cache Thymeleaf (Développement)

```properties
spring.thymeleaf.cache=false
```

### Activer les Logs SQL

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## 🐛 Dépannage

### Erreur de Connexion à la Base de Données

1. Vérifiez que PostgreSQL est démarré
2. Vérifiez les identifiants dans `application.properties`
3. Vérifiez que la base de données `db_skilltrade` existe

### Port Déjà Utilisé

Si le port 8080 est déjà utilisé :
1. Changez le port dans `application.properties`
2. Ou arrêtez l'application qui utilise le port 8080

### Erreurs de Compilation

1. Vérifiez que Java 21 est installé : `java -version`
2. Vérifiez que Maven est installé : `mvn -version`
3. Nettoyez et recompilez : `mvn clean install`

## 📁 Structure du Projet

```
SkillTrade/
├── src/
│   ├── main/
│   │   ├── java/com/skill/SkillTrade/
│   │   │   ├── config/          # Configuration (Security, etc.)
│   │   │   ├── controllers/      # Contrôleurs MVC
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── entities/         # Entités JPA
│   │   │   ├── repositories/     # Repositories Spring Data
│   │   │   ├── services/         # Services métier
│   │   │   └── security/         # Configuration sécurité
│   │   └── resources/
│   │       ├── static/           # CSS, JS, images
│   │       ├── templates/        # Templates Thymeleaf
│   │       └── application.properties
│   └── test/                     # Tests
├── database/
│   └── init.sql                  # Script SQL d'initialisation
├── pom.xml                       # Configuration Maven
└── README.md                     # Documentation principale
```

## 🔐 Sécurité

### En Production

1. **Changez tous les mots de passe par défaut**
2. **Activez HTTPS**
3. **Configurez CORS** si nécessaire
4. **Utilisez des variables d'environnement** pour les secrets
5. **Désactivez `spring.jpa.hibernate.ddl-auto=update`** et utilisez des migrations

### Variables d'Environnement

Pour la production, utilisez des variables d'environnement :

```properties
spring.datasource.password=${DB_PASSWORD}
stripe.secret.key=${STRIPE_SECRET_KEY}
```

## 📞 Support

Pour toute question ou problème :
- Consultez le fichier `README.md`
- Vérifiez les logs de l'application
- Consultez la documentation Spring Boot

## ✅ Vérification de l'Installation

Pour vérifier que tout fonctionne :

1. ✅ L'application démarre sans erreur
2. ✅ Vous pouvez accéder à `http://localhost:8080`
3. ✅ Vous pouvez vous inscrire ou vous connecter
4. ✅ Les services s'affichent correctement
5. ✅ La base de données contient des tables

---

**Bon développement ! 🚀**









