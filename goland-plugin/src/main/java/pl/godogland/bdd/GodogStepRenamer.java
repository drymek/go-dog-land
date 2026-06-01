package pl.godogland.bdd;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.plugins.cucumber.psi.GherkinStep;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

final class GodogStepRenamer {
    private GodogStepRenamer() {
    }

    static RenameContext contextForFeatureElement(PsiElement element, String newElementText) {
        if (element == null || element.getContainingFile() == null) {
            return null;
        }

        PsiFile file = element.getContainingFile();
        Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null || element.getTextRange().isEmpty()) {
            return null;
        }

        int line = document.getLineNumber(element.getTextRange().getStartOffset());
        int lineStart = document.getLineStartOffset(line);
        int lineEnd = document.getLineEndOffset(line);
        String lineText = document.getText(new TextRange(lineStart, lineEnd));
        String oldStepText = GodogFeatureSteps.stepText(lineText);
        int stepTextStart = GodogFeatureSteps.stepTextStartOffset(lineText);
        if (oldStepText == null || stepTextStart < 0) {
            return null;
        }

        PsiElement definition = GodogStepMatcher.findDefinition(file, oldStepText);
        GodogStepRegistration registration = definition == null ? null : GodogStepScanner.registrationAt(definition);
        if (registration == null || compile(registration.regex()) == null) {
            return null;
        }

        int replaceStart = Math.max(element.getTextRange().getStartOffset(), lineStart + stepTextStart);
        int replaceEnd = Math.min(element.getTextRange().getEndOffset(), lineEnd);
        if (replaceStart > replaceEnd) {
            return null;
        }

        int relativeStart = replaceStart - (lineStart + stepTextStart);
        int relativeEnd = replaceEnd - (lineStart + stepTextStart);
        String newStepText = oldStepText.substring(0, relativeStart)
                + newElementText
                + oldStepText.substring(relativeEnd);
        return contextForRegistration(file.getProject(), registration, oldStepText, newStepText);
    }

    static RenameContext contextForFeatureLine(PsiFile file, int offset) {
        Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null || offset < 0 || offset > document.getTextLength()) {
            return null;
        }

        int line = document.getLineNumber(Math.max(0, Math.min(offset, document.getTextLength() - 1)));
        String lineText = GodogFeatureSteps.lineText(document, line);
        String stepText = GodogFeatureSteps.stepText(lineText);
        if (stepText == null) {
            return null;
        }

        PsiElement definition = GodogStepMatcher.findDefinition(file, stepText);
        GodogStepRegistration registration = definition == null ? null : GodogStepScanner.registrationAt(definition);
        return registration == null ? null : contextForRegistration(file.getProject(), registration, stepText, stepText);
    }

    static RenameContext contextForGoElement(PsiElement element, String newElementText) {
        GodogStepRegistration registration = GodogStepScanner.registrationAt(element);
        if (registration == null || compile(registration.regex()) == null) {
            return null;
        }

        String oldStepText = firstFeatureUsageText(element.getProject(), registration);
        if (oldStepText == null) {
            return null;
        }

        String oldElementText = element == null ? "" : element.getText();
        String newStepText = oldElementText.isEmpty()
                ? oldStepText
                : oldStepText.replace(oldElementText, newElementText);
        return contextForRegistration(element.getProject(), registration, oldStepText, newStepText);
    }

    static RenameContext contextForGoRegistration(PsiElement element) {
        GodogStepRegistration registration = GodogStepScanner.registrationCallAt(element);
        if (registration == null || compile(registration.regex()) == null) {
            return null;
        }

        String oldStepText = firstFeatureUsageText(element.getProject(), registration);
        return oldStepText == null ? null : contextForRegistration(element.getProject(), registration, oldStepText, oldStepText);
    }

    static void rename(Project project, RenameContext context, String newStepText) {
        WriteCommandAction.runWriteCommandAction(project, "Rename Godog Step", null, () -> {
            replaceFeatureUsages(context.usages(), newStepText);
            replaceRegistration(context.registration(), newStepText);
            FileDocumentManager.getInstance().saveAllDocuments();
        });
    }

    private static RenameContext contextForRegistration(
            Project project,
            GodogStepRegistration registration,
            String oldStepText,
            String newStepText
    ) {
        Pattern pattern = compile(registration.regex());
        if (pattern == null) {
            return null;
        }

        Collection<GherkinStep> usages = GodogFeatureUsageFinder.findUsages(
                pattern,
                project,
                GlobalSearchScope.projectScope(project)
        );
        return new RenameContext(oldStepText, newStepText, registration, usages);
    }

    private static String firstFeatureUsageText(Project project, GodogStepRegistration registration) {
        Pattern pattern = compile(registration.regex());
        if (pattern == null) {
            return null;
        }

        return GodogFeatureUsageFinder.findUsages(pattern, project, GlobalSearchScope.projectScope(project))
                .stream()
                .map(usage -> GodogFeatureUsageFinder.stepText(usage.getContainingFile(), usage))
                .filter(name -> name != null && !name.isBlank())
                .findFirst()
                .orElse(null);
    }

    private static void replaceFeatureUsages(Collection<GherkinStep> usages, String newStepText) {
        List<GherkinStep> sorted = new ArrayList<>(usages);
        sorted.sort(Comparator.comparingInt((GherkinStep step) -> step.getTextRange().getStartOffset()).reversed());

        for (GherkinStep step : sorted) {
            PsiFile file = step.getContainingFile();
            Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
            if (document == null) {
                continue;
            }

            int line = document.getLineNumber(step.getTextRange().getStartOffset());
            int lineStart = document.getLineStartOffset(line);
            int lineEnd = document.getLineEndOffset(line);
            String lineText = document.getText(new TextRange(lineStart, lineEnd));
            int stepTextStart = GodogFeatureSteps.stepTextStartOffset(lineText);
            if (stepTextStart < 0) {
                continue;
            }

            document.replaceString(lineStart + stepTextStart, lineEnd, newStepText);
        }
    }

    private static void replaceRegistration(GodogStepRegistration registration, String newStepText) {
        PsiFile file = registration.element().getContainingFile();
        Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null) {
            return;
        }

        String regex = GodogStepDefinitionGenerator.regexForStepText(newStepText);
        String escaped = escapeForExistingLiteral(document.getText(), registration, regex);
        document.replaceString(registration.regexStartOffset(), registration.regexEndOffset(), escaped);
    }

    private static String escapeForExistingLiteral(String text, GodogStepRegistration registration, String value) {
        int before = registration.regexStartOffset() - 1;
        if (before >= 0 && text.charAt(before) == '"') {
            return value.replace("\\", "\\\\").replace("\"", "\\\"");
        }

        return value.replace("`", "` + \"`\" + `");
    }

    private static Pattern compile(String regex) {
        try {
            return Pattern.compile(regex);
        } catch (PatternSyntaxException ignored) {
            return null;
        }
    }

    record RenameContext(
            String oldStepText,
            String newStepText,
            GodogStepRegistration registration,
            Collection<GherkinStep> usages
    ) {
    }
}
