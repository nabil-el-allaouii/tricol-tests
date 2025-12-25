package com.tricol.inventory_management.controller;

import com.tricol.inventory_management.dto.request.create.UserRequest;
import com.tricol.inventory_management.dto.response.UserResponse;
import com.tricol.inventory_management.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
public class UserManagementController {

    private final UserService  userService;

    @PutMapping("/role/{id}")
    public ResponseEntity<UserResponse> updateRole(@PathVariable Long id , @RequestBody UserRequest request){
        return ResponseEntity.ok().body(userService.updateUserRole(id , request.getRole_id()));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUser(){
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok().body(users);
    }
}
