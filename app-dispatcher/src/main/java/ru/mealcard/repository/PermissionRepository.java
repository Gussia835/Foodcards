package ru.mealcard.repository;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import ru.mealcard.models.DispatcherPermissionEntity;

@ApplicationScoped
public class PermissionRepository implements PanacheRepository<DispatcherPermissionEntity> {

    @CacheResult(cacheName = "permission-cache")
    public DispatcherPermissionEntity findByLogin(String login) {
        return DispatcherPermissionEntity.find("login", login).firstResult();
    }
}
