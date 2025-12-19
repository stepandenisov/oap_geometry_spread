package ru.samis.oap_geometry_spread.configuration;


import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;

@Getter
@Configuration
@PropertySource("file:settings.properties")
public class SpreadConfiguration {

    @Value("${spread.source-names}")
    private List<String> sourceNames;
}
