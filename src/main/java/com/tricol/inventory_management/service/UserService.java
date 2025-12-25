package com.tricol.inventory_management.service;

import com.tricol.inventory_management.dto.response.UserResponse;
import com.tricol.inventory_management.exception.ResourceNotFoundException;
import com.tricol.inventory_management.mapper.UserMapper;
import com.tricol.inventory_management.model.User;
import com.tricol.inventory_management.repository.RoleRepository;
import com.tricol.inventory_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse updateUserRole(Long userId , Long role_id){
        User user = userRepository.findById(userId).orElseThrow(()-> new ResourceAccessException("user doesnt exist"));
        com.tricol.inventory_management.model.Role role = roleRepository.findById(role_id).orElseThrow(()-> new ResourceNotFoundException("role doesnt exist"));
        if(role.getName().equals("ADMIN")){
            throw new IllegalArgumentException("cannot assign admin role");
        }
        user.setRole(role);
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAllUsers(){
        List<User> users = userRepository.findAll();
        return users.stream().map(userMapper::toResponse).toList();
    }
}
