package ru.samis.oap_geometry_spread.service;

import org.bson.Document;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.opengis.referencing.operation.TransformException;
import org.springframework.stereotype.Service;
import ru.samis.oap_geometry_spread.converter.GeometryConverter;
import ru.samis.oap_geometry_spread.dao.OapDao;
import ru.samis.oap_geometry_spread.model.CentroidObject;
import ru.samis.oap_geometry_spread.model.DistanceInfo;
import ru.samis.oap_geometry_spread.model.DistanceObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeometrySpreadService {

    private final OapDao oapDao;

    private final GeometryConverter geometryConverter;

    public GeometrySpreadService(OapDao oapDao, GeometryConverter geometryConverter){
        this.oapDao = oapDao;
        this.geometryConverter = geometryConverter;
    }


    public void get(List<String> sourceNames){
        List<CentroidObject> centroidObjects = oapDao.getSpatialJoinWithSourcesByNames(sourceNames);
        List<DistanceObject> distanceObjects = new ArrayList<>();
        GeometryFactory geometryFactory = new GeometryFactory();
        centroidObjects.forEach(centroidObject -> {
            Map<String, List<DistanceInfo>> distancesBySource = new HashMap<>();
            centroidObject.getSourceCentroids().forEach((key, value) -> {
                List<DistanceInfo> lines = new ArrayList<>();
                value.forEach(sourceCentroid -> {
                    LineString line = geometryFactory.createLineString(new Coordinate[]{
                            centroidObject.getOapCentroid().getCoordinate(),
                            sourceCentroid.getPoint().getCoordinate()
                    });
                    Double length = null;
                    try {
                        LineString lineMeters = geometryFactory.createLineString(new Coordinate[]{
                                geometryConverter.transform(centroidObject.getOapCentroid().getCoordinate()),
                                geometryConverter.transform(sourceCentroid.getPoint().getCoordinate())
                        });
                        length = lineMeters.getLength();
                    } catch (TransformException e) {
                        throw new RuntimeException(e);
                    }
                    lines.add(new DistanceInfo(sourceCentroid.getId(), length, line));
                });
                distancesBySource.put(key, lines);
            });
            distanceObjects.add(new DistanceObject(centroidObject.getId(), distancesBySource));
        });

        oapDao.saveDistances(distanceObjects);
    }
}
