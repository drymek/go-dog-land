package pl.godogland.bdd;

import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;

final class GodogStepRegistration {
    private final PsiElement element;
    private final String regex;
    private final int callStartOffset;
    private final int callEndOffset;
    private final int regexStartOffset;
    private final int regexEndOffset;

    GodogStepRegistration(@NotNull PsiElement element, @NotNull String regex, int regexStartOffset, int regexEndOffset) {
        this(element, regex, regexStartOffset, regexEndOffset, regexStartOffset, regexEndOffset);
    }

    GodogStepRegistration(
            @NotNull PsiElement element,
            @NotNull String regex,
            int regexStartOffset,
            int regexEndOffset,
            int callStartOffset,
            int callEndOffset
    ) {
        this.element = element;
        this.regex = regex;
        this.callStartOffset = callStartOffset;
        this.callEndOffset = callEndOffset;
        this.regexStartOffset = regexStartOffset;
        this.regexEndOffset = regexEndOffset;
    }

    PsiElement element() {
        return element;
    }

    String regex() {
        return regex;
    }

    int regexStartOffset() {
        return regexStartOffset;
    }

    int regexEndOffset() {
        return regexEndOffset;
    }

    boolean containsOffsetRange(int startOffset, int endOffset) {
        return startOffset >= regexStartOffset && endOffset <= regexEndOffset;
    }

    boolean intersectsOffsetRange(int startOffset, int endOffset) {
        return startOffset < regexEndOffset && endOffset > regexStartOffset;
    }

    boolean intersectsStepCallRange(int startOffset, int endOffset) {
        return startOffset < callEndOffset && endOffset > callStartOffset;
    }
}
