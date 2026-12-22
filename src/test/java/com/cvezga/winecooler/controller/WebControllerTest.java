package com.cvezga.winecooler.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.info.BuildProperties;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class WebControllerTest {

    @Test
    void servesIndexWithMavenBuildVersion() throws Exception {
        MockMvcBuilders.standaloneSetup(new WebController(buildPropertiesProvider(buildProperties("0.1.2-SNAPSHOT"))))
                .setViewResolvers((viewName, locale) -> (model, request, response) -> {})
                .build()
                .perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("buildVersion", "0.1.2-SNAPSHOT"));

        assertTrue(renderIndex("0.1.2-SNAPSHOT").contains("<span>0.1.2-SNAPSHOT</span>"));
    }

    @Test
    void servesIndexWhenBuildMetadataIsUnavailable() throws Exception {
        MockMvcBuilders.standaloneSetup(new WebController(buildPropertiesProvider(null)))
                .setViewResolvers((viewName, locale) -> (model, request, response) -> {})
                .build()
                .perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("buildVersion", "unavailable"));

        assertTrue(renderIndex("unavailable").contains("<span>unavailable</span>"));
    }

    @Test
    void servesTheTemperatureChartPage() throws Exception {
        MockMvcBuilders.standaloneSetup(new WebController(buildPropertiesProvider(null)))
                .setViewResolvers((viewName, locale) -> (model, request, response) -> {})
                .build()
                .perform(get("/chart"))
                .andExpect(status().isOk())
                .andExpect(view().name("chart"));
    }

    private ObjectProvider<BuildProperties> buildPropertiesProvider(BuildProperties buildProperties) {
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        if (buildProperties != null) {
            beanFactory.registerSingleton("buildProperties", buildProperties);
        }
        return beanFactory.getBeanProvider(BuildProperties.class);
    }

    private BuildProperties buildProperties(String version) {
        Properties properties = new Properties();
        properties.setProperty("version", version);
        return new BuildProperties(properties);
    }

    private String renderIndex(String version) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);

        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);
        Context context = new Context();
        context.setVariable("buildVersion", version);
        return templateEngine.process("index", context);
    }
}