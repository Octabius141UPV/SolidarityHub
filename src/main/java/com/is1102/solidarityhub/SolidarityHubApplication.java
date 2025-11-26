package com.is1102.solidarityhub;

import com.vaadin.flow.component.page.Push;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.scheduling.annotation.EnableAsync;

@Push
@SpringBootApplication
@EnableAsync
@Theme("solidarity")
public class SolidarityHubApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(SolidarityHubApplication.class, args);
    }
}
