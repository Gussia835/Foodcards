package ru.mealcard.factories.response;

import jakarta.enterprise.context.ApplicationScoped;
import ru.mealcard.models.DispatcherTransEntity;
import ru.mealcard.utils.Constants;

import java.time.LocalDateTime;

@ApplicationScoped
public class TransFactory {

    public DispatcherTransEntity create(String requestId, String systemId, String reqData) {
        DispatcherTransEntity trans = new DispatcherTransEntity();
        trans.setId(java.util.UUID.fromString(requestId));
        trans.setProtocolType(Constants.PROTOCOL_REST);
        trans.setSystemId(systemId);
        trans.setReqData(reqData);
        trans.setStatus(Constants.STATUS_PROGRESS);
        trans.setInsTs(LocalDateTime.now());

        return trans;
    }

}
