package ru.samis.oap_geometry_spread;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.samis.oap_geometry_spread.app.GeometrySpreadApp;

@Component
@Slf4j
public class Launcher {
    private final GeometrySpreadApp geometrySpreadApp;
    public Launcher(GeometrySpreadApp geometrySpreadApp){
        this.geometrySpreadApp = geometrySpreadApp;
    }

    public void launch(){
        log.info("Start calculating geometry spread.");
        geometrySpreadApp.run();
    }
}
