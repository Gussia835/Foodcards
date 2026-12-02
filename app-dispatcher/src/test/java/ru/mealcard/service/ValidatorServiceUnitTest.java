package ru.mealcard.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mealcard.models.DispatcherPermissionEntity;
import ru.mealcard.repository.PermissionRepository;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidatorServiceUnitTest {

    @Mock
    PermissionRepository permissionRepository;

    @InjectMocks
    ValidatorService validatorService;

    private static final String HASH = BCrypt.withDefaults().hashToString(10, "secret".toCharArray());

    @Test
    void shouldVerifyCorrectPassword() {
        var perm = new DispatcherPermissionEntity();
        perm.setLogin("svc");
        perm.setPassBcrypt(HASH);
        perm.setPermission(1);
        when(permissionRepository.findByLogin("svc")).thenReturn(perm);

        assertDoesNotThrow(() ->
                validatorService.validate("Basic " + Base64.getEncoder().encodeToString("svc:secret".getBytes()))
        );
    }
}
