package com.smart_retail.auth_service.service;

import com.smart_retail.auth_service.dto.Dtos.AddressRequest;
import com.smart_retail.auth_service.dto.Dtos.UpdateProfileRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Address;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.repository.AddressRepository;
import com.smart_retail.auth_service.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final UserRepository users;
    private final AddressRepository addresses;

    public AccountService(UserRepository users, AddressRepository addresses) {
        this.users = users;
        this.addresses = addresses;
    }

    // ---------- Super Admin: manage users ----------

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setRole(Long adminId, Long userId, Role role) {
        if (adminId.equals(userId)) {
            throw new IllegalArgumentException("You cannot change your own role");
        }
        User u = findUser(userId);
        u.setRole(role);
        return UserResponse.from(u);
    }

    @Transactional
    public UserResponse setStatus(Long adminId, Long userId, UserStatus status) {
        if (adminId.equals(userId)) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }
        User u = findUser(userId);
        u.setStatus(status);
        return UserResponse.from(u);
    }

    // ---------- Customer: own profile ----------

    @Transactional
    public UserResponse updateProfile(User current, UpdateProfileRequest r) {
        User u = findUser(current.getId());
        u.setFullName(r.fullName().trim());
        u.setPhone(r.phone());
        return UserResponse.from(u);
    }

    // ---------- Customer: own addresses ----------

    @Transactional(readOnly = true)
    public List<Address> listAddresses(Long userId) {
        return addresses.findByUserIdOrderByIdAsc(userId);
    }

    @Transactional
    public Address addAddress(Long userId, AddressRequest r) {
        Address a = new Address();
        a.setUserId(userId);
        copy(a, r);
        Address saved = addresses.save(a);
        if (saved.isDefaultAddress()) clearOtherDefaults(userId, saved.getId());
        return saved;
    }

    @Transactional
    public Address updateAddress(Long userId, Long id, AddressRequest r) {
        Address a = findAddress(userId, id);
        copy(a, r);
        Address saved = addresses.save(a);
        if (saved.isDefaultAddress()) clearOtherDefaults(userId, saved.getId());
        return saved;
    }

    @Transactional
    public void deleteAddress(Long userId, Long id) {
        addresses.delete(findAddress(userId, id));
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    // findByIdAndUserId makes sure a customer can only touch their own addresses
    private Address findAddress(Long userId, Long id) {
        return addresses.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found"));
    }

    private void clearOtherDefaults(Long userId, Long keepId) {
        for (Address other : addresses.findByUserIdOrderByIdAsc(userId)) {
            if (!other.getId().equals(keepId) && other.isDefaultAddress()) {
                other.setDefaultAddress(false);
                addresses.save(other);
            }
        }
    }

    private void copy(Address a, AddressRequest r) {
        a.setLabel(r.label());
        a.setLine1(r.line1());
        a.setLine2(r.line2());
        a.setCity(r.city());
        a.setPostalCode(r.postalCode());
        a.setCountry(r.country());
        a.setDefaultAddress(r.defaultAddress());
    }
}
