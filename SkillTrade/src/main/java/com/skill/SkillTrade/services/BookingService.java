package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.BookingRepository;

@Service
public class BookingService {
    
    private final BookingRepository bookingRepository;
    
    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }
    
    /**
     * Crée une nouvelle réservation
     * 
     * @param service Le service à réserver
     * @param client Le client qui fait la réservation
     * @param message Le message du client
     * @param bookingDate La date de la réservation
     * @return La réservation créée
     */
    public Booking createBooking(SkillService service, Utilisateur client, String message, LocalDateTime bookingDate) {
        Booking booking = new Booking();
        booking.setService(service);
        booking.setClient(client);
        booking.setMessage(message);
        booking.setBookingDate(bookingDate);
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        
        return bookingRepository.save(booking);
    }
    
    public List<Booking> getBookingsByClient(Utilisateur client) {
        return bookingRepository.findByClient(client);
    }
    
    public List<Booking> getBookingsByProvider(Utilisateur provider) {
        return bookingRepository.findByService_Provider(provider);
    }
    
    public List<Booking> getPendingBookingsByProvider(Utilisateur provider) {
        return bookingRepository.findByService_ProviderAndStatus(provider, BookingStatus.PENDING);
    }

    public List<Booking> getCompletedBookingsByProvider(Utilisateur provider) {
        return bookingRepository.findByService_ProviderAndStatus(provider, BookingStatus.COMPLETED);
    }
    
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }
    
    public Booking updateBookingStatus(Long bookingId, BookingStatus status) {
        Booking booking = getBookingById(bookingId);
        if (booking != null) {
            booking.setStatus(status);
            return bookingRepository.save(booking);
        }
        return null;
    }
    
    /**
     * Annule une réservation
     * 
     * @param bookingId L'ID de la réservation à annuler
     */
    public void cancelBooking(Long bookingId) {
        updateBookingStatus(bookingId, BookingStatus.CANCELLED);
    }
    
    /**
     * Accepte une réservation
     * 
     * @param bookingId L'ID de la réservation à accepter
     */
    public void acceptBooking(Long bookingId) {
        updateBookingStatus(bookingId, BookingStatus.ACCEPTED);
    }
    
    /**
     * Rejette une réservation
     *
     * @param bookingId L'ID de la réservation à rejeter
     */
    public void rejectBooking(Long bookingId) {
        updateBookingStatus(bookingId, BookingStatus.REJECTED);
    }

    /**
     * Récupère les réservations actives pour un client
     *
     * @param clientId L'ID du client
     * @return Liste des réservations actives
     */
    public List<Booking> getActiveBookingsForClient(Long clientId) {
        return bookingRepository.findByClientAndStatus(new Utilisateur(clientId), BookingStatus.ACCEPTED);
    }

    /**
     * Récupère les réservations récentes pour un client
     *
     * @param clientId L'ID du client
     * @return Liste des réservations récentes
     */
    public List<Booking> getRecentBookingsForClient(Long clientId) {
        return bookingRepository.findByClient(new Utilisateur(clientId));
    }

    /**
     * Récupère les rendez-vous à venir pour un client
     *
     * @param clientId L'ID du client
     * @return Liste des rendez-vous à venir
     */
    public List<Booking> getUpcomingAppointmentsForClient(Long clientId) {
        return bookingRepository.findByClientAndStatus(new Utilisateur(clientId), BookingStatus.ACCEPTED);
    }
}
