package com.amazon.automation.runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"com.amazon.automation.steps", "com.amazon.automation.hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports.html",
        "json:target/cucumber.json",
        "junit:target/cucumber.xml",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm" // 👈 este es el plugin de Allure
    },
    monochrome = true,
    tags = "@Regression"
)
public class CucumberTest {
    // Runner vacío, Cucumber se encarga de todo
}
