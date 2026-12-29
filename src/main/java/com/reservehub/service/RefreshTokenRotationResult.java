package com.reservehub.service;

import com.reservehub.entity.Users;

record RefreshTokenRotationResult(Users user, String refreshToken) {
}