package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.PaymentStatus;
import com.skill.SkillTrade.entities.PaymentTransaction;
import com.skill.SkillTrade.repositories.PaymentTransactionRepository;

/**
 * Service de paiement pour SkillTrade Maroc
 * 
 * Structure prête pour intégration avec :
 * - Stripe (recommandé pour paiements internationaux)
 * - PayPal (alternative populaire)
 * - Solutions locales marocaines (CIH, Attijari, etc.)
 * - CMI (Centre Monétique Interbancaire)
 * 
 * Pour intégrer Stripe :
 * 1. Ajouter la dépendance dans pom.xml:
 *    <dependency>
 *        <groupId>com.stripe</groupId>
 *        <artifactId>stripe-java</artifactId>
 *        <version>24.0.0</version>
 *    </dependency>
 * 
 * 2. Configurer les clés API dans application.properties:
 *    stripe.secret.key=sk_test_...
 *    stripe.publishable.key=pk_test_...
 * 
 * 3. Implémenter les méthodes avec l'API Stripe
 */
@Service
public class PaymentService {
    
    @Value("${payment.provider:simulation}")
    private String paymentProvider;
    
    @Value("${payment.currency:MAD}")
    private String currency;
    
    private final PaymentTransactionRepository paymentTransactionRepository;
    
    public PaymentService(PaymentTransactionRepository paymentTransactionRepository) {
        this.paymentTransactionRepository = paymentTransactionRepository;
    }
    
    /**
     * Traite un paiement pour une réservation
     * 
     * @param booking La réservation à payer
     * @param paymentMethod La méthode de paiement (card, paypal, bank_transfer, etc.)
     * @param paymentToken Le token de paiement (pour Stripe, PayPal, etc.)
     * @return PaymentResult contenant le statut et les détails
     */
    public PaymentResult processPayment(Booking booking, String paymentMethod, String paymentToken) {
        if (booking == null || booking.getService() == null) {
            return new PaymentResult(false, "Réservation invalide", null);
        }
        
        // Vérifier que le montant est valide
        if (booking.getService().getPrice() == null || booking.getService().getPrice() <= 0) {
            return new PaymentResult(false, "Montant invalide", null);
        }
        
        // Vérifier que la réservation est acceptée
        if (booking.getStatus() != BookingStatus.ACCEPTED) {
            return new PaymentResult(false, "La réservation doit être acceptée avant le paiement", null);
        }
        
        double amount = booking.getService().getPrice();
        String transactionId = UUID.randomUUID().toString();
        
        // Selon le provider configuré
        switch (paymentProvider.toLowerCase()) {
            case "stripe":
                return processStripePayment(booking, amount, paymentToken, transactionId);
            case "paypal":
                return processPayPalPayment(booking, amount, paymentToken, transactionId);
            case "cmi":
                return processCMIPayment(booking, amount, paymentToken, transactionId);
            default:
                // Mode simulation pour le développement
                return processSimulatedPayment(booking, amount, transactionId);
        }
    }
    
    /**
     * Génère un lien de paiement sécurisé
     */
    @Transactional
    public String generatePaymentLink(Booking booking) {
        if (booking == null) {
            return null;
        }
        
        String transactionId = UUID.randomUUID().toString();
        
        // Enregistrer la transaction en attente
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setBooking(booking);
        transaction.setAmount(booking.getService().getPrice());
        transaction.setStatus(PaymentStatus.PENDING);
        transaction.setPaymentProvider(paymentProvider);
        transaction.setCreatedAt(LocalDateTime.now());
        paymentTransactionRepository.save(transaction);
        
        // Générer le lien selon le provider
        switch (paymentProvider.toLowerCase()) {
            case "stripe":
                // return generateStripeCheckoutLink(booking, transactionId);
                return "/payment/process?bookingId=" + booking.getId() + "&transactionId=" + transactionId;
            case "paypal":
                // return generatePayPalLink(booking, transactionId);
                return "/payment/process?bookingId=" + booking.getId() + "&transactionId=" + transactionId;
            default:
                return "/payment/process?bookingId=" + booking.getId() + "&transactionId=" + transactionId;
        }
    }
    
    /**
     * Vérifie le statut d'un paiement
     */
    public PaymentResult verifyPayment(String transactionId) {
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(transactionId);
        if (transactionOpt.isEmpty()) {
            return new PaymentResult(false, "Transaction introuvable", null);
        }
        
        PaymentTransaction transaction = transactionOpt.get();
        
        // Dans une vraie implémentation, vérifier avec l'API du provider
        if (transaction.getStatus() == PaymentStatus.COMPLETED) {
            return new PaymentResult(true, "Paiement confirmé", transactionId);
        }
        
        return new PaymentResult(false, "Paiement en attente", transactionId);
    }
    
    /**
     * Récupère toutes les transactions d'une réservation
     */
    public List<PaymentTransaction> getTransactionsByBooking(Booking booking) {
        return paymentTransactionRepository.findByBookingOrderByCreatedAtDesc(booking);
    }
    
