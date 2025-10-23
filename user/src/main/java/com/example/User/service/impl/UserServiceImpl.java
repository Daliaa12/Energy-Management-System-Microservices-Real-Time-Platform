package com.example.User.service.impl;

import com.example.User.dto.DeviceDTO;
import com.example.User.model.AppUser;
import com.example.User.repository.UserRepository;
import com.example.User.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
@Service
@Transactional
public class UserServiceImpl implements UserService {
    private  final UserRepository userRepository;
    private final RestTemplate restTemplate;
    @Value("${device.service.url}")
    private String deviceServiceUrl;

    public UserServiceImpl(UserRepository userRepository, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
    }

    @Override
    public List<AppUser> findAll() {
        return (List<AppUser>) userRepository.findAll();
    }
    @Override
    public AppUser updateUser(AppUser user) {
        return userRepository.findById(user.getId()).map(existingUser -> {
            existingUser.setName(user.getName());
            existingUser.setRole(user.getRole());
            existingUser.setPassword(user.getPassword());
            return userRepository.save(existingUser);
        }).orElse(null);
    }
    @Override
    public AppUser findUserById(Long id) {
        return userRepository.findById(id).orElseThrow();
    }



    @Override
    public boolean deleteUser(Long id) {
        userRepository.deleteById(id);
        return userRepository.findById(id).isEmpty();
    }
    @Override
    public AppUser saveUser(AppUser user) {
        AppUser entity = new AppUser();
        entity.setRole(user.getRole());
        entity.setName(user.getName());
        entity.setPassword(user.getPassword());
        entity = userRepository.save(entity);
        return entity;
    }
    @Override
    public AppUser findByNameAndPassword(String username, String password) {
        return userRepository.findByNameAndPassword(username, password).orElse(null);
    }
    @Override
    public List<DeviceDTO> findDevicesByUserId(Long userId) {
        String url = deviceServiceUrl + "/api/devices/user/" + userId;
        ResponseEntity<List<DeviceDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<DeviceDTO>>() {}
        );
        return response.getBody();
    }



}
