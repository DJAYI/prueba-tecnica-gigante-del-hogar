package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.http;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.LoginUserDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.RegisterUserDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.UserSessionDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.security.JwtService;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.services.AuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private static final String COOKIE_NAME = "auth_token";

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;

    public AuthenticationController(AuthenticationService authenticationService, JwtService jwtService) {
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/login")
    public ResponseEntity<UserSessionDto> login(@RequestBody LoginUserDto credentials,
                                                 HttpServletResponse response) {
        var authResponse = authenticationService.login(credentials);
        setAuthCookie(response, authResponse.token());
        return ResponseEntity.ok(authResponse.session());
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/register")
    public ResponseEntity<UserSessionDto> register(@RequestBody RegisterUserDto registerUserDto,
                                                    HttpServletResponse response) {
        var authResponse = authenticationService.register(registerUserDto);
        setAuthCookie(response, authResponse.token());
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse.session());
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        clearAuthCookie(response);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserSessionDto> me() {
        return ResponseEntity.ok(authenticationService.me());
    }

    private void setAuthCookie(HttpServletResponse response, String token) {
        var cookie = ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(jwtService.getExpirationMs() / 1000)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearAuthCookie(HttpServletResponse response) {
        var cookie = ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
