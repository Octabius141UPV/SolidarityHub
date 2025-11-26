package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CoordinatesDTO {
    private List<List<Double>> coordinates;
    private Boolean continue_straight;
}

