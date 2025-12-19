package ru.samis.oap_geometry_spread.dao;

import ru.samis.oap_geometry_spread.model.CentroidObject;
import ru.samis.oap_geometry_spread.model.DistanceObject;

import java.util.List;

public interface OapDao {
    List<CentroidObject> getSpatialJoinWithSourcesByNames(List<String> names);

    void saveDistances(List<DistanceObject> distanceObjects);
}
