package com.smart_retail.auth_service.controller;

import com.smart_retail.auth_service.dto.Dtos.AddressRequest;
import com.smart_retail.auth_service.dto.Dtos.UpdateProfileRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Address;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.service.AccountService;
import com.smart_retail.auth_service.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private AuthService auth;

    @Mock
    private AccountService accounts;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private ProfileController controller;

    private User customer;
    private Address address;
    private AddressRequest addressRequest;

    @BeforeEach
    void setUp() {

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPhone("0771234567");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        address = new Address();
        address.setId(10L);
        address.setUserId(1L);
        address.setLabel("Home");
        address.setLine1("10 Main Street");
        address.setLine2("First Floor");
        address.setCity("Colombo");
        address.setPostalCode("00100");
        address.setCountry("Sri Lanka");
        address.setDefaultAddress(true);

        addressRequest = new AddressRequest(
                "Home",
                "10 Main Street",
                "First Floor",
                "Colombo",
                "00100",
                "Sri Lanka",
                true
        );
    }

    // 1. Successfully retrieve customer profile

    @Test
    void getProfileSuccessfully() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        UserResponse result = controller.get(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Customer", result.fullName());
        assertEquals("customer@example.com", result.email());
        assertEquals("0771234567", result.phone());
        assertEquals(Role.CUSTOMER, result.role());
        assertEquals(UserStatus.ACTIVE, result.status());

        verify(auth).currentUser(request);
        verifyNoInteractions(accounts);
    }

    // 2. Reject unauthenticated profile retrieval

    @Test
    void getProfileWithoutAuthentication() {

        when(auth.currentUser(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.get(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());

        verifyNoInteractions(accounts);
    }

    // 3. Successfully update customer profile

    @Test
    void updateProfileSuccessfully() {

        UpdateProfileRequest body =
                new UpdateProfileRequest(
                        "Updated Customer",
                        "0712345678"
                );

        User updatedCustomer = new User();
        updatedCustomer.setId(1L);
        updatedCustomer.setFullName("Updated Customer");
        updatedCustomer.setEmail("customer@example.com");
        updatedCustomer.setPhone("0712345678");
        updatedCustomer.setRole(Role.CUSTOMER);
        updatedCustomer.setStatus(UserStatus.ACTIVE);

        UserResponse expected =
                UserResponse.from(updatedCustomer);

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.updateProfile(customer, body))
                .thenReturn(expected);

        UserResponse result =
                controller.update(request, body);

        assertNotNull(result);
        assertSame(expected, result);
        assertEquals("Updated Customer", result.fullName());
        assertEquals("0712345678", result.phone());
        assertEquals("customer@example.com", result.email());

        verify(auth).currentUser(request);
        verify(accounts).updateProfile(customer, body);
    }

    // 4. Reject profile update for a disabled account

    @Test
    void updateProfileWithDisabledAccount() {

        UpdateProfileRequest body =
                new UpdateProfileRequest(
                        "Updated Customer",
                        "0712345678"
                );

        when(auth.currentUser(request))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "This account is disabled"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.update(request, body)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());

        verifyNoInteractions(accounts);
    }

    // 5. Successfully retrieve customer addresses

    @Test
    void getAddressesSuccessfully() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.listAddresses(1L))
                .thenReturn(List.of(address));

        List<Address> result =
                controller.addresses(request);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals(1L, result.get(0).getUserId());
        assertEquals("Home", result.get(0).getLabel());
        assertTrue(result.get(0).isDefaultAddress());

        verify(auth).currentUser(request);
        verify(accounts).listAddresses(1L);
    }

    // 6. Retrieve addresses when no addresses exist

    @Test
    void getAddressesReturnsEmptyList() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.listAddresses(1L))
                .thenReturn(List.of());

        List<Address> result =
                controller.addresses(request);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(accounts).listAddresses(1L);
    }

    // 7. Successfully add a customer address

    @Test
    void addAddressSuccessfully() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.addAddress(1L, addressRequest))
                .thenReturn(address);

        Address result =
                controller.addAddress(request, addressRequest);

        assertNotNull(result);
        assertSame(address, result);
        assertEquals(10L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals("Home", result.getLabel());
        assertEquals("10 Main Street", result.getLine1());
        assertEquals("Colombo", result.getCity());
        assertEquals("00100", result.getPostalCode());
        assertEquals("Sri Lanka", result.getCountry());
        assertTrue(result.isDefaultAddress());

        verify(auth).currentUser(request);
        verify(accounts).addAddress(1L, addressRequest);
    }

    // 8. Reject unauthenticated address creation

    @Test
    void addAddressWithoutAuthentication() {

        when(auth.currentUser(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.addAddress(
                        request,
                        addressRequest
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());

        verifyNoInteractions(accounts);
    }

    // 9. Successfully update a customer address

    @Test
    void updateAddressSuccessfully() {

        AddressRequest updatedRequest =
                new AddressRequest(
                        "Office",
                        "25 New Street",
                        "Second Floor",
                        "Kandy",
                        "20000",
                        "Sri Lanka",
                        false
                );

        Address updatedAddress = new Address();
        updatedAddress.setId(10L);
        updatedAddress.setUserId(1L);
        updatedAddress.setLabel("Office");
        updatedAddress.setLine1("25 New Street");
        updatedAddress.setLine2("Second Floor");
        updatedAddress.setCity("Kandy");
        updatedAddress.setPostalCode("20000");
        updatedAddress.setCountry("Sri Lanka");
        updatedAddress.setDefaultAddress(false);

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.updateAddress(
                1L,
                10L,
                updatedRequest
        )).thenReturn(updatedAddress);

        Address result = controller.updateAddress(
                request,
                10L,
                updatedRequest
        );

        assertNotNull(result);
        assertSame(updatedAddress, result);
        assertEquals(10L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals("Office", result.getLabel());
        assertEquals("25 New Street", result.getLine1());
        assertEquals("Kandy", result.getCity());
        assertFalse(result.isDefaultAddress());

        verify(auth).currentUser(request);

        verify(accounts).updateAddress(
                1L,
                10L,
                updatedRequest
        );
    }

    // 10. Propagate rejection of an address not owned by the user

    @Test
    void updateAddressNotOwnedByCustomer() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        when(accounts.updateAddress(
                1L,
                99L,
                addressRequest
        )).thenThrow(new ApiException(
                HttpStatus.NOT_FOUND,
                "Address not found"
        ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.updateAddress(
                        request,
                        99L,
                        addressRequest
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Address not found", exception.getMessage());

        verify(accounts).updateAddress(
                1L,
                99L,
                addressRequest
        );
    }

    // 11. Successfully delete a customer address

    @Test
    void deleteAddressSuccessfully() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        assertDoesNotThrow(
                () -> controller.deleteAddress(request, 10L)
        );

        verify(auth).currentUser(request);
        verify(accounts).deleteAddress(1L, 10L);
    }

    // 12. Propagate rejection of deleting another user's address

    @Test
    void deleteAddressNotOwnedByCustomer() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        doThrow(new ApiException(
                HttpStatus.NOT_FOUND,
                "Address not found"
        )).when(accounts).deleteAddress(1L, 99L);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.deleteAddress(request, 99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Address not found", exception.getMessage());

        verify(accounts).deleteAddress(1L, 99L);
    }
}
