package ru.samis.oap_geometry_spread.converter;

import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Coordinate;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.springframework.context.annotation.Configuration;
import org.geotools.referencing.CRS;

@Configuration
public class GeometryConverter {

    private final MathTransform transform;

    public GeometryConverter() throws FactoryException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326");
        // Целевая система координат (например, UTM зона 33N — метры)
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:3857");

        // Трансформатор координат
        this.transform = CRS.findMathTransform(sourceCRS, targetCRS, true);

    }

    public Coordinate transform(Coordinate coordDegrees) throws TransformException {
        return JTS.transform(coordDegrees, null, transform);
    }
}
