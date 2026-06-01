package pl.godogland.bdd;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.search.SearchScope;
import org.jetbrains.plugins.cucumber.psi.GherkinStep;
import org.jetbrains.plugins.cucumber.steps.AbstractStepDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

final class GodogStepDefinition extends AbstractStepDefinition {
    private final String regex;

    GodogStepDefinition(@NotNull PsiElement element, @NotNull String regex) {
        super(element);
        this.regex = regex;
    }

    @Override
    public @NotNull List<String> getVariableNames() {
        return Collections.emptyList();
    }

    @Override
    protected @NotNull String getCucumberRegexFromElement(@NotNull PsiElement element) {
        return regex == null ? "" : regex;
    }

    @Override
    public void setValue(String newValue) {
        PsiElement element = getElement();
        GodogStepRegistration registration = GodogStepScanner.registrationCallAt(element);
        if (registration == null) {
            return;
        }

        PsiFile file = element.getContainingFile();
        Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null) {
            return;
        }

        String regex = normalizeRegex(newValue);
        String escaped = escapeForExistingLiteral(document.getText(), registration, regex);
        document.replaceString(registration.regexStartOffset(), registration.regexEndOffset(), escaped);
        PsiDocumentManager.getInstance(file.getProject()).commitDocument(document);
        FileDocumentManager.getInstance().saveDocument(document);
    }

    public @NotNull Collection<GherkinStep> findSteps(@NotNull SearchScope scope) {
        return GodogFeatureUsageFinder.findUsages(this, scope);
    }

    private static String normalizeRegex(String value) {
        String regex = value == null ? "" : value.trim();
        if (!regex.startsWith("^")) {
            regex = "^" + regex;
        }
        if (!regex.endsWith("$")) {
            regex = regex + "$";
        }
        return regex;
    }

    private static String escapeForExistingLiteral(String text, GodogStepRegistration registration, String value) {
        int before = registration.regexStartOffset() - 1;
        if (before >= 0 && text.charAt(before) == '"') {
            return value.replace("\\", "\\\\").replace("\"", "\\\"");
        }

        return value.replace("`", "` + \"`\" + `");
    }
}
