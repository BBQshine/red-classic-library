package com.example.redclassic.config;

import com.example.redclassic.controller.UserController;
import com.example.redclassic.vo.LoginVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ApiAuthInterceptorTest {

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private ApiAuthInterceptor interceptor;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
    }

    @Test
    void anonymousCannotPostBook() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/books");
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isFalse();
        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void studentCannotMaintainBook() throws Exception {
        session.setAttribute(UserController.LOGIN_USER_KEY, login(3L, "student01", 3));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/books");
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isFalse();
        assertThat(response.getStatus()).isEqualTo(403);
    }

    @Test
    void librarianCanMaintainBook() throws Exception {
        session.setAttribute(UserController.LOGIN_USER_KEY, login(2L, "librarian01", 2));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/books");
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void publicBookQueryIsAllowed() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books/page");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
    }

    private LoginVO login(Long userId, String username, int userType) {
        return LoginVO.builder()
                .userId(userId)
                .username(username)
                .realName(username)
                .userType(userType)
                .userTypeName("测试角色")
                .build();
    }
}
