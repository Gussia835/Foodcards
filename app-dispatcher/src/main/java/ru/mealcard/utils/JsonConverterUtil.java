package ru.mealcard.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class JsonConverterUtil {

    @Inject
    ObjectMapper objectMapper;

    public String toJson(Object obj) {
        try {
            return  objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
