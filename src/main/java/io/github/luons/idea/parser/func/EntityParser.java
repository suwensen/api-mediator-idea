package io.github.luons.idea.parser.func;

import com.intellij.psi.PsiType;
import io.github.luons.idea.parser.entity.EntityField;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class EntityParser {

    /**
     * 类型处理策略接口（支持扩展）
     */
    private static final List<TypeProcessor> TYPE_PROCESSORS = Arrays.asList(
            new ArrayTypeProcessor(),
            new CollectionTypeProcessor(),
            new ObjectTypeProcessor()
    );

    public static List<EntityField> parseStructure(PsiType baseType, Set<String> processedClasses) {
        List<EntityField> fields = new ArrayList<>();
        String typeKey = baseType.getCanonicalText();
        if (processedClasses.contains(typeKey)) {
            return fields;
        }
        processedClasses.add(typeKey);
        for (TypeProcessor processor : TYPE_PROCESSORS) {
            if (processor.handle(baseType, processedClasses, fields)) {
                break;
            }
        }
        return fields;
    }
}
