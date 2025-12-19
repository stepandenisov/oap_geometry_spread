package ru.samis.oap_geometry_spread.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.locationtech.jts.geom.Point;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
public class CentroidObject {
    private String id;

    private Point oapCentroid;

    private Map<String, List<CentroidInfo>> sourceCentroids;
}
