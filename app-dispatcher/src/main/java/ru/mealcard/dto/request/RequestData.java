package ru.mealcard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RequestData {
    @NotBlank(message = "systemId не может быть пустым")
    @JsonProperty("systemId")
    private String systemId;

    @NotBlank(message = "requestId не может быть пустым")
    @JsonProperty("requestId")
    private String requestId;

    @NotEmpty(message = "Список account не может быть пустым")
    @JsonProperty("account")
    private List<String> accounts;
}
