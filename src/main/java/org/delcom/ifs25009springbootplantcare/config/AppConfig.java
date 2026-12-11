package org.delcom.ifs25009springbootplantcare.config;

import java.net.http.HttpClient;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;

import javax.sql.DataSource;

import org.delcom.ifs25009springbootplantcare.adapter.ai.InMemoryPlantAiService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.OpenAiPlantService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.ResilientPlantAiService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.RuleBasedPlantAiService;
import org.delcom.ifs25009springbootplantcare.adapter.repository.*;
import org.delcom.ifs25009springbootplantcare.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25009springbootplantcare.adapter.storage.LocalFileStorage;
import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import org.delcom.ifs25009springbootplantcare.domain.port.IFileStorage;
import org.delcom.ifs25009springbootplantcare.domain.port.IPasswordHasher;
import org.delcom.ifs25009springbootplantcare.domain.port.IPlantAiService;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import org.delcom.ifs25009springbootplantcare.usecase.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    private static final Duration AI_CONNECT_TIMEOUT = Duration.ofSeconds(10);

    @Bean public JdbcTemplate jdbcTemplate(DataSource dataSource) { return new JdbcTemplate(dataSource); }
    @Bean public IUserRepository userRepository(JdbcTemplate jdbc) { return new JdbcUserRepository(jdbc); }
    @Bean public IPlantRepository plantRepository(JdbcTemplate jdbc) { return new JdbcPlantRepository(jdbc); }
    @Bean public ICareLogRepository careLogRepository(JdbcTemplate jdbc) { return new JdbcCareLogRepository(jdbc); }
    @Bean public ILeafDiagnosisRepository leafDiagnosisRepository(JdbcTemplate jdbc) { return new JdbcLeafDiagnosisRepository(jdbc); }
    @Bean public IPasswordHasher passwordHasher() { return new BCryptPasswordHasher(); }
    @Bean public Clock clock() { return Clock.systemDefaultZone(); }

    @Bean public IFileStorage fileStorage(@Value("${app.upload-dir:uploads}") String dir) {
        return new LocalFileStorage(Path.of(dir));
    }

    @Bean
    public IPlantAiService plantAiService(
            @Value("${app.openai.endpoint:}") String endpoint,
            @Value("${app.openai.key:}") String key,
            @Value("${app.openai.model:test}") String model) {
        // Tanpa endpoint, pakai implementasi in-memory agar app tetap jalan.
        if (endpoint == null || endpoint.isBlank()) {
            return new InMemoryPlantAiService();
        }
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(AI_CONNECT_TIMEOUT)
                .build();
        // Panggil AI dulu; kalau gagal, jatuh ke rule-based.
        return new ResilientPlantAiService(
                new OpenAiPlantService(client, endpoint.trim(), key, model),
                new RuleBasedPlantAiService());
    }

    @Bean public AuthUseCase authUseCase(IUserRepository users, IPasswordHasher hasher) { return new AuthUseCase(users, hasher); }
    @Bean public UserUseCase userUseCase(IUserRepository users, IPasswordHasher hasher) { return new UserUseCase(users, hasher); }
    @Bean public PlantUseCase plantUseCase(IPlantRepository plants, ICareLogRepository logs, ILeafDiagnosisRepository diagnoses, Clock clock) {
        return new PlantUseCase(plants, logs, diagnoses, clock);
    }
    @Bean public CareLogUseCase careLogUseCase(ICareLogRepository logs, PlantUseCase plants, Clock clock) {
        return new CareLogUseCase(logs, plants, clock);
    }
    @Bean public LeafDiagnosisUseCase leafDiagnosisUseCase(ILeafDiagnosisRepository diagnoses) { return new LeafDiagnosisUseCase(diagnoses); }
    @Bean public PlantAiUseCase plantAiUseCase(IPlantAiService ai, ILeafDiagnosisRepository diagnoses, PlantUseCase plants, Clock clock) {
        return new PlantAiUseCase(ai, diagnoses, plants, clock);
    }

    @Bean
    @Order(2)
    public ApplicationRunner seedRunner(AuthUseCase auth, IPlantRepository plants, IPasswordHasher hasher,
            @Value("${app.root.username:admin}") String username,
            @Value("${app.root.password:}") String password,
            @Value("${app.root.fullname:Administrator}") String fullName) {
        return args -> {
            String rootPassword = password == null || password.isBlank() ? randomSecret() : password;
            var admin = auth.seedAdmin(username, rootPassword, fullName);
            if (plants.findByUserId(admin.id()).isEmpty()) {
                var now = java.time.LocalDateTime.now();
                Object[][] seed = {
                    {"Monstera Deliciosa","Tanaman Hias Indoor","INDOOR",7,"HEALTHY"},
                    {"Calathea Orbifolia","Tanaman Hias Indoor","INDOOR",4,"NEEDS_WATER"},
                    {"Tomat Ceri","Sayur Buah","OUTDOOR",2,"SICK"},
                    {"Lidah Mertua","Tanaman Hias Indoor","INDOOR",10,"HEALTHY"},
                    {"Anggrek Bulan","Tanaman Hias","BALCONY",5,"NEEDS_WATER"}
                };
                for (Object[] row : seed) {
                    var last = java.time.LocalDate.now();
                    int interval = (Integer) row[3];
                    plants.save(new Plant(null, admin.id(), (String) row[0], (String) row[1],
                            Plant.Placement.valueOf((String) row[2]), interval, last, last.plusDays(interval),
                            Plant.HealthStatus.valueOf((String) row[4]), null, now));
                }
            }
        };
    }

    /** Kata sandi acak untuk admin bila ROOT_PASSWORD tidak diisi, supaya tidak ada kredensial bawaan di kode. */
    private static String randomSecret() {
        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String dir = System.getProperty("app.upload-dir",
                System.getenv().getOrDefault("UPLOAD_DIR", "uploads"));
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + dir + "/");
    }
}