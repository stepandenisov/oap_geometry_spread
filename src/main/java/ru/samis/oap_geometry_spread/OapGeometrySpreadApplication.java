package ru.samis.oap_geometry_spread;

import org.springframework.boot.Banner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static java.lang.System.exit;

@SpringBootApplication
public class OapGeometrySpreadApplication implements CommandLineRunner {

    private final Launcher launcher;

    public OapGeometrySpreadApplication(Launcher launcher){
        this.launcher = launcher;
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(OapGeometrySpreadApplication.class);
        app.setBannerMode(Banner.Mode.OFF);
        app.run(args);
    }

    @Override
    public void run(String[] args) throws Exception {
        launcher.launch();
        exit(0);
    }
}
