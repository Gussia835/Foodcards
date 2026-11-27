package ru.mealcard.factories.response;

import jakarta.enterprise.context.ApplicationScoped;
import ru.mealcard.dto.response.DatasourceGroup;
import ru.mealcard.dto.response.DispatcherResponseDTO;
import ru.mealcard.dto.response.ErrorDetails;
import ru.mealcard.dto.response.ResponseData;
import ru.mealcard.utils.Constants;

import java.util.List;

@ApplicationScoped
public class ResponseFactory {

    public DispatcherResponseDTO success(String requestId, List<DatasourceGroup> groups) {
        ResponseData data = new ResponseData();
        data.setDatasource(groups);

        DispatcherResponseDTO response = new DispatcherResponseDTO();
        response.setRequestId(requestId);
        response.setSystemId(Constants.SYSTEM_ID_DISPATCHER);
        response.setStatus(Constants.STATUS_SUCCESS);
        response.setData(data);
        return response;
    }

    public DispatcherResponseDTO error(String requestId, String code, String message) {
        ErrorDetails details = new ErrorDetails();
        details.setCode(code);
        details.setMessage(message);

        DispatcherResponseDTO response = new DispatcherResponseDTO();
        response.setRequestId(requestId);
        response.setSystemId(Constants.SYSTEM_ID_DISPATCHER);
        response.setStatus(Constants.STATUS_ERROR);
        response.setError(details);
        return response;
    }
}
