package io.github.luons.idea.parser.func;

import com.intellij.psi.PsiType;
import io.github.luons.idea.parser.entity.EntityField;

import java.util.List;
import java.util.Set;

public interface TypeProcessor {

    /**
     * 数据类型处理器
     *
     * @param psiType          psiType
     * @param processedClasses processedClasses
     * @param result           result
     * @return boolean
     */
    boolean handle(PsiType psiType, Set<String> processedClasses, List<EntityField> result);
}