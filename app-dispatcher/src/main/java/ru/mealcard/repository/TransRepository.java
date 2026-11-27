package ru.mealcard.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import ru.mealcard.models.DispatcherTransEntity;
import ru.mealcard.utils.Constants;

import java.time.LocalDateTime;

@ApplicationScoped
public class TransRepository implements PanacheRepository<DispatcherTransEntity> {

    // начальная  запись в логе транзакций
    @Transactional
    public void save(DispatcherTransEntity trans) {
        trans.persist();
    }

    // Обновляет существующую запись в логе результатом обработки
    @Transactional
    public void updateResult(DispatcherTransEntity trans, String status, String code, String desc, String respData) {
        trans.setStatus(status);
        trans.setRespCode(code);
        trans.setRespDesc(desc);
        trans.setRespData(respData);
        trans.setUpdTs(LocalDateTime.now());
    }

}
