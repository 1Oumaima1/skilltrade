-- Initial data for SkillTrade application

-- Insert categories
INSERT INTO category (name, icon, active) VALUES
('Informatique', 'fas fa-laptop', true),
('Éducation', 'fas fa-graduation-cap', true),
('Santé et Bien-être', 'fas fa-heartbeat', true),
('Maison et Jardin', 'fas fa-home', true),
('Art et Créativité', 'fas fa-palette', true),
('Sport et Loisirs', 'fas fa-futbol', true),
('Transport', 'fas fa-car', true),
('Services Financiers', 'fas fa-money-bill-wave', true);

-- Insert admin user (password is 'admin123' hashed with BCrypt)
--INSERT INTO utilisateur (nom_complet, email, password, ville, role, biographie, photo, telephone, rating, completed_services) VALUES
--('Administrateur', 'admin@skilltrade.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Casablanca', 'ADMIN', 'Administrateur de la plateforme SkillTrade', NULL, '+212600000000', 0.0, 0);

-- Insert sample prestataire user (password is 'prestataire123' hashed with BCrypt)
--INSERT INTO utilisateur (nom_complet, email, password, ville, role, biographie, photo, telephone, rating, completed_services) VALUES
--('Ahmed Bennani', 'ahmed@skilltrade.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Rabat', 'PRESTATAIRE', 'Développeur web expérimenté avec 5 ans d''expérience', NULL, '+212611111111', 4.5, 25);

-- Insert sample client user (password is 'client123' hashed with BCrypt)
--INSERT INTO utilisateur (nom_complet, email, password, ville, role, biographie, photo, telephone, rating, completed_services) VALUES
--('Fatima Alaoui', 'fatima@skilltrade.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Marrakech', 'CLIENT', 'Entrepreneure cherchant des services de qualité', NULL, '+212622222222', 0.0, 0);
