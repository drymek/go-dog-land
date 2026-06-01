package pl.godogland.bdd;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class GodogBddEnvironment {
    static final String SETTINGS_KEY = "pl.godogland.bdd.environment";
    static final String PRESETS_SETTINGS_KEY = "pl.godogland.bdd.environment.presets";

    private GodogBddEnvironment() {
    }

    static String raw(Project project) {
        return PropertiesComponent.getInstance(project).getValue(SETTINGS_KEY, "");
    }

    static void save(Project project, String value) {
        PropertiesComponent.getInstance(project).setValue(SETTINGS_KEY, value == null ? "" : value);
    }

    static String rawPresets(Project project) {
        return PropertiesComponent.getInstance(project).getValue(PRESETS_SETTINGS_KEY, "");
    }

    static void savePresets(Project project, String value) {
        PropertiesComponent.getInstance(project).setValue(PRESETS_SETTINGS_KEY, value == null ? "" : value);
    }

    static Map<String, String> userEnvironment(Project project) {
        return parse(raw(project));
    }

    static List<GodogBddEnvironmentPreset> presets(Project project) {
        List<GodogBddEnvironmentPreset> parsed = parsePresets(rawPresets(project));
        if (!parsed.isEmpty()) {
            return parsed;
        }

        return List.of(new GodogBddEnvironmentPreset(
                GodogBddEnvironmentPreset.DEFAULT_NAME,
                userEnvironment(project)
        ));
    }

    static List<GodogBddEnvironmentPreset> parsePresets(String text) {
        List<GodogBddEnvironmentPreset> presets = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return presets;
        }

        String currentName = null;
        StringBuilder currentBody = new StringBuilder();
        for (String rawLine : text.split("\\R", -1)) {
            String line = rawLine.trim();
            if (line.startsWith("[") && line.endsWith("]") && line.length() > 2) {
                addPreset(presets, currentName, currentBody.toString());
                currentName = line.substring(1, line.length() - 1).trim();
                currentBody.setLength(0);
                continue;
            }

            if (currentName != null) {
                currentBody.append(rawLine).append('\n');
            }
        }

        addPreset(presets, currentName, currentBody.toString());
        return presets;
    }

    static Map<String, String> parse(String text) {
        Map<String, String> environment = new LinkedHashMap<>();
        if (text == null || text.isBlank()) {
            return environment;
        }

        for (String rawLine : text.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }

            int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }

            String key = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();
            if (!key.isEmpty()) {
                environment.put(key, unquote(value));
            }
        }

        return environment;
    }

    private static void addPreset(List<GodogBddEnvironmentPreset> presets, String name, String body) {
        if (name == null || name.isBlank()) {
            return;
        }

        presets.add(new GodogBddEnvironmentPreset(name, parse(body)));
    }

    private static String unquote(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }

        return value;
    }
}
