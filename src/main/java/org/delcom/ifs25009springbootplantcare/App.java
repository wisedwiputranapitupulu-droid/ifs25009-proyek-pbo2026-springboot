package org.delcom.ifs25009springbootplantcare;

import javax.sql.DataSource;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.dependency.StyleSheet;
import org.delcom.ifs25009springbootplantcare.adapter.repository.SchemaInitializer;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

@SpringBootApplication
@com.vaadin.flow.component.page.Push
@StyleSheet(com.vaadin.flow.theme.lumo.Lumo.STYLESHEET)
@StyleSheet("context://plantcare.css")
public class App implements AppShellConfigurator {
    public static void main(String[] args) {
        DotEnv.load(java.nio.file.Path.of(".env"));
        SpringApplication.run(App.class, args);
    }

    @Bean
    @Order(1)
    ApplicationRunner schemaRunner(DataSource dataSource) {
        return args -> new SchemaInitializer(dataSource).initialize();
    }
}
