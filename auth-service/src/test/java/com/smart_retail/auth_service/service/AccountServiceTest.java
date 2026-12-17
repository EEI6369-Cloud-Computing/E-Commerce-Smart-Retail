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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private AddressRepository addresses;

    @InjectMocks
    private AccountService accountService;

    private User customer;
    private User admin;
    private Address address;

    @BeforeEach
    void setUp() {

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPhone("0771234567");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        admin = new User();
        admin.setId(2L);
        admin.setFullName("Test Admin");
        admin.setEmail("admin@example.com");
        admin.setRole(Role.SUPER_ADMIN);
        admin.setStatus(UserStatus.ACTIVE);

        address = createAddress(10L, true);
    }

    private Address createAddress(Long id, boolean defaultAddress) {

        Address a = new Address();

        a.setId(id);
        a.setUserId(1L);
        a.setLabel("Home");
        a.setLine1("10 Main Street");
        a.setLine2("Second Floor");
        a.setCity("Colombo");
        a.setPostalCode("00100");
        a.setCountry("Sri Lanka");
        a.setDefaultAddress(defaultAddress);

        return a;
    }

    private AddressRequest createAddressRequest(
            boolean defaultAddress) {

        return new AddressRequest(
                "Office",
                "25 New Street",
                "First Floor",
                "Kandy",
                "20000",
                "Sri Lanka",
                defaultAddress
        );
    }

    // 1. List all users

    @Test
    void listUsersSuccessfully() {

        when(users.findAll())
                .thenReturn(List.of(customer, admin));

        List<UserResponse> result =
                accountService.listUsers();

        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals("Test Customer", result.get(0).fullName());
        assertEquals(Role.CUSTOMER, result.get(0).role());

        assertEquals(2L, result.get(1).id());
        assertEquals(Role.SUPER_ADMIN, result.get(1).role());

        verify(users).findAll();
    }

    // 2. List users when no users exist

    @Test
    void listUsersReturnsEmptyList() {

        when(users.findAll())
                .thenReturn(List.of());

        List<UserResponse> result =
                accountService.listUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(users).findAll();
    }

    // 3. Successfully change a user's role

    @Test
    void setRoleSuccessfully() {

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        UserResponse result = accountService.setRole(
                2L,
                1L,
                Role.SUPER_ADMIN
        );

        assertEquals(Role.SUPER_ADMIN, result.role());
        assertEquals(Role.SUPER_ADMIN, customer.getRole());

        verify(users).findById(1L);
    }

    // 4. Administrator cannot change their own role

    @Test
    void setRoleRejectsOwnAccount() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.setRole(
                        2L,
                        2L,
                        Role.CUSTOMER
                )
        );

        assertEquals(
                "You cannot change your own role",
                exception.getMessage()
        );

        verifyNoInteractions(users);
    }

    // 5. Change role of a nonexistent user

    @Test
    void setRoleUserNotFound() {

        when(users.findById(99L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> accountService.setRole(
                        2L,
                        99L,
                        Role.SUPER_ADMIN
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("User not found: 99", exception.getMessage());
    }

    // 6. Successfully change account status

    @Test
    void setStatusSuccessfully() {

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        UserResponse result = accountService.setStatus(
                2L,
                1L,
                UserStatus.DISABLED
        );

        assertEquals(UserStatus.DISABLED, result.status());
        assertEquals(UserStatus.DISABLED, customer.getStatus());

        verify(users).findById(1L);
    }

    // 7. Administrator cannot disable their own account

    @Test
    void setStatusRejectsOwnAccount() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.setStatus(
                        2L,
                        2L,
                        UserStatus.DISABLED
                )
        );

        assertEquals(
                "You cannot disable your own account",
                exception.getMessage()
        );

        verifyNoInteractions(users);
    }

    // 8. Change status of a nonexistent user

    @Test
    void setStatusUserNotFound() {

        when(users.findById(99L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> accountService.setStatus(
                        2L,
                        99L,
                        UserStatus.DISABLED
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("User not found: 99", exception.getMessage());
    }

    // 9. Successfully update customer profile

    @Test
    void updateProfileSuccessfully() {

        UpdateProfileRequest request =
                new UpdateProfileRequest(
                        "  Updated Customer  ",
                        "0712345678"
                );

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        UserResponse result =
                accountService.updateProfile(customer, request);

        assertEquals("Updated Customer", result.fullName());
        assertEquals("0712345678", result.phone());

        assertEquals("Updated Customer", customer.getFullName());
        assertEquals("0712345678", customer.getPhone());

        assertEquals("customer@example.com", result.email());
        assertEquals(Role.CUSTOMER, result.role());

        verify(users).findById(1L);
    }

    // 10. Update profile of a nonexistent user

    @Test
    void updateProfileUserNotFound() {

        UpdateProfileRequest request =
                new UpdateProfileRequest(
                        "Updated Customer",
                        "0712345678"
                );

        when(users.findById(1L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> accountService.updateProfile(
                        customer,
                        request
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("User not found: 1", exception.getMessage());
    }

    // 11. Successfully retrieve customer addresses

    @Test
    void listAddressesSuccessfully() {

        Address secondAddress = createAddress(11L, false);

        when(addresses.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(address, secondAddress));

        List<Address> result =
                accountService.listAddresses(1L);

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals(11L, result.get(1).getId());

        verify(addresses).findByUserIdOrderByIdAsc(1L);
    }

    // 12. Retrieve addresses when none exist

    @Test
    void listAddressesReturnsEmptyList() {

        when(addresses.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        List<Address> result =
                accountService.listAddresses(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(addresses).findByUserIdOrderByIdAsc(1L);
    }

    // 13. Add a non-default address

    @Test
    void addNonDefaultAddressSuccessfully() {

        AddressRequest request =
                createAddressRequest(false);

        when(addresses.save(any(Address.class)))
                .thenAnswer(invocation -> {

                    Address saved = invocation.getArgument(0);
                    saved.setId(20L);

                    return saved;
                });

        Address result =
                accountService.addAddress(1L, request);

        assertNotNull(result);
        assertEquals(20L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals("Office", result.getLabel());
        assertEquals("25 New Street", result.getLine1());
        assertEquals("First Floor", result.getLine2());
        assertEquals("Kandy", result.getCity());
        assertEquals("20000", result.getPostalCode());
        assertEquals("Sri Lanka", result.getCountry());
        assertFalse(result.isDefaultAddress());

        verify(addresses).save(result);

        verify(addresses, never())
                .findByUserIdOrderByIdAsc(any());
    }

    // 14. Add a default address and clear previous defaults

    @Test
    void addDefaultAddressClearsPreviousDefaults() {

        AddressRequest request =
                createAddressRequest(true);

        Address oldDefault = createAddress(10L, true);
        Address nonDefault = createAddress(11L, false);

        when(addresses.save(any(Address.class)))
                .thenAnswer(invocation -> {

                    Address saved = invocation.getArgument(0);

                    if (saved.getId() == null) {
                        saved.setId(20L);
                    }

                    return saved;
                });

        when(addresses.findByUserIdOrderByIdAsc(1L))
                .thenAnswer(invocation ->
                        List.of(
                                oldDefault,
                                nonDefault,
                                createAddress(20L, true)
                        )
                );

        Address result =
                accountService.addAddress(1L, request);

        assertEquals(20L, result.getId());
        assertTrue(result.isDefaultAddress());

        assertFalse(oldDefault.isDefaultAddress());
        assertFalse(nonDefault.isDefaultAddress());

        verify(addresses).save(result);
        verify(addresses).save(oldDefault);
        verify(addresses, never()).save(nonDefault);

        verify(addresses).findByUserIdOrderByIdAsc(1L);
    }

    // 15. Update an address without making it default

    @Test
    void updateNonDefaultAddressSuccessfully() {

        AddressRequest request =
                createAddressRequest(false);

        when(addresses.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(address));

        when(addresses.save(address))
                .thenReturn(address);

        Address result =
                accountService.updateAddress(
                        1L,
                        10L,
                        request
                );

        assertEquals(10L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals("Office", result.getLabel());
        assertEquals("25 New Street", result.getLine1());
        assertEquals("First Floor", result.getLine2());
        assertEquals("Kandy", result.getCity());
        assertEquals("20000", result.getPostalCode());
        assertEquals("Sri Lanka", result.getCountry());

        assertFalse(result.isDefaultAddress());

        verify(addresses).save(address);

        verify(addresses, never())
                .findByUserIdOrderByIdAsc(any());
    }

    // 16. Update an address and make it the default

    @Test
    void updateDefaultAddressClearsPreviousDefaults() {

        AddressRequest request =
                createAddressRequest(true);

        address.setDefaultAddress(false);

        Address oldDefault = createAddress(11L, true);
        Address nonDefault = createAddress(12L, false);

        when(addresses.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(address));

        when(addresses.save(address))
                .thenReturn(address);

        when(addresses.findByUserIdOrderByIdAsc(1L))
                .thenReturn(
                        List.of(
                                address,
                                oldDefault,
                                nonDefault
                        )
                );

        Address result =
                accountService.updateAddress(
                        1L,
                        10L,
                        request
                );

        assertTrue(result.isDefaultAddress());
        assertFalse(oldDefault.isDefaultAddress());
        assertFalse(nonDefault.isDefaultAddress());

        verify(addresses).save(address);
        verify(addresses).save(oldDefault);
        verify(addresses, never()).save(nonDefault);

        verify(addresses).findByUserIdOrderByIdAsc(1L);
    }

    // 17. Reject updating an address not owned by the user

    @Test
    void updateAddressNotOwnedByUser() {

        AddressRequest request =
                createAddressRequest(false);

        when(addresses.findByIdAndUserId(10L, 99L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> accountService.updateAddress(
                        99L,
                        10L,
                        request
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Address not found", exception.getMessage());

        verify(addresses, never()).save(any(Address.class));
    }

    // 18. Successfully delete an owned address

    @Test
    void deleteAddressSuccessfully() {

        when(addresses.findByIdAndUserId(10L, 1L))
                .thenReturn(Optional.of(address));

        assertDoesNotThrow(
                () -> accountService.deleteAddress(1L, 10L)
        );

        verify(addresses).findByIdAndUserId(10L, 1L);
        verify(addresses).delete(address);
    }

    // 19. Reject deleting an address not owned by the user

    @Test
    void deleteAddressNotOwnedByUser() {

        when(addresses.findByIdAndUserId(10L, 99L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> accountService.deleteAddress(99L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Address not found", exception.getMessage());

        verify(addresses, never()).delete(any(Address.class));
    }
}
