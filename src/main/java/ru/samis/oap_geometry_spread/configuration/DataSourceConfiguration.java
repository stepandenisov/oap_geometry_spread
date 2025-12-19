package ru.samis.oap_geometry_spread.configuration;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;


@Configuration
@PropertySource("file:settings.properties")
@Component
@Slf4j
public class DataSourceConfiguration {

    @Value("${mongodb.connection-string}")
    private String url;

    private String regionDatabaseName;

    @Value("${spread.oap-collection-name}")
    private String oapCollectionName;

    @Bean
    public String oapCollectionName(){
        log.info("Oap collection name is \"" + oapCollectionName+"\"");
        return oapCollectionName;
    }

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create(url);
    }

    @Bean
    public MongoDatabase regionDatabase(MongoClient mongoClient, ApplicationArguments args){
        if (args.containsOption("taskId")) {
            String taskId = args.getOptionValues("taskId").get(0);
            regionDatabaseName = Optional.ofNullable(mongoClient
                    .getDatabase("rk_metadata")
                    .getCollection("tasks")
                    .find(new Document("_id", new ObjectId(taskId)))
                    .first())
                    .map(task -> task.getList("blocks", Document.class))
                    .map(blocks -> blocks.get(0))
                    .map(block -> block.get("database"))
                    .map(String::valueOf)
                    .orElseThrow(() -> new RuntimeException("Region database in task with id " + taskId + " does not exists"));
        } else if (args.containsOption("regionCode")){
            String regionCode = args.getOptionValues("regionCode").get(0);
            regionDatabaseName = Optional.ofNullable(mongoClient
                            .getDatabase("rk_metadata")
                            .getCollection("regionState")
                            .find(eq("code", regionCode))
                            .first()
                    )
                    .map(regionState -> regionState.getString("database"))
                    .orElseThrow(() -> new RuntimeException("Region with region code " + regionCode + " does not exists"));
        }
        log.info("Region database is \"" + regionDatabaseName+"\"");
        return Optional.ofNullable(regionDatabaseName)
                .map(mongoClient::getDatabase)
                .orElseThrow(() -> new RuntimeException("Region database does not exists in settings file and in program arguments"));
    }

}
