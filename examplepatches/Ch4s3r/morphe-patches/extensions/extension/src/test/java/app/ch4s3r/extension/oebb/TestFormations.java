package app.ch4s3r.extension.oebb;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

final class TestFormations {
    private TestFormations() {
    }

    static TrainFormation railjetAtViennaPlatform8() throws Exception {
        return TrainFormationParser.parse(resource("/oebb/rjx64-wien-hbf.json"));
    }

    static String resource(String path) throws Exception {
        try (InputStream json = TestFormations.class.getResourceAsStream(path);
             Scanner scanner = new Scanner(json, StandardCharsets.UTF_8.name()).useDelimiter("\\A")) {
            return scanner.next();
        }
    }
}
