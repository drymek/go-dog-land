package pl.godogland.bdd;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.refactoring.listeners.RefactoringElementListener;
import com.intellij.refactoring.rename.RenamePsiElementProcessor;
import com.intellij.usageView.UsageInfo;
import com.intellij.util.IncorrectOperationException;
import org.jetbrains.annotations.NotNull;

public final class GodogStepRenameProcessor extends RenamePsiElementProcessor {
    @Override
    public boolean canProcessElement(@NotNull PsiElement element) {
        return GodogStepRenamer.contextForFeatureElement(element, element.getText()) != null
                || GodogStepRenamer.contextForGoElement(element, element.getText()) != null;
    }

    @Override
    public void renameElement(
            @NotNull PsiElement element,
            @NotNull String newName,
            UsageInfo @NotNull [] usages,
            RefactoringElementListener listener
    ) throws IncorrectOperationException {
        GodogStepRenamer.RenameContext context = GodogStepRenamer.contextForFeatureElement(element, newName);
        if (context == null) {
            context = GodogStepRenamer.contextForGoElement(element, newName);
        }
        if (context == null) {
            super.renameElement(element, newName, usages, listener);
            return;
        }

        Project project = element.getProject();
        GodogStepRenamer.rename(project, context, context.newStepText());
        if (listener != null) {
            listener.elementRenamed(element);
        }
    }
}
