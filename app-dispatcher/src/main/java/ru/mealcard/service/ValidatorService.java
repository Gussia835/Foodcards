package ru.mealcard.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import at.favre.lib.crypto.bcrypt.BCrypt.Result;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import ru.mealcard.models.DispatcherPermissionEntity;
import ru.mealcard.repository.PermissionRepository;
import ru.mealcard.utils.Constants;

import java.util.Base64;


@ApplicationScoped
public class ValidatorService {

    @Inject
    private PermissionRepository permissionRepository;

    // Метод валидации
    public void validate(String authHeader) {
        validateFormat(authHeader);

        String[] credentials = decodeCredentials(authHeader);
        String login = credentials[0];
        String password = credentials[1];

        DispatcherPermissionEntity permission = findPermission(login);
        verifyPassword(password, permission.getPassBcrypt());
    }

    // Проверка формата
    private void validateFormat(String authHeader) {
        if (authHeader == null || !authHeader.startsWith(Constants.AUTH_SCHEME_BASIC)) {
            throw new WebApplicationException(
                    "Missing or invalid Authorization header. Expected format: Basic <base64>",
                    Response.Status.UNAUTHORIZED
            );
        }
    }

    // получение login:password
    private String[] decodeCredentials(String authHeader) {
        String credentials = authHeader.substring(Constants.AUTH_SCHEME_BASIC.length()).trim();

        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(credentials));
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(
                    "Invalid Base64 encoding in Authorization header",
                    Response.Status.UNAUTHORIZED
            );
        }

        String[] parts = decoded.split(":", 2);

        if (parts.length != 2) {
            throw new WebApplicationException(
                    "Authorization credentials must be in format login:password",
                    Response.Status.UNAUTHORIZED
            );
        }

        return parts;
    }

    // Провекра разрешения
    private DispatcherPermissionEntity findPermission(String login) {
        DispatcherPermissionEntity permission = permissionRepository.findByLogin(login);

        if (permission == null) {
            throw new WebApplicationException(
                    "Unknown service: " + login,
                    Response.Status.FORBIDDEN
            );
        }

        if (permission.getPermission() == null || permission.getPermission() == 0) {
            throw new WebApplicationException(
                    "Service access blocked: " + login,
                    Response.Status.FORBIDDEN
            );
        }

        return permission;
    }

    // Проверка пароля
    private void verifyPassword(String rawPassword, String hashedPassword) {
        Result result = BCrypt.verifyer().verify(rawPassword.toCharArray(), hashedPassword);

        if (!result.verified) {
            throw new WebApplicationException(
                    "Invalid password",
                    Response.Status.UNAUTHORIZED
            );
        }
    }
}
