package ru.samis.oap_geometry_spread.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
public class DistanceObject {
    String id;
    Map<String, List<DistanceInfo>> distancesBySource;
}
