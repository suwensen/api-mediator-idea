package io.github.luons.idea.parser.func;

import com.intellij.psi.PsiType;
import com.intellij.psi.impl.source.PsiClassReferenceType;
import com.intellij.psi.util.PsiUtil;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.EntityField;

import java.util.List;
import java.util.Set;

public class CollectionTypeProcessor implements TypeProcessor {

    /**
     * 常见集合类型
     */
    private static final Set<String> COLLECTION_TYPES = Set.of(
            "java.util.Collection",
            "java.util.List",
            "java.util.Set"
    );

    @Override
    public boolean handle(PsiType type, Set<String> processedClasses, List<EntityField> result) {
        PsiType elementType = PsiUtil.extractIterableTypeParameter(type, false);
        if (elementType == null) {
            return false;
        }
        EntityField collectionField = new EntityField();
        COLLECTION_TYPES.stream().filter(s -> s.contains(((PsiClassReferenceType) type).getName()))
                .map(s -> MediatorConstant.ARRAY).forEach(collectionField::setType);
        collectionField.setFullyQualifiedName(type.getPresentableText());
        collectionField.setNestedFields(EntityParser.parseStructure(elementType, processedClasses));
        result.add(collectionField);
        return true;
    }
}
