package pl.godogland.bdd;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

record GodogBddEnvironmentPreset(@NotNull String name, @NotNull Map<String, String> environment) {
    static final String DEFAULT_NAME = "Default";

    String runTitle(String title) {
        return isDefault() ? title : title + " [" + name + "]";
    }

    String debugTitle(String title) {
        return isDefault() ? title : title + " [" + name + "]";
    }

    String runTooltip(String tooltip) {
        return isDefault() ? tooltip : tooltip + " with " + name;
    }

    String debugTooltip(String tooltip) {
        return isDefault() ? tooltip : tooltip + " with " + name;
    }

    private boolean isDefault() {
        return DEFAULT_NAME.equals(name);
    }
}
