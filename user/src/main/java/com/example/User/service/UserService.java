package com.example.User.service;

import com.example.User.dto.DeviceDTO;
import com.example.User.model.AppUser;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public interface UserService {
    List<AppUser> findAll();
    AppUser saveUser(AppUser user);
    public AppUser updateUser(AppUser user);
    boolean deleteUser(Long id);
    AppUser findUserById(Long id);
    AppUser findByNameAndPassword(String username, String password);
    List<DeviceDTO> findDevicesByUserId(Long userId);


}
