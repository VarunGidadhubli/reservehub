package com.reservehub.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.ReservationCreateRequestDTO;
import com.reservehub.dto.ReservationCreateResponseDTO;
import com.reservehub.entity.Organization;
import com.reservehub.entity.Reservation;
import com.reservehub.entity.Room;
import com.reservehub.entity.Users;
import com.reservehub.enums.ReservationStatus;
import com.reservehub.exception.DuplicateRecordException;
import com.reservehub.exception.InvalidDetailsException;
import com.reservehub.exception.RecordNotFoundException;
import com.reservehub.repository.OrganizationRepository;
import com.reservehub.repository.ReservationRepository;
import com.reservehub.repository.RoomRepository;
import com.reservehub.repository.UserRepository;
import com.reservehub.security.CurrentUserService;

@Service
public class ReservationService {

	private final ReservationRepository reservationRepository;
	private final CurrentUserService currentUserService;
	private final RoomRepository roomRepository;
	private final UserRepository userRepository;
	private final OrganizationRepository organizationRepository;

	public ReservationService(ReservationRepository reservationRepository, CurrentUserService currentUserService,
			RoomRepository roomRepository, UserRepository userRepository,
			OrganizationRepository organizationRepository) {
		this.reservationRepository = reservationRepository;
		this.currentUserService = currentUserService;
		this.roomRepository = roomRepository;
		this.userRepository = userRepository;
		this.organizationRepository = organizationRepository;
	}

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public ReservationCreateResponseDTO createResponseDTO(ReservationCreateRequestDTO reservationCreateRequestDTO) {

		Integer currentUserId = currentUserService.getCurrentUserId();
		Users currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new RecordNotFoundException("Current user not found"));

		if (!currentUserService.getCurrentOrganizationId()
		        .equals(reservationCreateRequestDTO.getOrganizationId())) {
		    throw new InvalidDetailsException("User does not belong to the requested organization");
		}

		Organization organization = organizationRepository.findById(reservationCreateRequestDTO.getOrganizationId())
				.orElseThrow(() -> new RecordNotFoundException("Organization not found"));

		Room room = roomRepository.findByIdAndOrganizationIdForUpdate(reservationCreateRequestDTO.getRoomId(),reservationCreateRequestDTO.getOrganizationId())
			        .orElseThrow(() -> new RecordNotFoundException("Room not found"));
		
		if (!reservationCreateRequestDTO.getEndTime().isAfter(reservationCreateRequestDTO.getStartTime())) {
		    throw new InvalidDetailsException("End time must be after start time");
		}
		
		LocalDateTime now = LocalDateTime.now();

		// Handle conflict for an existing reservation
		boolean doesBookingAlreadyExists = reservationRepository.existsOverlappingReservation(
				reservationCreateRequestDTO.getRoomId(), organization.getId(),
				reservationCreateRequestDTO.getStartTime(), reservationCreateRequestDTO.getEndTime(), now);

		if (doesBookingAlreadyExists) {
			throw new DuplicateRecordException("The room is already booked for the provided time slot");
		}

		Reservation reservation = new Reservation();
		reservation.setOrganization(organization);
		reservation.setRoom(room);
		reservation.setUser(currentUser);
		reservation.setStartTime(reservationCreateRequestDTO.getStartTime());
		reservation.setEndTime(reservationCreateRequestDTO.getEndTime());
		reservation.setStatus(ReservationStatus.PENDING);
		reservation.setExpiresAt(now.plusMinutes(5));
		Reservation savedReservation = reservationRepository.save(reservation);

		return new ReservationCreateResponseDTO(savedReservation.getId(), savedReservation.getOrganization().getId(),
				savedReservation.getRoom().getId(), currentUserId, savedReservation.getStartTime(),
				savedReservation.getEndTime(), savedReservation.getStatus());
	}
}