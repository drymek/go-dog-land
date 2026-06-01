package pl.godogland.bdd;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

final class GodogBddDebugAction extends AnAction {
    private final Project project;
    private final PsiFile file;
    private final GodogBddRunTarget target;
    private final GodogBddEnvironmentPreset preset;

    GodogBddDebugAction(Project project, PsiFile file, GodogBddRunTarget target) {
        this(project, file, target, new GodogBddEnvironmentPreset(
                GodogBddEnvironmentPreset.DEFAULT_NAME,
                GodogBddEnvironment.userEnvironment(project)
        ));
    }

    GodogBddDebugAction(Project project, PsiFile file, GodogBddRunTarget target, GodogBddEnvironmentPreset preset) {
        super(preset.debugTooltip(target.debugTooltip()), null, AllIcons.Actions.StartDebugger);
        this.project = project;
        this.file = file;
        this.target = target;
        this.preset = preset;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        GodogBddDebugger.debug(project, file, target, preset);
    }
}
