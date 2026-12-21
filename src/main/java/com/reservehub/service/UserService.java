package com.reservehub.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.UserRequestDTO;
import com.reservehub.dto.UserResponseDTO;
import com.reservehub.dto.UserUpdateRequestDTO;
import com.reservehub.entity.Organization;
import com.reservehub.entity.Users;
import com.reservehub.enums.RoleEnum;
import com.reservehub.exception.DuplicateRecordException;
import com.reservehub.exception.InvalidDetailsException;
import com.reservehub.exception.RecordNotFoundException;
import com.reservehub.repository.OrganizationRepository;
import com.reservehub.repository.UserRepository;
import com.reservehub.security.CurrentUserService;
import com.reservehub.security.UserPrincipal;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final OrganizationRepository organizationRepository;
	private final CurrentUserService currentUserService;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			OrganizationRepository organizationRepository, CurrentUserService currentUserService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.organizationRepository = organizationRepository;
		this.currentUserService = currentUserService;
	}

	@Transactional
	public UserResponseDTO createUser(UserRequestDTO userRequestDTO) {

		if (!(currentUserService.getCurrentUser() != null
				&& currentUserService.getCurrentOrganizationId().equals(userRequestDTO.getOrganizationId()))) {

			throw new InvalidDetailsException(
					"Admin is not authorized to create a user belonging to different organization");
		}

		if (userRepository.existsByEmailAndOrganization_Id(userRequestDTO.getEmail(),
				userRequestDTO.getOrganizationId())) {

			throw new DuplicateRecordException("Email already exists");
		}

		if (userRequestDTO.getRole() != RoleEnum.EMPLOYEE) {
			throw new InvalidDetailsException("Not authorized to assign this role");
		}

		Integer currentUserId = currentUserService.getCurrentUserId();
		Users currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new RecordNotFoundException("Current user not found"));

		Organization organization = organizationRepository.findById(userRequestDTO.getOrganizationId())
				.orElseThrow(() -> new RecordNotFoundException("Organization not found"));

		Users user = new Users();
		user.setName(userRequestDTO.getName());
		user.setEmail(userRequestDTO.getEmail());
		user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
		user.setOrganization(organization);
		user.setRole(userRequestDTO.getRole());
		user.setCreatedBy(currentUser);
		user.setUpdatedBy(currentUser);
		Users savedUser = userRepository.save(user);

		UserResponseDTO userResponseDTO = new UserResponseDTO();
		userResponseDTO.setId(savedUser.getId());
		userResponseDTO.setEmail(savedUser.getEmail());
		userResponseDTO.setName(savedUser.getName());
		userResponseDTO.setOrganizationId(savedUser.getOrganization().getId());
		userResponseDTO.setRole(savedUser.getRole());

		return userResponseDTO;

	}

	@Transactional
	public UserResponseDTO updateUser(Integer userId, UserUpdateRequestDTO userRequestDTO) {

		UserPrincipal currentUser = currentUserService.getCurrentUser();

		if (!currentUser.organizationId().equals(userRequestDTO.getOrganizationId())) {
			throw new InvalidDetailsException(
					"Admin is not authorized to update users belonging to different organizations");
		}

		Integer organizationId = userRequestDTO.getOrganizationId();

		Users user = userRepository.findByIdAndOrganization_Id(userId, organizationId)
				.orElseThrow(() -> new RecordNotFoundException("User not found"));

		if (!user.getEmail().equalsIgnoreCase(userRequestDTO.getEmail()) && userRepository
				.existsByEmailAndOrganization_IdAndIdNot(userRequestDTO.getEmail(), organizationId, userId)) {

			throw new DuplicateRecordException("Email already exists");
		}

		user.setName(userRequestDTO.getName());
		user.setEmail(userRequestDTO.getEmail());
		user.setRole(userRequestDTO.getRole());

		if (userRequestDTO.getPassword() != null && !userRequestDTO.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
		}

		Users updatedUser = userRepository.save(user);

		UserResponseDTO response = new UserResponseDTO();
		response.setId(updatedUser.getId());
		response.setName(updatedUser.getName());
		response.setEmail(updatedUser.getEmail());
		response.setOrganizationId(organizationId);
		response.setRole(updatedUser.getRole());

		return response;
	}

	@Transactional
	public void deleteUser(Integer userId, Integer organizationId) {

		UserPrincipal currentUser = currentUserService.getCurrentUser();

		if (!currentUser.organizationId().equals(organizationId)) {
			throw new InvalidDetailsException(
					"Admin is not authorized to delete users belonging to different organizations");
		}

		Users user = userRepository.findByIdAndOrganization_Id(userId, organizationId)
				.orElseThrow(() -> new RecordNotFoundException("User not found"));

		user.setIsActive(false);

		Users updatedBy = userRepository.getReferenceById(currentUser.userId());
		user.setUpdatedBy(updatedBy);

		userRepository.save(user);
	}
}