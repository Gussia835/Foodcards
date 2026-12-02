package ru.mealcard.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mealcard.dto.request.DispatcherRequestDTO;
import ru.mealcard.dto.request.RequestData;
import ru.mealcard.models.AccountRefDbInfoEntity;
import ru.mealcard.models.DispatcherPermissionEntity;
import ru.mealcard.models.DispatcherTransEntity;
import ru.mealcard.repository.AccoutRefRepository;
import ru.mealcard.repository.PermissionRepository;
import ru.mealcard.utils.Constants;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static io.smallrye.common.constraint.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
public class DispatcherServiceTest {
    @Inject
    DispatcherService dispatcherService;

    @Inject
    ValidatorService validatorService;

    @Inject
    AccoutRefRepository accountRefRepository;

    @Inject
    PermissionRepository permissionRepository;

    private static final String BCRYPT_HASH = generateBcryptHash("password");


    @BeforeEach
    @Transactional
    void setUp() {
        DispatcherPermissionEntity.deleteAll();
        AccountRefDbInfoEntity.deleteAll();
        DispatcherTransEntity.deleteAll();

        // Создаем тестового пользователя
        var perm = new DispatcherPermissionEntity();
        perm.setId(UUID.randomUUID());
        perm.setLogin("test_user");
        perm.setPassBcrypt(BCRYPT_HASH);
        perm.setPermission(1);
        perm.persist();
    }

    @Test
    @Transactional
    void shouldThrowForbiddenWhenUserBlocked() {
        var blocked = new DispatcherPermissionEntity();
        blocked.setId(UUID.randomUUID());
        blocked.setLogin("blocked_user");
        blocked.setPassBcrypt(BCRYPT_HASH);
        blocked.setPermission(0); // ← Заблокирован
        blocked.persist();

        var request = buildRequest(List.of("4276000000000001"));
        String authHeader = "Basic " + Base64.getEncoder()
                .encodeToString("blocked_user:password".getBytes());


        assertThrows(WebApplicationException.class, () ->
                dispatcherService.process(request, authHeader)
        );
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthHeaderIsMissing() {
        var request = buildRequest(List.of("4276000000000001"));

        WebApplicationException ex = assertThrows(WebApplicationException.class, () ->
                dispatcherService.process(request, null) // Передаем null вместо хедера
        );

        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), ex.getResponse().getStatus());
    }

    @Test
    @Transactional
    void shouldReturnSuccessAndGroupDatasourcesWhenAccountsFound() {
        createAccountRef("4276000000000001", "jdbc:postgresql://pom_db:5432/pom_db", "POSTGRES", "ACTIVE");
        createAccountRef("4276000000000002", "jdbc:postgresql://pom_db:5432/pom_db", "POSTGRES", "ACTIVE");
        createAccountRef("4276000000000003", "jdbc:oracle:thin:@gru_db:1521/XEPDB1", "ORACLE", "ACTIVE");

        var request = buildRequest(List.of(
                "4276000000000001",
                "4276000000000002",
                "4276000000000003"
        ));

        String authHeader = "Basic " + Base64.getEncoder()
                .encodeToString("test_user:password".getBytes());

        var response = dispatcherService.process(request, authHeader);

        assertEquals(Constants.STATUS_SUCCESS, response.getStatus());
        assertEquals(request.getData().getRequestId(), response.getRequestId());

        assertNotNull(response.getData());
        assertEquals(2, response.getData().getDatasource().size());

        DispatcherTransEntity trans = DispatcherTransEntity.findById(
                UUID.fromString(request.getData().getRequestId())
        );
        assertNotNull(trans);
        assertEquals(Constants.STATUS_SUCCESS, trans.getStatus());
        assertNotNull(trans.getRespData());
    }


    @Test
    void shouldReturnErrorWhenAccountNotFound() {
        var request = buildRequest(List.of("9999999999999999"));
        String authHeader = "Basic " + Base64.getEncoder()
                .encodeToString("test_user:password".getBytes());

        WebApplicationException ex = assertThrows(WebApplicationException.class, () ->
                dispatcherService.process(request, authHeader)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), ex.getResponse().getStatus());
    }

    private DispatcherRequestDTO buildRequest(List<String> accounts) {
        var data = new RequestData();
        data.setRequestId(UUID.randomUUID().toString());
        data.setSystemId("APP_CHANGER");
        data.setAccounts(accounts);

        var dto = new DispatcherRequestDTO();
        dto.setData(data);
        return dto;
    }

    private void createAccountRef(String account, String jdbcUrl, String type, String status) {
        var ref = new AccountRefDbInfoEntity();
        ref.setId(UUID.randomUUID());
        ref.setAccount(account);
        ref.setJdbcUrl(jdbcUrl);
        ref.setJdbcType(type);
        ref.setStatus(status);
        ref.persist();
    }

    private static String generateBcryptHash(String rawPassword) {
        return BCrypt.withDefaults().hashToString(10, rawPassword.toCharArray());
    }

}
