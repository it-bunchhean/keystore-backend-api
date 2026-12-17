package com.it_chhean.ecommerce.identity.application.service;

import com.it_chhean.ecommerce.identity.application.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse findById(Long id);

    List<UserResponse> findAllUsers();

    void deleteUser(Long id);

}
