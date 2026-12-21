package com.reservehub.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.OrganizationCreateRequestDTO;
import com.reservehub.dto.OrganizationCreateResponseDTO;
import com.reservehub.dto.OrganizationLocationCreateRequestDTO;
import com.reservehub.dto.OrganizationLocationCreateResponseDTO;
import com.reservehub.dto.OrganizationLocationUpdateRequestDTO;
import com.reservehub.dto.OrganizationUpdateRequestDTO;
import com.reservehub.dto.RoomCreateRequestDTO;
import com.reservehub.dto.RoomCreateResponseDTO;
import com.reservehub.dto.RoomUpdateRequestDTO;
import com.reservehub.entity.Organization;
import com.reservehub.entity.OrganizationLocation;
import com.reservehub.entity.Room;
import com.reservehub.entity.Users;
import com.reservehub.exception.RecordNotFoundException;
import com.reservehub.repository.OrganizationLocationRepository;
import com.reservehub.repository.OrganizationRepository;
import com.reservehub.repository.RoomRepository;
import com.reservehub.repository.UserRepository;
import com.reservehub.security.CurrentUserService;

@Service
public class OrganizationService {

	private final OrganizationRepository organizationRepository;
	private final OrganizationLocationRepository organizationLocationRepository;
	private final RoomRepository roomRepository;
	private final UserRepository userRepository;
	private final CurrentUserService currentUserService;

	public OrganizationService(OrganizationRepository organizationRepository,
			OrganizationLocationRepository organizationLocationRepository, RoomRepository roomRepository,
			UserRepository userRepository, CurrentUserService currentUserService) {
		this.organizationRepository = organizationRepository;
		this.organizationLocationRepository = organizationLocationRepository;
		this.roomRepository = roomRepository;
		this.currentUserService = currentUserService;
		this.userRepository = userRepository;
	}

	@Transactional
	public OrganizationCreateResponseDTO createOrganization(OrganizationCreateRequestDTO request) {

		Integer currentUserId = currentUserService.getCurrentUserId();
		Users currentUser = userRepository.getReferenceById(currentUserId);

		// 1. Create and save Organization
		Organization organization = new Organization();
		organization.setName(request.getName());
		organization.setEmail(request.getEmail());
		organization.setIsActive(true); // default is true
		organization.setCreatedBy(currentUser);
		organization.setUpdatedBy(currentUser);

		organization = organizationRepository.save(organization);

		// 2. Prepare Organization response
		OrganizationCreateResponseDTO organizationResponse = new OrganizationCreateResponseDTO();

		organizationResponse.setId(organization.getId());
		organizationResponse.setName(organization.getName());
		organizationResponse.setEmail(organization.getEmail());

		List<OrganizationLocationCreateResponseDTO> locationResponses = new ArrayList<>();

		// 3. Create and save Locations
		for (OrganizationLocationCreateRequestDTO locationDTO : request.getLocations()) {

			OrganizationLocation location = new OrganizationLocation();
			location.setCountry(locationDTO.getCountry());
			location.setState(locationDTO.getState());
			location.setCity(locationDTO.getCity());
			location.setAddress(locationDTO.getAddress());
			location.setPostalCode(locationDTO.getPostalCode());
			location.setFloorNo(locationDTO.getFloorNo());
			location.setOrganization(organization);
			location.setIsActive(true);
			location.setCreatedBy(currentUser);
			location.setUpdatedBy(currentUser);

			location = organizationLocationRepository.save(location);

			// 4. Prepare Location response
			OrganizationLocationCreateResponseDTO locationResponse = new OrganizationLocationCreateResponseDTO();

			locationResponse.setId(location.getId());
			locationResponse.setCountry(location.getCountry());
			locationResponse.setState(location.getState());
			locationResponse.setCity(location.getCity());
			locationResponse.setAddress(location.getAddress());
			locationResponse.setPostalCode(location.getPostalCode());
			locationResponse.setFloorNo(location.getFloorNo());

			List<RoomCreateResponseDTO> roomResponses = new ArrayList<>();

			// 5. Create and save Rooms
			for (RoomCreateRequestDTO roomDTO : locationDTO.getRooms()) {

				Room room = new Room();
				room.setName(roomDTO.getName());
				room.setCapacity(roomDTO.getCapacity());
				room.setOrganizationLocation(location);
				room.setIsActive(true);
				room.setCreatedBy(currentUser);
				room.setUpdatedBy(currentUser);

				room = roomRepository.save(room);

				// 6. Prepare Room response
				RoomCreateResponseDTO roomResponse = new RoomCreateResponseDTO();

				roomResponse.setId(room.getId());
				roomResponse.setName(room.getName());
				roomResponse.setCapacity(room.getCapacity());

				roomResponses.add(roomResponse);
			}

			// 7. Attach Rooms to Location response
			locationResponse.setRooms(roomResponses);

			locationResponses.add(locationResponse);
		}

		// 8. Attach Locations to Organization response
		organizationResponse.setLocations(locationResponses);

		return organizationResponse;
	}

