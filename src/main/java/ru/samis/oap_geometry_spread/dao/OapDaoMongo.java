package ru.samis.oap_geometry_spread.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Indexes;
import lombok.extern.slf4j.Slf4j;
import org.bson.BsonNull;
import org.bson.Document;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.stereotype.Repository;
import ru.samis.oap_geometry_spread.model.CentroidInfo;
import ru.samis.oap_geometry_spread.model.CentroidObject;
import ru.samis.oap_geometry_spread.model.DistanceObject;

import java.util.*;

@Repository
@Slf4j
public class OapDaoMongo implements OapDao {

    private final MongoDatabase mongoDatabase;
    private final String oapCollectionName;

    public OapDaoMongo(MongoDatabase mongoDatabase, String oapCollectionName) {
        this.mongoDatabase = mongoDatabase;
        this.oapCollectionName = oapCollectionName;
    }

    @Override
    public List<CentroidObject> getSpatialJoinWithSourcesByNames(List<String> names) {
        List<Document> lookups = names.stream().map(name ->
                new Document("$lookup",
                        new Document("from", name + "_houses")
                                .append("localField", "allVertexesGrouped." + name)
                                .append("foreignField", "ID")
                                .append("as", "source_" + name)
                                .append("pipeline", List.of(new Document("$match",
                                        new Document("Geometry",
                                                new Document("$ne",
                                                        new BsonNull()))))))
        ).toList();

        Document projections = new Document("Geometry", 1L)
                .append("GlobalID", 1L);
        names.forEach(name -> projections.append("source_" + name + ".Geometry", 1L)
                .append("source_" + name + ".ID", 1L));
        Document project = new Document("$project", projections);

        List<Document> aggregation = new ArrayList<>(lookups);
        aggregation.add(project);
//                //TODO remove
//                new Document("$limit", 10)));
//        //TODO remove

        List<CentroidObject> geometryObjects = new ArrayList<>();
        GeoJsonReader geoJsonReader = new GeoJsonReader();
        mongoDatabase.getCollection(oapCollectionName).aggregate(aggregation)
                .batchSize(1000)
                .allowDiskUse(true)
                .forEach(document -> {
                    try {
                        Document oapGeometryDocument = document.get("Geometry", Document.class);
                        Point oapCentroid = geoJsonReader.read(oapGeometryDocument.toJson()).getCentroid();
                        Map<String, List<CentroidInfo>> sourceCentroidsMap = new HashMap<>();
                        names.forEach(name -> {
                            List<CentroidInfo> sourceCentroids = new ArrayList<>();
                            document.getList("source_" + name, Document.class)
                                    .forEach(geometryDocument -> {
                                        try {
                                            Document sourceGeometryDocument = geometryDocument.get("Geometry", Document.class);
                                            Point sourceCentroid = geoJsonReader.read(sourceGeometryDocument.toJson()).getCentroid();

                                            sourceCentroids.add(new CentroidInfo(geometryDocument.get("ID").toString(), sourceCentroid));
                                        } catch (Exception e) {
                                            log.warn(name + " object with " + geometryDocument.get("ID") + ": error then parse geometry");
                                        }
                                    });
                            if (!sourceCentroids.isEmpty()) {
                                sourceCentroidsMap.put(name, sourceCentroids);
                            }
                        });
                        CentroidObject geometryObject = new CentroidObject(document.get("GlobalID").toString(), oapCentroid, sourceCentroidsMap);
                        geometryObjects.add(geometryObject);
                    } catch (Exception e) {
                        log.warn("Oap object with " + document.get("GlobalID") + ": error then parse geometry");
                    }
                });
        return geometryObjects;
    }

    @Override
    public void saveDistances(List<DistanceObject> distanceObjects) {
        GeoJsonWriter geoJsonWriter = new GeoJsonWriter();
        List<Document> mapped = distanceObjects.stream().map(distanceObject -> {
            Document distanceDocument = new Document();
            distanceDocument.put("GlobalID", distanceObject.getId());
            distanceObject.getDistancesBySource().forEach((key, value) -> {
                List<Document> sourceLines = value.stream().map(distanceInfo -> {
                    Document lineDocument = Document.parse(geoJsonWriter.write(distanceInfo.getLine()));
                    lineDocument.remove("crs");
                    return new Document("ID", distanceInfo.getId())
                            .append("distance", distanceInfo.getDistance())
                            .append("line", lineDocument);
                }).toList();
                distanceDocument.put(key, sourceLines);
            });
            return distanceDocument;
        }).toList();
        MongoCollection<Document> geometrySpreadCollection = mongoDatabase.getCollection("oap_geometry_spread");
        geometrySpreadCollection.deleteMany(new Document());
        geometrySpreadCollection.insertMany(mapped);
        geometrySpreadCollection.createIndex(Indexes.geo2dsphere("geometry"));
        geometrySpreadCollection.createIndex(Indexes.geo2dsphere("geometry"));

    }
}
