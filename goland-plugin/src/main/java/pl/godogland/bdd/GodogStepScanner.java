package pl.godogland.bdd;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.plugins.cucumber.steps.AbstractStepDefinition;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class GodogStepScanner {
    private static final Pattern SCENARIO_CONTEXT_PARAMETER = Pattern.compile(
            "\\bfunc\\s+InitializeScenario\\s*\\(\\s*([A-Za-z_][A-Za-z0-9_]*)\\s+\\*\\s*godog\\.ScenarioContext\\s*\\)"
    );
    private static final Pattern RAW_STEP = Pattern.compile("\\b([A-Za-z_][A-Za-z0-9_]*)\\.Step\\s*\\(\\s*`([^`]+)`\\s*,");
    private static final Pattern QUOTED_STEP = Pattern.compile("\\b([A-Za-z_][A-Za-z0-9_]*)\\.Step\\s*\\(\\s*\"((?:\\\\.|[^\"\\\\])+)\"\\s*,");

    private GodogStepScanner() {
    }

    static List<AbstractStepDefinition> scan(PsiFile file) {
        List<AbstractStepDefinition> definitions = new ArrayList<>();
        for (GodogStepRegistration registration : registrations(file)) {
            definitions.add(new GodogStepDefinition(registration.element(), registration.regex()));
        }

        return definitions;
    }

    static List<GodogStepRegistration> registrations(PsiFile file) {
        List<GodogStepRegistration> registrations = new ArrayList<>();
        String text = file.getText();

        for (StepMatch match : stepMatches(text)) {
            PsiElement element = file.findElementAt(match.callStartOffset());
            if (element != null) {
                registrations.add(new GodogStepRegistration(
                        element,
                        match.regex(),
                        match.regexStartOffset(),
                        match.regexEndOffset(),
                        match.callStartOffset(),
                        match.callEndOffset()
                ));
            }
        }

        return registrations;
    }

    static List<String> regexes(String text) {
        List<String> regexes = new ArrayList<>();
        for (StepMatch match : stepMatches(text)) {
            regexes.add(match.regex());
        }

        return regexes;
    }

    static GodogStepRegistration registrationAt(PsiElement element) {
        if (element == null || element.getContainingFile() == null || element.getTextRange().isEmpty()) {
            return null;
        }

        int startOffset = element.getTextRange().getStartOffset();
        int endOffset = element.getTextRange().getEndOffset();
        for (GodogStepRegistration registration : registrations(element.getContainingFile())) {
            if (registration.intersectsOffsetRange(startOffset, endOffset)) {
                return registration;
            }
        }

        return null;
    }

    static GodogStepRegistration registrationCallAt(PsiElement element) {
        if (element == null || element.getContainingFile() == null || element.getTextRange().isEmpty()) {
            return null;
        }

        int startOffset = element.getTextRange().getStartOffset();
        int endOffset = element.getTextRange().getEndOffset();
        for (GodogStepRegistration registration : registrations(element.getContainingFile())) {
            if (registration.intersectsStepCallRange(startOffset, endOffset)) {
                return registration;
            }
        }

        return null;
    }

    private static List<StepMatch> stepMatches(String text) {
        Set<String> contextVariables = scenarioContextVariables(text);
        List<StepMatch> matches = new ArrayList<>();

        addMatches(text, RAW_STEP, contextVariables, matches);
        addMatches(text, QUOTED_STEP, contextVariables, matches);

        return matches;
    }

    private static Set<String> scenarioContextVariables(String text) {
        Set<String> variables = new HashSet<>();
        Matcher matcher = SCENARIO_CONTEXT_PARAMETER.matcher(text);
        while (matcher.find()) {
            variables.add(matcher.group(1));
        }

        return variables;
    }

    private static void addMatches(String text, Pattern pattern, Set<String> contextVariables, List<StepMatch> matches) {
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            if (isScenarioContextVariable(matcher.group(1), contextVariables)) {
                matches.add(new StepMatch(
                        matcher.start(),
                        lineEndOffset(text, matcher.end()),
                        unescape(matcher.group(2)),
                        matcher.start(2),
                        matcher.end(2)
                ));
            }
        }
    }

    private static boolean isScenarioContextVariable(String variableName, Set<String> contextVariables) {
        return contextVariables.isEmpty() ? "ctx".equals(variableName) : contextVariables.contains(variableName);
    }

    private static String unescape(String value) {
        return value
                .replace("\\\\", "\\")
                .replace("\\\"", "\"");
    }

    private static int lineEndOffset(String text, int offset) {
        int lineEnd = text.indexOf('\n', offset);
        return lineEnd < 0 ? text.length() : lineEnd;
    }

    private record StepMatch(
            int callStartOffset,
            int callEndOffset,
            String regex,
            int regexStartOffset,
            int regexEndOffset
    ) {
    }
}
