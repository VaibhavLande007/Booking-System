package com.vaibhav.booking_system.service;

import com.vaibhav.booking_system.dto.ReservationDto;
import com.vaibhav.booking_system.entity.Reservation;
import com.vaibhav.booking_system.entity.ReservationStatus;
import com.vaibhav.booking_system.entity.Resource;
import com.vaibhav.booking_system.entity.User;
import com.vaibhav.booking_system.exception.ResourceNotFoundException;
import com.vaibhav.booking_system.exception.UnauthorizedException;
import com.vaibhav.booking_system.security.UserPrincipal;
import com.vaibhav.booking_system.repository.ReservationRepository;
import com.vaibhav.booking_system.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserService userService;

    public Page<ReservationDto> getReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {
        UserPrincipal currentUser = getCurrentUser();

        if ("ADMIN".equals(currentUser.role())) {
            return reservationRepository.findWithFilters(status, minPrice, maxPrice, pageable)
                    .map(this::toDto);
        } else {
            return reservationRepository.findByUserIdWithFilters(
                            currentUser.id(), status, minPrice, maxPrice, pageable)
                    .map(this::toDto);
        }
    }

    public ReservationDto getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        UserPrincipal currentUser = getCurrentUser();

        // Users can only view their own reservations, admins can view all
        if (!"ADMIN".equals(currentUser.role()) && !reservation.getUser().getId().equals(currentUser.id())) {
            throw new UnauthorizedException("You can only view your own reservations");
        }

        return toDto(reservation);
    }

    public ReservationDto createReservation(ReservationDto dto) {
        UserPrincipal currentUser = getCurrentUser();

        // For USER role, userId must derive from JWT principal
        User user = userService.findByUsername(currentUser.username());

        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + dto.getResourceId()));

        // Optional: Check for overlapping reservations
        if (dto.getStartTime() != null && dto.getEndTime() != null) {
            List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
                    dto.getResourceId(), dto.getStartTime(), dto.getEndTime());
            if (!overlapping.isEmpty()) {
                throw new IllegalArgumentException("Resource is already booked for the specified time period");
            }
        }

        Reservation reservation = new Reservation();
        reservation.setResource(resource);
        reservation.setUser(user);
        reservation.setStatus(dto.getStatus());
        reservation.setPrice(dto.getPrice());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());

        Reservation saved = reservationRepository.save(reservation);
        return toDto(saved);
    }

    public ReservationDto updateReservation(Long id, ReservationDto dto) {
        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        UserPrincipal currentUser = getCurrentUser();

        // Users can only update their own reservations, admins can update all
        if (!"ADMIN".equals(currentUser.role()) && !existing.getUser().getId().equals(currentUser.id())) {
            throw new UnauthorizedException("You can only update your own reservations");
        }

        // Update fields
        if (dto.getResourceId() != null && !dto.getResourceId().equals(existing.getResource().getId())) {
            Resource resource = resourceRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + dto.getResourceId()));
            existing.setResource(resource);
        }

        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }
        if (dto.getPrice() != null) {
            existing.setPrice(dto.getPrice());
        }
        if (dto.getStartTime() != null) {
            existing.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            existing.setEndTime(dto.getEndTime());
        }

        Reservation updated = reservationRepository.save(existing);
        return toDto(updated);
    }

    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        UserPrincipal currentUser = getCurrentUser();

        // Users can only delete their own reservations, admins can delete all
        if (!"ADMIN".equals(currentUser.role()) && !reservation.getUser().getId().equals(currentUser.id())) {
            throw new UnauthorizedException("You can only delete your own reservations");
        }

        reservationRepository.delete(reservation);
    }

    private UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (UserPrincipal) authentication.getPrincipal();
    }

    private ReservationDto toDto(Reservation reservation) {
        ReservationDto dto = new ReservationDto();
        dto.setId(reservation.getId());
        dto.setResourceId(reservation.getResource().getId());
        dto.setResourceName(reservation.getResource().getName());
        dto.setUserId(reservation.getUser().getId());
        dto.setUsername(reservation.getUser().getUsername());
        dto.setStatus(reservation.getStatus());
        dto.setPrice(reservation.getPrice());
        dto.setStartTime(reservation.getStartTime());
        dto.setEndTime(reservation.getEndTime());
        dto.setCreatedAt(reservation.getCreatedAt());
        dto.setUpdatedAt(reservation.getUpdatedAt());
        return dto;
    }
}