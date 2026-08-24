package com.ecom.user.controller;

import com.ecom.user.dto.user.UserRequest;
import com.ecom.user.dto.user.UserResponse;
import com.ecom.user.dto.user.UserUpdateRequest;
import com.ecom.user.service.userService.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    final private UserService userService;
//    private static Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id){
//        logger.info("Request received for getting user by id: {}", id);
        log.info("Request received for getting user by id: {}", id);
        return userService.getUserById(id);
    }

    @PostMapping
    public UserResponse createUser(@RequestBody UserRequest userRequest){
        return userService.createUser(userRequest);
    }

    @PutMapping("/{id}")
    public Boolean updateUser(@PathVariable Long id,  @RequestBody UserUpdateRequest userUpdateRequest){
        return userService.updateUser(id, userUpdateRequest);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String keyword){
        return ResponseEntity.ok(userService.search(keyword));
    }

}
