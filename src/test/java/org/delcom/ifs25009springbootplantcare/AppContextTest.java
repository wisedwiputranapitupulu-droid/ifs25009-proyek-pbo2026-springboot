package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AppContextTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired org.delcom.ifs25009springbootplantcare.usecase.AuthUseCase auth;
    @Autowired org.delcom.ifs25009springbootplantcare.usecase.PlantUseCase plants;

    @Test void contextAndSeedDataLoaded() {
        assertNotNull(jdbc);
        assertNotNull(auth);
        assertNotNull(plants);
        assertTrue(jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class) >= 1);
        assertTrue(jdbc.queryForObject("SELECT COUNT(*) FROM plants", Integer.class) >= 5);
    }

    @Test void appSchemaRunnerBeanIsAvailable() throws Exception {
        App app = new App();
        Method method = App.class.getDeclaredMethod("schemaRunner", javax.sql.DataSource.class);
        method.setAccessible(true);
        assertNotNull(method.invoke(app, jdbc.getDataSource()));
    }

    @Test void appConfigBeansAreAvailable() {
        org.delcom.ifs25009springbootplantcare.config.AppConfig config =
                new org.delcom.ifs25009springbootplantcare.config.AppConfig();
        assertNotNull(config.fileStorage("target/test-uploads"));
        assertNotNull(config.clock());
        assertNotNull(config.passwordHasher());
        assertNotNull(config.userRepository(jdbc));
        assertNotNull(config.plantRepository(jdbc));
        assertNotNull(config.careLogRepository(jdbc));
        assertNotNull(config.leafDiagnosisRepository(jdbc));
        assertNotNull(config.jdbcTemplate(jdbc.getDataSource()));
        assertNotNull(config.plantAiService("", "key", "model"));
        assertNotNull(config.plantAiService(null, "key", "model"));
        assertNotNull(config.plantAiService("http://localhost", "key", "model"));
    }

    @Test void appMainStartsWithoutWebServer() {
        App.main(new String[]{
                "--server.port=0",
                "--spring.datasource.url=jdbc:h2:mem:app-main-" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "--spring.datasource.username=sa",
                "--spring.datasource.password="
        });
        assertTrue(true);
    }

    @Test void seedRunnerHandlesNonEmptyAndBlankPasswordBranches() throws Exception {
        var users = new org.delcom.ifs25009springbootplantcare.adapter.repository.InMemoryUserRepository();
        var plantsRepo = new org.delcom.ifs25009springbootplantcare.adapter.repository.InMemoryPlantRepository();
        var hasher = new org.delcom.ifs25009springbootplantcare.adapter.security.BCryptPasswordHasher();
        var auth = new org.delcom.ifs25009springbootplantcare.usecase.AuthUseCase(users, hasher);
        var config = new org.delcom.ifs25009springbootplantcare.config.AppConfig();
        var runner = config.seedRunner(auth, plantsRepo, hasher, "seed", "", "Seed");
        runner.run(null);
        runner.run(null);
        var namedRunner = config.seedRunner(auth, plantsRepo, hasher, "seed2", "password123", "Seed2");
        namedRunner.run(null);
        var nullPasswordRunner = config.seedRunner(auth, plantsRepo, hasher, "seed3", null, "Seed3");
        nullPasswordRunner.run(null);
        assertFalse(plantsRepo.findAll().isEmpty());
    }

    @Test void appShellRegistersFavicon() {
        var settings = org.mockito.Mockito.mock(com.vaadin.flow.server.AppShellSettings.class);
        new App().configurePage(settings);
        org.mockito.Mockito.verify(settings).addFavIcon("icon", "icons/favicon.svg", "any");
    }
}
