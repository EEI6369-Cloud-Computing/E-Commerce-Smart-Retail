package com.smart_retail.auth_service.controller;

import com.smart_retail.auth_service.dto.Dtos.AddressRequest;
import com.smart_retail.auth_service.dto.Dtos.UpdateProfileRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.model.Address;
import com.smart_retail.auth_service.service.AccountService;
import com.smart_retail.auth_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Every call works on the logged-in user's own data only
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final AuthService auth;
    private final AccountService accounts;

    public ProfileController(AuthService auth, AccountService accounts) {
        this.auth = auth;
        this.accounts = accounts;
    }

    @GetMapping
    public UserResponse get(HttpServletRequest request) {
        return UserResponse.from(auth.currentUser(request));
    }

    @PutMapping
    public UserResponse update(HttpServletRequest request, @Valid @RequestBody UpdateProfileRequest body) {
        return accounts.updateProfile(auth.currentUser(request), body);
    }

    @GetMapping("/addresses")
    public List<Address> addresses(HttpServletRequest request) {
        return accounts.listAddresses(auth.currentUser(request).getId());
    }

    @PostMapping("/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public Address addAddress(HttpServletRequest request, @Valid @RequestBody AddressRequest body) {
        return accounts.addAddress(auth.currentUser(request).getId(), body);
    }

    @PutMapping("/addresses/{id}")
    public Address updateAddress(HttpServletRequest request, @PathVariable Long id,
                                 @Valid @RequestBody AddressRequest body) {
        return accounts.updateAddress(auth.currentUser(request).getId(), id, body);
    }

    @DeleteMapping("/addresses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        accounts.deleteAddress(auth.currentUser(request).getId(), id);
    }
}
