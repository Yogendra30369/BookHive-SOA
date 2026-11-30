package com.bookhive.bookservice.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

class InternalServiceAuthenticationFilterTest {

    private static final String TOKEN = "test-service-token-with-at-least-32-characters";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validCredentialAuthenticatesOnlyInventoryEndpointAsService() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/books/10/decrement");
        request.addHeader("X-Internal-Service-Token", TOKEN);
        InternalServiceAuthenticationFilter filter = new InternalServiceAuthenticationFilter(TOKEN);

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertTrue(SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_SERVICE")));
    }

    @Test
    void serviceCredentialCannotAuthenticateUnrelatedEndpoint() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/books/10");
        request.addHeader("X-Internal-Service-Token", TOKEN);
        InternalServiceAuthenticationFilter filter = new InternalServiceAuthenticationFilter(TOKEN);

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
