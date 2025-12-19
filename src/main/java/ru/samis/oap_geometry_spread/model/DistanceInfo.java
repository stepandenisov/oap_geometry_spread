package ru.samis.oap_geometry_spread.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.locationtech.jts.geom.LineString;

@AllArgsConstructor
@Getter
public class DistanceInfo {
    String id;
    Double distance;
    LineString line;
}
