package com.reservehub.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservehub.dto.LoginRequestDTO;
import com.reservehub.dto.LoginResponseDTO;
import com.reservehub.dto.RefreshTokenRequestDTO;
import com.reservehub.service.LoginService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

	private final LoginService loginService;

	public LoginController(LoginService loginService) {
		this.loginService = loginService;
	}

	@PostMapping("/login")
	public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO requestDTO) {

		LoginResponseDTO loginResponseDTO = loginService.login(requestDTO);

		return loginResponseDTO;
	}

	@PostMapping("/refresh")
	public LoginResponseDTO refreshToken(@Valid @RequestBody RefreshTokenRequestDTO requestDTO) {

		LoginResponseDTO loginResponse = loginService.refreshToken(requestDTO.getRefreshToken());

		return loginResponse;
	}

	@PostMapping("/logout")
	public void logout(@Valid @RequestBody RefreshTokenRequestDTO requestDTO) {
		loginService.logout(requestDTO.getRefreshToken());
	}
}