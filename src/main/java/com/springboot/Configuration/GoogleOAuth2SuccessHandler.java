package com.springboot.Configuration;

import com.springboot.Exception.ResourceNotFoundException;
import com.springboot.Model.User.Tokens;
import com.springboot.Model.User.Users;
import com.springboot.Repository.EmployeeInformation.Employees.EmployeeRepository;
import com.springboot.Repository.User.TokenRepository;
import com.springboot.Repository.User.UserRepository;
import com.springboot.Security.JwtHelper;
import com.springboot.Utility.Utilities;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GoogleOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtHelper jwtHelper;

    @Value("${app.frontend.oauth-callback-url}")
    private String frontendRedirectUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        try {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            String email = getEmail(oauth2User);
            if (email == null || email.isBlank()) {
                redirectFailure(response, "Google account email is missing.");
                return;
            }

            Object emailVerified = oauth2User.getAttribute("email_verified");
            if (emailVerified instanceof Boolean && !((Boolean) emailVerified)) {
                redirectFailure(response, "Google email is not verified.");
                return;
            }

            Map<String, Object> loginResponse = buildLoginResponse(email);
            String token = Utilities.stringValue(loginResponse.get("token"));
            response.sendRedirect(frontendRedirectUrl + "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8));
        } catch (RuntimeException exception) {
            redirectFailure(response, exception.getMessage());
        }
    }

    private String getEmail(OAuth2User oauth2User) {
        if (oauth2User instanceof OidcUser oidcUser) {
            return oidcUser.getEmail();
        }
        Object email = oauth2User.getAttribute("email");
        return email == null ? null : Utilities.stringValue(email);
    }

    private void redirectFailure(HttpServletResponse response, String message) throws IOException {
        response.sendRedirect(frontendRedirectUrl + "?error="
                + URLEncoder.encode(message == null ? "Google login failed." : message, StandardCharsets.UTF_8));
    }

    private Map<String, Object> buildLoginResponse(String emailId) {
        Users users = userRepository.findByEmailId(emailId).orElseThrow(() -> new com.springboot.Exception.ResourceNotFoundException("No ERP account is linked to this Google email."));
        Map<String, Object> employeeDetails = employeeRepository.getEmployeeDetails(emailId);
        if (employeeDetails == null || employeeDetails.isEmpty()) {
            throw new ResourceNotFoundException("Employee details not found.");
        }

        Long employeeId = Utilities.longValue(employeeDetails.get("employeeId"));
        Long branchId = Utilities.longValue(employeeDetails.get("branchId"));
        Long organizationId = Utilities.longValue(employeeDetails.get("organizationId"));
        Long userTypeId = Utilities.longValue(employeeDetails.get("userTypeId"));
        String token = jwtHelper.generateToken(users, employeeId, organizationId, branchId, userTypeId);

        tokenRepository.logoutAllExistingTokensByUserId(users.getId());
        Tokens tokens = new Tokens();
        tokens.setToken(token);
        tokens.setIsLogOut(false);
        tokens.setUserId(users.getId());
        tokenRepository.save(tokens);

        Map<String, Object> organization = new java.util.LinkedHashMap<>();
        organization.put("organizationId", organizationId);
        organization.put("branchId", branchId);
        organization.put("branchName", Utilities.stringValue(employeeDetails.get("branchName")));
        organization.put("organizationName", Utilities.stringValue(employeeDetails.get("organizationName")));
        organization.put("branchLogo", Utilities.getServingUrlFromImageString(Utilities.stringValue(employeeDetails.get("branchLogo"))));
        organization.put("organizationLogo", Utilities.getServingUrlFromImageString(Utilities.stringValue(employeeDetails.get("organizationLogo"))));

        Map<String, Object> userDetails = new java.util.LinkedHashMap<>();
        userDetails.put("userId", users.getId());
        userDetails.put("employeeId", employeeId);
        userDetails.put("employeeName", Utilities.stringValue(employeeDetails.get("employeeName")));
        userDetails.put("employeeImage", Utilities.getServingUrlFromImageString(Utilities.stringValue(employeeDetails.get("employeeProfileImage"))));
        userDetails.put("emailId", Utilities.stringValue(employeeDetails.get("emailId")));
        userDetails.put("userTypeId", userTypeId);
        userDetails.put("departmentName", Utilities.stringValue(employeeDetails.get("departmentName")));
        userDetails.put("designationName", Utilities.stringValue(employeeDetails.get("designationName")));

        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("token", token);
        response.put("organization", organization);
        response.put("userDetails", userDetails);
        return response;
    }
}
