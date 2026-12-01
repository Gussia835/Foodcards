//package ru.mealcard;
//
//import io.quarkus.test.InjectMock;
//import io.quarkus.test.junit.QuarkusTest;
//import jakarta.inject.Inject;
//import org.eclipse.microprofile.config.inject.ConfigProperty;
//import org.eclipse.microprofile.rest.client.inject.RestClient;
//import org.junit.jupiter.api.BeforeEach;
//import ru.mealcard.client.DispatcherClient;
//import ru.mealcard.dao.AppChangerDao;
//import ru.mealcard.dto.dispatcher.response.DatasourceGroup;
//import ru.mealcard.dto.dispatcher.response.DispatcherResponseDTO;
//import ru.mealcard.dto.internal.IncomingMessageCommand;
//import ru.mealcard.dto.kafka.GruEventDTO;
//import ru.mealcard.dto.kafka.GruIncomingDTO;
//import ru.mealcard.models.AppChangerIoMsgsEntity;
//import ru.mealcard.models.AppChangerTransEntity;
//import ru.mealcard.repository.IoMsgsRepository;
//import ru.mealcard.repository.TransRepository;
//import ru.mealcard.service.processing.ProcessingService;
//import org.junit.jupiter.api.Test;
//import ru.mealcard.dto.response.ResponseData;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.when;
//
//@QuarkusTest
//class IntegrationTest {
//
//    @InjectMock
//    @RestClient
//    DispatcherClient dispatcherClient;
//
//    @Inject
//    AppChangerDao dao;
//
//    @Inject
//    IoMsgsRepository ioMsgsRepository;
//
//    @Inject
//    TransRepository transRepository;
//
//    @Inject
//    ProcessingService processingService;
//
//    @ConfigProperty(name = "quarkus.datasource.jdbc.url")
//    String testJdbcUrl;
//
//    @BeforeEach
//    void setUpMocks() {
//        // Мокаем успешный ответ от dispatcher'а
//        var mockResponse = new DispatcherResponseDTO();
//        mockResponse.setStatus("SUCCESS");
//        mockResponse.setRequestId("req-e2e-001");
//
//        var responseData = new ResponseData();
//        var group = new DatasourceGroup();
//
//        group.setJdbcUrl(testJdbcUrl);
//        group.setAccount(List.of("111222333"));
//        responseData.setDatasource(List.of(group));
//        mockResponse.setData(responseData);
//
//        when(dispatcherClient.getDatasources(any())).thenReturn(mockResponse);
//    }
//
//    @Test
//    void successSend() {
//
//         GruEventDTO event = new GruEventDTO();
//         event.setId("1");
//         event.setSystemAccount("111222333");
//         event.setOperation("CR");
//         event.setXalfa("500.00");
//         event.setCurrency("222");
//
//         GruIncomingDTO incoming = new GruIncomingDTO();
//         incoming.setRequestId("req-e2e-001");
//         incoming.setSystemId("GRU");
//         incoming.setEventType("BALANCE");
//         incoming.setEntityType("ACCOUNT");
//         incoming.setEvents(List.of(event));
//
//         String validJson = """
//                 {
//                   "requestId": "req-e2e-001",
//                   "systemId": "GRU",
//                   "eventType": "BALANCE",
//                   "entityType": "ACCOUNT",
//                   "events": [{
//                     "id": "1",
//                     "systemAccount": "111222333",
//                     "operation": "CR",
//                     "xalfa": "500.00",
//                     "currency": "222"
//                   }]
//                 }
//                 """;
//
//        dao.saveIncomning(new IncomingMessageCommand("KAFKA", validJson, incoming));
//
//        AppChangerTransEntity saved = transRepository.findByRequestId("req-e2e-001");
//        assertNotNull(saved);
//        assertEquals("NEW", saved.getStatus());
//
//        processingService.processPending();
//
//        AppChangerTransEntity processed = transRepository.findByRequestId("req-e2e-001");
//        assertEquals("DONE", processed.getStatus());
//        assertNotNull(processed.getRespData());
//        assertTrue(processed.getRespData().contains("SUCCESS"));
//
//        List<AppChangerIoMsgsEntity> logs = ioMsgsRepository.findByTransId(processed.id);
//        assertNotNull(logs);
//        assertFalse(logs.isEmpty(), "IO log must be created");
//        assertEquals("IN", logs.get(0).getDir());
//        assertEquals("KAFKA", logs.get(0).getProtocolType());
//
//
//    }
//}