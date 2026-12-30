package com.reservehub.service;

import java.time.LocalDateTime;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.ReservationCreateRequestDTO;
import com.reservehub.dto.ReservationCreateResponseDTO;
import com.reservehub.dto.ReservationUpdateRequestDTO;
import com.reservehub.entity.Organization;
import com.reservehub.entity.Reservation;
import com.reservehub.entity.Room;
import com.reservehub.entity.Users;
import com.reservehub.enums.ReservationStatus;
import com.reservehub.enums.RoleEnum;
import com.reservehub.event.ReservationCreatedEvent;
import com.reservehub.exception.DuplicateRecordException;
import com.reservehub.exception.InvalidDetailsException;
import com.reservehub.exception.RecordNotFoundException;
import com.reservehub.repository.OrganizationRepository;
import com.reservehub.repository.ReservationRepository;
import com.reservehub.repository.RoomRepository;
import com.reservehub.repository.UserRepository;
import com.reservehub.security.CurrentUserService;
import com.reservehub.security.UserPrincipal;

@Service
public class ReservationService {

	private final ReservationRepository reservationRepository;
	private final CurrentUserService currentUserService;
	private final RoomRepository roomRepository;
	private final UserRepository userRepository;
	private final OrganizationRepository organizationRepository;
	private final ApplicationEventPublisher eventPublisher;

	public ReservationService(ReservationRepository reservationRepository, CurrentUserService currentUserService,
			RoomRepository roomRepository, UserRepository userRepository, OrganizationRepository organizationRepository,
			ApplicationEventPublisher eventPublisher) {
		this.reservationRepository = reservationRepository;
		this.currentUserService = currentUserService;
		this.roomRepository = roomRepository;
		this.userRepository = userRepository;
		this.organizationRepository = organizationRepository;
		this.eventPublisher = eventPublisher;
	}

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public ReservationCreateResponseDTO createResponseDTO(ReservationCreateRequestDTO reservationCreateRequestDTO) {

		Integer currentUserId = currentUserService.getCurrentUserId();
		Users currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new RecordNotFoundException("Current user not found"));

		if (!currentUserService.getCurrentOrganizationId().equals(reservationCreateRequestDTO.getOrganizationId())) {
			throw new InvalidDetailsException("User does not belong to the requested organization");
		}

		Organization organization = organizationRepository.findById(reservationCreateRequestDTO.getOrganizationId())
				.orElseThrow(() -> new RecordNotFoundException("Organization not found"));

		Room room = roomRepository
				.findByIdAndOrganizationIdForUpdate(reservationCreateRequestDTO.getRoomId(),
						reservationCreateRequestDTO.getOrganizationId())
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
		
		eventPublisher.publishEvent(new ReservationCreatedEvent(savedReservation.getId()));

		return new ReservationCreateResponseDTO(savedReservation.getId(), savedReservation.getOrganization().getId(),
				savedReservation.getRoom().getId(), currentUserId, savedReservation.getStartTime(),
				savedReservation.getEndTime(), savedReservation.getStatus());
	}

	@Transactional
	public ReservationCreateResponseDTO updateReservation(ReservationUpdateRequestDTO requestDTO) {

		UserPrincipal currentUser = currentUserService.getCurrentUser();

		Integer organizationId = currentUser.organizationId();

		if (requestDTO.getStatus() != ReservationStatus.CONFIRMED
				&& requestDTO.getStatus() != ReservationStatus.REJECTED) {
			throw new InvalidDetailsException("Reservation can only be confirmed or rejected");
		}

		Reservation reservation = reservationRepository
				.findByIdAndOrganizationIdForUpdate(requestDTO.getReservationId(), organizationId)
				.orElseThrow(() -> new RecordNotFoundException("Reservation not found"));

		Users user = userRepository.findById(currentUser.userId())
				.orElseThrow(() -> new RecordNotFoundException("Current user not found"));

		if (user.getRole() != RoleEnum.ORG_ADMIN) {
			throw new InvalidDetailsException("Only Organization Admin can review reservations");
		}

		if (reservation.getStatus() != ReservationStatus.PENDING) {
			throw new InvalidDetailsException("Only pending reservations can be updated");
		}

		LocalDateTime now = LocalDateTime.now();

		if (!reservation.getExpiresAt().isAfter(now)) {
			reservation.setStatus(ReservationStatus.EXPIRED);
			reservationRepository.save(reservation);

			return mapToResponseDTO(reservation);
		}

		reservation.setStatus(requestDTO.getStatus());
		Reservation updatedReservation = reservationRepository.save(reservation);

		return mapToResponseDTO(updatedReservation);
	}

	@Transactional
	public String cancelReservation(Integer reservationId) {

		UserPrincipal currentUser = currentUserService.getCurrentUser();

		Integer currentUserId = currentUser.userId();
		Integer organizationId = currentUser.organizationId();

		Reservation reservation = reservationRepository
				.findByIdAndOrganizationIdForUpdate(reservationId, organizationId)
				.orElseThrow(() -> new RecordNotFoundException("Reservation not found"));

		if (!reservation.getUser().getId().equals(currentUserId)) {
			throw new InvalidDetailsException("You can only cancel your own reservations");
		}

		if (reservation.getStatus() != ReservationStatus.PENDING
				&& reservation.getStatus() != ReservationStatus.CONFIRMED) {
			throw new InvalidDetailsException("Only pending or confirmed reservations can be cancelled");
		}

		reservation.setStatus(ReservationStatus.CANCELLED);

		Reservation cancelledReservation = reservationRepository.save(reservation);

		if (cancelledReservation.getStatus().equals(ReservationStatus.CANCELLED))
			return "Cancelled successfully";
		else
			return "Failed cancellation";

	}

	private ReservationCreateResponseDTO mapToResponseDTO(Reservation reservation) {

		return new ReservationCreateResponseDTO(reservation.getId(), reservation.getOrganization().getId(),
				reservation.getRoom().getId(), reservation.getUser().getId(), reservation.getStartTime(),
				reservation.getEndTime(), reservation.getStatus());
	}
}