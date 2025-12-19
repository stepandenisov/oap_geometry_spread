package ru.samis.oap_geometry_spread.app;

import org.springframework.stereotype.Component;
import ru.samis.oap_geometry_spread.configuration.SpreadConfiguration;
import ru.samis.oap_geometry_spread.service.GeometrySpreadService;

@Component
public class GeometrySpreadApp {

    private final GeometrySpreadService geometrySpreadService;

    private final SpreadConfiguration spreadConfiguration;

    public GeometrySpreadApp(GeometrySpreadService geometrySpreadService, SpreadConfiguration spreadConfiguration){
        this.geometrySpreadService = geometrySpreadService;
        this.spreadConfiguration = spreadConfiguration;
    }

    public void run(){
        geometrySpreadService.get(spreadConfiguration.getSourceNames());
    }
}
