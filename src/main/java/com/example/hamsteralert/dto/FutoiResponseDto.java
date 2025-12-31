package com.example.hamsteralert.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FutoiResponseDto {
    @JsonProperty("futoi")
    private FutoiData futoi;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FutoiData {
        private List<String> columns;
        private List<List<Object>> data;
    }
}