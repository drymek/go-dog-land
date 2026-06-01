package pl.godogland.bdd;

import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.refactoring.rename.RenameHandler;
import org.jetbrains.annotations.NotNull;

public final class GodogStepRenameHandler implements RenameHandler {
    @Override
    public boolean isAvailableOnDataContext(@NotNull DataContext dataContext) {
        Project project = CommonDataKeys.PROJECT.getData(dataContext);
        Editor editor = CommonDataKeys.EDITOR.getData(dataContext);
        PsiFile file = CommonDataKeys.PSI_FILE.getData(dataContext);
        return project != null && editor != null && file != null && contextAt(file, editor) != null;
    }

    @Override
    public boolean isRenaming(@NotNull DataContext dataContext) {
        return isAvailableOnDataContext(dataContext);
    }

    @Override
    public void invoke(@NotNull Project project, Editor editor, PsiFile file, DataContext dataContext) {
        GodogStepRenamer.RenameContext context = contextAt(file, editor);
        if (context == null) {
            return;
        }

        String newStepText = Messages.showInputDialog(
                project,
                "Rename Godog step text:",
                "Rename Godog Step",
                Messages.getQuestionIcon(),
                context.oldStepText(),
                null
        );
        if (newStepText == null || newStepText.trim().isEmpty() || newStepText.equals(context.oldStepText())) {
            return;
        }

        GodogStepRenamer.rename(project, context, newStepText.trim());
    }

    @Override
    public void invoke(@NotNull Project project, PsiElement @NotNull [] elements, DataContext dataContext) {
        Editor editor = CommonDataKeys.EDITOR.getData(dataContext);
        PsiFile file = CommonDataKeys.PSI_FILE.getData(dataContext);
        if (editor != null && file != null) {
            invoke(project, editor, file, dataContext);
        }
    }

    private static GodogStepRenamer.RenameContext contextAt(PsiFile file, Editor editor) {
        if (file.getVirtualFile() == null) {
            return null;
        }

        int offset = editor.getCaretModel().getOffset();
        if (file.getName().endsWith(".feature")) {
            return GodogStepRenamer.contextForFeatureLine(file, offset);
        }

        GodogStepRegistration registration = GodogStepScanner.registrationCallAt(file.findElementAt(Math.max(0, offset - 1)));
        if (registration == null) {
            registration = GodogStepScanner.registrationCallAt(file.findElementAt(offset));
        }
        if (registration == null) {
            return null;
        }

        return GodogStepRenamer.contextForGoRegistration(registration.element());
    }
}
