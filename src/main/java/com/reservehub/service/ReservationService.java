package com.reservehub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.ReservationCreateRequestDTO;
import com.reservehub.dto.ReservationCreateResponseDTO;
import com.reservehub.entity.Organization;
import com.reservehub.entity.Users;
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

	public ReservationService(ReservationRepository reservationRepository, CurrentUserService currentUserService, RoomRepository roomRepository, 
			UserRepository userRepository, OrganizationRepository organizationRepository) {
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

		if (!(currentUserService.getCurrentUser() != null && currentUserService.getCurrentOrganizationId()
				.equals(reservationCreateRequestDTO.getOrganizationId()))) {

			throw new InvalidDetailsException(
					"User should belong to the organization for requesting a romm reservation");
		}

		Organization organization = organizationRepository.findById(reservationCreateRequestDTO.getOrganizationId())
				.orElseThrow(() -> new RecordNotFoundException("Organization not found"));

		// Handle conflict, like if a reservation already exists for the time slot provided then reject the request, already booked.
		reservationRepository.existsOverlappingReservation(currentUserId, currentUserId, null, null, null);
		
		//Org, user, room, needed to save the record

		return null;
	}
}