package com.cvezga.winecooler.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    private final ObjectProvider<BuildProperties> buildProperties;

    public WebController(ObjectProvider<BuildProperties> buildProperties) {
        this.buildProperties = buildProperties;
    }

    /**
     * Renders the main page and exposes the build version when build metadata is available.
     *
     * @param model view model receiving {@code buildVersion}, or {@code unavailable} if absent
     * @return the main page template name
     */
    @GetMapping("/")
    public String index(Model model) {
        BuildProperties properties = buildProperties.getIfAvailable();
        model.addAttribute("buildVersion", properties == null ? "unavailable" : properties.getVersion());
        return "index";
    }

    /**
     * Renders the temperature chart page.
     *
     * @return the chart page template name
     */
    @GetMapping("/chart")
    public String chart() {
        return "chart";
    }
}
