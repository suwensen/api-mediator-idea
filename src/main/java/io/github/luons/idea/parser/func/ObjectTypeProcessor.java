package io.github.luons.idea.parser.func;

import com.intellij.psi.*;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.EntityField;

import java.util.*;

public class ObjectTypeProcessor implements TypeProcessor {

    @Override
    public boolean handle(PsiType type, Set<String> processedClasses, List<EntityField> result) {
        if (!(type instanceof PsiClassType)) {
            return false;
        }
        PsiClass psiClass = ((PsiClassType) type).resolve();
        if (psiClass == null) {
            return true;
        }

        EntityField entityField = new EntityField();
        entityField.setFullyQualifiedName(psiClass.getQualifiedName());
        List<EntityField> fieldList = new ArrayList<>();
        for (PsiField field : psiClass.getAllFields()) {
            EntityField fieldInfo = buildFieldInfo(field, processedClasses);
            fieldList.add(fieldInfo);
        }
        entityField.setType(MediatorConstant.OBJECT);
        if (Objects.nonNull(entityField.getNestedFields())) {
            entityField.getNestedFields().addAll(fieldList);
        } else {
            entityField.setNestedFields(fieldList);
        }
        result.add(entityField);
        return true;
    }

    private EntityField buildFieldInfo(PsiField field, Set<String> processedClasses) {
        EntityField fieldInfo = new EntityField();
        fieldInfo.setName(field.getName());
        fieldInfo.setType(field.getType().getPresentableText());
        fieldInfo.setComment(CommentParser.parse(field));
        // 递归处理嵌套类型
        if (!isCustomEntity(field.getType())) {
            return fieldInfo;
        }
        PsiClassType resultType = (PsiClassType) field.getType();
        PsiClass resultClass = resultType.resolve();
        if (Objects.isNull(resultClass)) {
            return fieldInfo;
        }
        PsiSubstitutor psiSubstitutor = resultType.resolveGenerics().getSubstitutor();
        Arrays.stream(resultClass.getTypeParameters())
                .filter(parameter -> Objects.nonNull(psiSubstitutor.substitute(parameter)))
                .map(parameter -> EntityParser.parseStructure(psiSubstitutor.substitute(parameter), processedClasses))
                .forEach(fieldInfo::setNestedFields);
        return fieldInfo;
    }

    private static boolean isCustomEntity(PsiType type) {
        return type instanceof PsiClassType && !type.getCanonicalText().startsWith("java.");
    }

}
