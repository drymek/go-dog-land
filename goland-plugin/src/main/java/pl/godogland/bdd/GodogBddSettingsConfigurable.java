package pl.godogland.bdd;

import com.intellij.openapi.options.SearchableConfigurable;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;

public final class GodogBddSettingsConfigurable implements SearchableConfigurable {
    private final Project project;
    private JTextField testPatternField;
    private JTextArea environmentTextArea;
    private JTextArea environmentPresetsTextArea;

    public GodogBddSettingsConfigurable(Project project) {
        this.project = project;
    }

    @Override
    public @NotNull String getId() {
        return "godogland.bdd.runner";
    }

    @Override
    public String getDisplayName() {
        return "GoDogLand BDD Runner";
    }

    @Override
    public JComponent createComponent() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel patternPanel = new JPanel(new BorderLayout(0, 4));
        JLabel patternLabel = new JLabel("Godog test function pattern:");
        testPatternField = new JTextField(GodogBddTestPattern.raw(project), 60);
        patternPanel.add(patternLabel, BorderLayout.NORTH);
        patternPanel.add(testPatternField, BorderLayout.CENTER);

        JPanel environmentPanel = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel("Default environment variables for Run/Debug, one KEY=value per line:");
        environmentTextArea = new JTextArea(10, 60);
        environmentTextArea.setText(GodogBddEnvironment.raw(project));
        environmentPanel.add(label, BorderLayout.NORTH);
        environmentPanel.add(new JScrollPane(environmentTextArea), BorderLayout.CENTER);

        JPanel presetsPanel = new JPanel(new BorderLayout(0, 4));
        JLabel presetsLabel = new JLabel("Named environment presets, INI style: [Local] followed by KEY=value lines:");
        environmentPresetsTextArea = new JTextArea(10, 60);
        environmentPresetsTextArea.setText(GodogBddEnvironment.rawPresets(project));
        presetsPanel.add(presetsLabel, BorderLayout.NORTH);
        presetsPanel.add(new JScrollPane(environmentPresetsTextArea), BorderLayout.CENTER);

        JPanel environmentsPanel = new JPanel(new BorderLayout(0, 8));
        environmentsPanel.add(environmentPanel, BorderLayout.NORTH);
        environmentsPanel.add(presetsPanel, BorderLayout.CENTER);

        panel.add(patternPanel, BorderLayout.NORTH);
        panel.add(environmentsPanel, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public boolean isModified() {
        return (testPatternField != null && !testPatternField.getText().equals(GodogBddTestPattern.raw(project)))
                || (environmentTextArea != null && !environmentTextArea.getText().equals(GodogBddEnvironment.raw(project)))
                || (environmentPresetsTextArea != null && !environmentPresetsTextArea.getText().equals(GodogBddEnvironment.rawPresets(project)));
    }

    @Override
    public void apply() {
        if (testPatternField != null) {
            GodogBddTestPattern.save(project, testPatternField.getText());
        }
        if (environmentTextArea != null) {
            GodogBddEnvironment.save(project, environmentTextArea.getText());
        }
        if (environmentPresetsTextArea != null) {
            GodogBddEnvironment.savePresets(project, environmentPresetsTextArea.getText());
        }
    }

    @Override
    public void reset() {
        if (testPatternField != null) {
            testPatternField.setText(GodogBddTestPattern.raw(project));
        }
        if (environmentTextArea != null) {
            environmentTextArea.setText(GodogBddEnvironment.raw(project));
        }
        if (environmentPresetsTextArea != null) {
            environmentPresetsTextArea.setText(GodogBddEnvironment.rawPresets(project));
        }
    }

    @Override
    public void disposeUIResources() {
        testPatternField = null;
        environmentTextArea = null;
        environmentPresetsTextArea = null;
    }
}
