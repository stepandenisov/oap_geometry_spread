package ru.samis.oap_geometry_spread.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.locationtech.jts.geom.Point;

@AllArgsConstructor
@Getter
public class CentroidInfo {
    String id;
    Point point;
}