    /**
     * Récupère une transaction par son ID
     */
    public Optional<PaymentTransaction> getTransactionByTransactionId(String transactionId) {
        return paymentTransactionRepository.findByTransactionId(transactionId);
    }
    
    // Méthodes privées pour chaque provider
    
    @Transactional
    private PaymentResult processStripePayment(Booking booking, double amount, String paymentToken, String transactionId) {
        // TODO: Implémenter avec Stripe API
        // Exemple:
        // Stripe.apiKey = stripeSecretKey;
        // PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
        //     .setAmount((long)(amount * 100)) // Convertir en centimes
        //     .setCurrency(currency.toLowerCase())
        //     .setPaymentMethod(paymentToken)
        //     .setConfirm(true)
        //     .build();
        // PaymentIntent paymentIntent = PaymentIntent.create(params);
        
        // Enregistrer la transaction
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(transactionId);
        PaymentTransaction transaction;
        
        if (transactionOpt.isPresent()) {
            transaction = transactionOpt.get();
        } else {
            transaction = new PaymentTransaction();
            transaction.setTransactionId(transactionId);
            transaction.setBooking(booking);
            transaction.setCreatedAt(LocalDateTime.now());
        }
        
        transaction.setAmount(amount);
        transaction.setPaymentProvider("stripe");
        transaction.setPaymentMethod("card");
        transaction.setPaymentToken(paymentToken);
        transaction.setStatus(PaymentStatus.PENDING);
        paymentTransactionRepository.save(transaction);
        
        // Pour l'instant, simulation
        return processSimulatedPayment(booking, amount, transactionId);
    }
    
    @Transactional
    private PaymentResult processPayPalPayment(Booking booking, double amount, String paymentToken, String transactionId) {
        // TODO: Implémenter avec PayPal API
        // Enregistrer la transaction
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(transactionId);
        PaymentTransaction transaction;
        
        if (transactionOpt.isPresent()) {
            transaction = transactionOpt.get();
        } else {
            transaction = new PaymentTransaction();
            transaction.setTransactionId(transactionId);
            transaction.setBooking(booking);
            transaction.setCreatedAt(LocalDateTime.now());
        }
        
        transaction.setAmount(amount);
        transaction.setPaymentProvider("paypal");
        transaction.setPaymentMethod("paypal");
        transaction.setPaymentToken(paymentToken);
        transaction.setStatus(PaymentStatus.PENDING);
        paymentTransactionRepository.save(transaction);
        
        // Pour l'instant, simulation
        return processSimulatedPayment(booking, amount, transactionId);
    }
    
    @Transactional
    private PaymentResult processCMIPayment(Booking booking, double amount, String paymentToken, String transactionId) {
        // TODO: Implémenter avec CMI (Centre Monétique Interbancaire) pour le Maroc
        // Enregistrer la transaction
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(transactionId);
        PaymentTransaction transaction;
        
        if (transactionOpt.isPresent()) {
            transaction = transactionOpt.get();
        } else {
            transaction = new PaymentTransaction();
            transaction.setTransactionId(transactionId);
            transaction.setBooking(booking);
            transaction.setCreatedAt(LocalDateTime.now());
        }
        
        transaction.setAmount(amount);
        transaction.setPaymentProvider("cmi");
        transaction.setPaymentMethod("bank_transfer");
        transaction.setPaymentToken(paymentToken);
        transaction.setStatus(PaymentStatus.PENDING);
        paymentTransactionRepository.save(transaction);
        
        // Pour l'instant, simulation
        return processSimulatedPayment(booking, amount, transactionId);
    }
    
    @Transactional
    private PaymentResult processSimulatedPayment(Booking booking, double amount, String transactionId) {
        // Simulation de paiement réussi
        Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(transactionId);
        PaymentTransaction transaction;
        
        if (transactionOpt.isPresent()) {
            transaction = transactionOpt.get();
        } else {
            transaction = new PaymentTransaction();
            transaction.setTransactionId(transactionId);
            transaction.setBooking(booking);
            transaction.setCreatedAt(LocalDateTime.now());
        }
        
        transaction.setAmount(amount);
        transaction.setStatus(PaymentStatus.COMPLETED);
        transaction.setPaymentProvider(paymentProvider);
        transaction.setPaymentMethod("simulation");
        transaction.setCompletedAt(LocalDateTime.now());
        paymentTransactionRepository.save(transaction);
        
        return new PaymentResult(true, "Paiement simulé avec succès", transactionId);
    }
    
    /**
     * Classe pour représenter le résultat d'un paiement
     */
    public static class PaymentResult {
        private final boolean success;
        private final String message;
        private final String transactionId;
        
        public PaymentResult(boolean success, String message, String transactionId) {
            this.success = success;
            this.message = message;
            this.transactionId = transactionId;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getTransactionId() { return transactionId; }
    }
}

