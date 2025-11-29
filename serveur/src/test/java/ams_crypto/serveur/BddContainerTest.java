package ams_crypto.serveur;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public abstract class BddContainerTest {

    //DEFINITION DU CONTAINER POSTGRESQL
    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:16")
        .withDatabaseName("testdb")
        .withUsername("testuser")
        .withPassword("testpass")
        .withExposedPorts(5432)
        .withCreateContainerCmdModifier(cmd -> cmd.withHostName("localhost"));
    
    //INJECTION DE LA CONFIGURATION DANS SPRING
    @DynamicPropertySource
    static void setDatasourceProperties(DynamicPropertyRegistry registry) {
        // Ces propriétés sont utilisées par Spring Data/JPA
        registry.add("spring.datasource.url",
        () -> String.format("jdbc:postgresql://%s:%d/testdb",
                postgresContainer.getHost(),
                postgresContainer.getMappedPort(5432)));
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }
}
