/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.boot.web.servlet.error.ErrorController
 *  org.springframework.context.annotation.ComponentScan
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.servlet.ModelAndView
 */
package com.mulesoft.services.mfpaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@SpringBootApplication
@ComponentScan(value={"com.mulesoft.services"})
public class MfpaWebApplication
implements ErrorController {
    private static final String PATH = "/error";

    public static void main(String[] args) {
        SpringApplication.run(MfpaWebApplication.class, (String[])args);
    }

    @GetMapping(value={"/error"})
    public ModelAndView index() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("mfpa-ui/index.html");
        return modelAndView;
    }

    public String getErrorPath() {
        return PATH;
    }
}
