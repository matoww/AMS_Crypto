package ams_crypto.serveur;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiGeneratorTest {

    @Autowired
    private RestTemplate restTemplate;

    @LocalServerPort
    private int port;

    @Test
    void generateOpenApiJson() throws Exception {
        String url = "http://localhost:" + port + "/v3/api-docs";
        String response = restTemplate.getForObject(url, String.class);
        Path outputPath = Paths.get("target/docs/openapi.json");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, response);
        assertTrue(true);
    }
}