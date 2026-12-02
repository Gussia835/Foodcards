package ru.mealcard.service;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import ru.mealcard.dao.DispatcherDao;
import ru.mealcard.dto.request.DispatcherRequestDTO;
import ru.mealcard.dto.response.DatasourceGroup;
import ru.mealcard.dto.response.DispatcherResponseDTO;
import ru.mealcard.factories.response.ResponseFactory;
import ru.mealcard.models.AccountRefDbInfoEntity;
import ru.mealcard.models.DispatcherTransEntity;
import ru.mealcard.repository.AccoutRefRepository;
import ru.mealcard.utils.Constants;
import ru.mealcard.utils.JsonConverterUtil;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class DispatcherService {
    @Inject
    private DispatcherDao dispatcherDao;

    @Inject
    private ValidatorService validatorService;

    @Inject
    private AccoutRefRepository accountRefRepository;

    @Inject
    private JsonConverterUtil jsonConverterUtil;

    @Inject
    private ResponseFactory responseFactory;

    @Transactional
    public DispatcherResponseDTO process(DispatcherRequestDTO request, String authHeader) {
        String requestId = request.getData().getRequestId();
        String systemId = request.getData().getSystemId();
        List<String> accounts = request.getData().getAccounts();

        if (accounts == null || accounts.isEmpty()) {
            throw new WebApplicationException("List of accounts cannot be empty", Response.Status.BAD_REQUEST);
        }

        String jsonRequest = jsonConverterUtil.toJson(request);

        DispatcherTransEntity trans = dispatcherDao.saveTrans(requestId,
                systemId,
                jsonRequest);

        try {
            validatorService.validate(authHeader);

            List<AccountRefDbInfoEntity> accountsEntity = dispatcherDao.findByAccounts(accounts);

            if (accountsEntity.size() != accounts.size()) {
                throw new WebApplicationException(
                        "One or more accounts not found or blocked in database",
                        Response.Status.BAD_REQUEST
                );
            }

            // Группироватьт по ds
            List<DatasourceGroup> groupedData = groupByJdbcUrl(accountsEntity);
            DispatcherResponseDTO successResponse = responseFactory.success(requestId, groupedData);

            dispatcherDao.updateTrans(trans,
                    Constants.STATUS_SUCCESS,
                    Constants.CODE_STATUS_OK_200,
                    Constants.MSG_OK,
                    jsonConverterUtil.toJson(successResponse));


            return successResponse;

        } catch (WebApplicationException e) {
            Log.errorf(e, "Critical error processing request %s", requestId);

            int status = e.getResponse().getStatus();
            DispatcherResponseDTO errorResponse = responseFactory.error(requestId,
                                                        String.valueOf(status),
                                                                     e.getMessage());
            dispatcherDao.updateTrans(trans,
                                Constants.STATUS_ERROR,
                                String.valueOf(status),
                                e.getMessage(),
                                jsonConverterUtil.toJson(errorResponse));
            throw e;

        } catch (Exception e) {
            Log.errorf(e, "Critical error processing request %s", requestId);
            DispatcherResponseDTO errorResp = responseFactory.error(requestId,
                                                Constants.CODE_STATUS_INTERNAL_500,
                                                Constants.MSG_INTERNAL_ERROR);
            dispatcherDao.updateTrans(trans,
                                        Constants.STATUS_ERROR,
                                        Constants.CODE_STATUS_INTERNAL_500,
                                        e.getMessage(),
                                        jsonConverterUtil.toJson(errorResp));
            throw e;
        }

    }

    private List<DatasourceGroup> groupByJdbcUrl(List<AccountRefDbInfoEntity> accounts) {
        Map<String, List<String>> grouped = accounts.stream()
                                            .collect(Collectors.groupingBy(
                                                    entity -> (entity.getJdbcUrl() != null
                                                            && !entity.getJdbcUrl().trim().isEmpty()
                                                            ? entity.getJdbcUrl() : Constants.JDBC_URL_NOT_FOUND),
                                                            Collectors.mapping(AccountRefDbInfoEntity::getAccount, Collectors.toList())
                                                                ));

        return grouped.entrySet()
                    .stream()
                    .map(entry -> {
                        DatasourceGroup group = new DatasourceGroup();
                        group.setJdbcUrl(entry.getKey());
                        group.setAccount(entry.getValue());

                        return group;
                    })
                .collect(Collectors.toList());
    }

}
