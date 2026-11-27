package ru.mealcard.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import ru.mealcard.models.AccountRefDbInfoEntity;
import ru.mealcard.utils.Constants;

import java.util.List;

@ApplicationScoped
public class AccoutRefRepository implements PanacheRepository<AccountRefDbInfoEntity> {

    // Ищет активные счета к базам данных.
    public List<AccountRefDbInfoEntity> findActiveByAccounts(List<String> accounts) {
        return find(
                "account in ?1 and status = ?2",
                    Sort.by("account"),
                    accounts,
                    Constants.DB_STATUS_ACTIVE).list();
    }
}
