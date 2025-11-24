package io.github.luons.idea.parser.func;

import com.intellij.psi.PsiDocCommentOwner;
import com.intellij.psi.PsiElement;
import com.intellij.psi.javadoc.PsiDocComment;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public class CommentParser {

    public static String parse(PsiDocCommentOwner element) {
        return Optional.ofNullable(element.getDocComment())
                .map(PsiDocComment::getDescriptionElements)
                .filter(elements -> elements.length > 0)
                .map(elements -> Arrays.stream(elements)
                        .map(PsiElement::getText)
                        .map(line -> line.replaceAll("^\\s*\\*+\\s*", ""))
                        .map(String::trim)
                        .filter(line -> !line.isEmpty())
                        .collect(Collectors.joining(" "))
                )
                .map(text -> text.replaceAll("[\\t\\n\\r]+", " "))
                .map(text -> text.replaceAll("\\s{2,}", " ").trim()).orElse("");
    }

}
