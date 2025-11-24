package io.github.luons.idea.parser.func;

import com.intellij.psi.PsiArrayType;
import com.intellij.psi.PsiType;
import io.github.luons.idea.parser.entity.EntityField;

import java.util.List;
import java.util.Set;

public class ArrayTypeProcessor implements TypeProcessor {

    @Override
    public boolean handle(PsiType psiType, Set<String> processedClasses, List<EntityField> result) {
        if (!(psiType instanceof PsiArrayType)) {
            return false;
        }
        EntityField arrayField = new EntityField();
        arrayField.setType(psiType.getPresentableText());
        PsiType componentType = ((PsiArrayType) psiType).getComponentType();
        arrayField.setNestedFields(EntityParser.parseStructure(componentType, processedClasses));
        result.add(arrayField);
        return true;
    }
}