	@Transactional(readOnly = true)
	public OrganizationCreateResponseDTO getOrganizationById(Integer organizationId) {

		// 1. Retrieve Organization
		Organization organization = organizationRepository.findById(organizationId)
				.orElseThrow(() -> new RecordNotFoundException("Organization id not found"));

		// 2. Retrieve Locations
		List<OrganizationLocation> locations = organizationLocationRepository.findByOrganization_Id(organizationId);

		// 3. Collect Location IDs
		List<Integer> locationIds = locations.stream().map(OrganizationLocation::getId).toList();

		// 4. Retrieve Rooms
		List<Room> rooms = locationIds.isEmpty() ? List.of()
				: roomRepository.findByOrganization_IdAndOrganizationLocation_IdIn(organizationId, locationIds);

		// 5. Group Rooms by Location ID
		Map<Integer, List<Room>> roomsByLocation = rooms.stream()
				.collect(Collectors.groupingBy(room -> room.getOrganizationLocation().getId()));

		// 6. Build Location Response DTOs
		List<OrganizationLocationCreateResponseDTO> locationResponses = new ArrayList<>();

		for (OrganizationLocation location : locations) {

			OrganizationLocationCreateResponseDTO locationResponse = new OrganizationLocationCreateResponseDTO();

			locationResponse.setId(location.getId());
			locationResponse.setCountry(location.getCountry());
			locationResponse.setState(location.getState());
			locationResponse.setCity(location.getCity());
			locationResponse.setAddress(location.getAddress());
			locationResponse.setPostalCode(location.getPostalCode());
			locationResponse.setFloorNo(location.getFloorNo());

			List<RoomCreateResponseDTO> roomResponses = roomsByLocation.getOrDefault(location.getId(), List.of())
					.stream().map(room -> new RoomCreateResponseDTO(room.getId(), room.getName(), room.getCapacity()))
					.toList();

			locationResponse.setRooms(roomResponses);

			locationResponses.add(locationResponse);
		}

		// 7. Build Organization Response DTO
		OrganizationCreateResponseDTO response = new OrganizationCreateResponseDTO();

		response.setId(organization.getId());
		response.setName(organization.getName());
		response.setEmail(organization.getEmail());
		response.setLocations(locationResponses);

		return response;
	}

	@Transactional
	public OrganizationCreateResponseDTO updateOrganization(Integer organizationId,
			OrganizationUpdateRequestDTO request) {

		Integer currentUserId = currentUserService.getCurrentUserId();
		Users currentUser = userRepository.getReferenceById(currentUserId);

		Organization organization = organizationRepository.findById(organizationId)
				.orElseThrow(() -> new RecordNotFoundException("Organization id not found"));

		// Update organization
		organization.setName(request.getName());
		organization.setEmail(request.getEmail());
		organization.setUpdatedBy(currentUser);

		List<OrganizationLocationCreateResponseDTO> locationResponses = new ArrayList<>();

		// Update or create locations
		for (OrganizationLocationUpdateRequestDTO locationDTO : request.getLocations()) {

			OrganizationLocation location;

			if (locationDTO.getId() != null) {

				location = organizationLocationRepository
						.findByIdAndOrganization_Id(locationDTO.getId(), organizationId)
						.orElseThrow(() -> new RecordNotFoundException("Location id not found"));

			} else {

				location = new OrganizationLocation();
				location.setOrganization(organization);
				location.setIsActive(true);
				location.setCreatedBy(currentUser);
			}

			location.setCountry(locationDTO.getCountry());
			location.setState(locationDTO.getState());
			location.setCity(locationDTO.getCity());
			location.setAddress(locationDTO.getAddress());
			location.setPostalCode(locationDTO.getPostalCode());
			location.setFloorNo(locationDTO.getFloorNo());
			location.setUpdatedBy(currentUser);

			location = organizationLocationRepository.save(location);

			// Prepare location response
			OrganizationLocationCreateResponseDTO locationResponse = new OrganizationLocationCreateResponseDTO();

			locationResponse.setId(location.getId());
			locationResponse.setCountry(location.getCountry());
			locationResponse.setState(location.getState());
			locationResponse.setCity(location.getCity());
			locationResponse.setAddress(location.getAddress());
			locationResponse.setPostalCode(location.getPostalCode());
			locationResponse.setFloorNo(location.getFloorNo());

			List<RoomCreateResponseDTO> roomResponses = new ArrayList<>();

			// Update or create rooms
			for (RoomUpdateRequestDTO roomDTO : locationDTO.getRooms()) {

				Room room;

				if (roomDTO.getId() != null) {

					room = roomRepository
							.findByIdAndOrganization_IdAndOrganizationLocation_Id(roomDTO.getId(), organizationId,
									location.getId())
							.orElseThrow(() -> new RecordNotFoundException("Room id not found"));

				} else {

					room = new Room();
					room.setOrganization(organization);
					room.setOrganizationLocation(location);
					room.setIsActive(true);
					room.setCreatedBy(currentUser);
				}

				room.setName(roomDTO.getName());
				room.setCapacity(roomDTO.getCapacity());
				room.setUpdatedBy(currentUser);

				room = roomRepository.save(room);

				// Prepare room response
				RoomCreateResponseDTO roomResponse = new RoomCreateResponseDTO();

				roomResponse.setId(room.getId());
				roomResponse.setName(room.getName());
				roomResponse.setCapacity(room.getCapacity());

				roomResponses.add(roomResponse);
			}

			locationResponse.setRooms(roomResponses);
			locationResponses.add(locationResponse);
		}

		// Prepare organization response
		OrganizationCreateResponseDTO response = new OrganizationCreateResponseDTO();

		response.setId(organization.getId());
		response.setName(organization.getName());
		response.setEmail(organization.getEmail());
		response.setLocations(locationResponses);

		return response;
	}

}