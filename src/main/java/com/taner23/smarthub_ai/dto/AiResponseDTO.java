package com.taner23.smarthub_ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiResponseDTO {

    private String answer;
    private List<String> sources;
}
