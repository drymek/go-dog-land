package pl.godogland.bdd;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;

import java.util.regex.Pattern;

final class GodogBddTestPattern {
    static final String SETTINGS_KEY = "pl.godogland.bdd.testPattern";
    static final String DEFAULT_PATTERN = "^TestFeatures.*$";

    private GodogBddTestPattern() {
    }

    static String raw(Project project) {
        return PropertiesComponent.getInstance(project).getValue(SETTINGS_KEY, DEFAULT_PATTERN);
    }

    static void save(Project project, String value) {
        PropertiesComponent.getInstance(project).setValue(SETTINGS_KEY, normalized(value), DEFAULT_PATTERN);
    }

    static String featurePattern(Project project) {
        return normalized(raw(project));
    }

    static String featurePattern(String value) {
        return normalized(value);
    }

    static String scenarioPattern(Project project, String scenarioTestName) {
        return scenarioPattern(raw(project), scenarioTestName);
    }

    static String scenarioPattern(String value, String scenarioTestName) {
        return normalized(value) + "/" + Pattern.quote(scenarioTestName) + "$";
    }

    private static String normalized(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_PATTERN;
        }

        return value.trim();
    }
}
