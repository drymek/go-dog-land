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
        JLabel label = new JLabel("Environment variables for Run/Debug, one KEY=value per line:");
        environmentTextArea = new JTextArea(10, 60);
        environmentTextArea.setText(GodogBddEnvironment.raw(project));
        environmentPanel.add(label, BorderLayout.NORTH);
        environmentPanel.add(new JScrollPane(environmentTextArea), BorderLayout.CENTER);

        panel.add(patternPanel, BorderLayout.NORTH);
        panel.add(environmentPanel, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public boolean isModified() {
        return (testPatternField != null && !testPatternField.getText().equals(GodogBddTestPattern.raw(project)))
                || (environmentTextArea != null && !environmentTextArea.getText().equals(GodogBddEnvironment.raw(project)));
    }

    @Override
    public void apply() {
        if (testPatternField != null) {
            GodogBddTestPattern.save(project, testPatternField.getText());
        }
        if (environmentTextArea != null) {
            GodogBddEnvironment.save(project, environmentTextArea.getText());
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
    }

    @Override
    public void disposeUIResources() {
        testPatternField = null;
        environmentTextArea = null;
    }
}
