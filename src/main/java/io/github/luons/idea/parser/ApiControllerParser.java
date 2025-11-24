package io.github.luons.idea.parser;

import com.intellij.psi.*;
import com.intellij.psi.javadoc.PsiDocComment;
import com.intellij.psi.javadoc.PsiDocTag;
import com.intellij.psi.javadoc.PsiDocToken;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.util.PsiUtil;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.parser.entity.EntityField;
import io.github.luons.idea.parser.entity.ParamInfo;
import io.github.luons.idea.parser.entity.ReturnInfo;
import io.github.luons.idea.parser.func.EntityParser;
import io.github.luons.idea.utils.MediatorUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class ApiControllerParser {

    public static ApiDetailData parseMethodInfo(PsiElement element) {

        PsiMethod method = PsiTreeUtil.getParentOfType(element, PsiMethod.class);
        if (Objects.isNull(method)) {
            return new ApiDetailData();
        }
        ApiDetailData apiDetail = new ApiDetailData();
        // 获取方法名和返回类型
        apiDetail.setMethodName(method.getName());
        apiDetail.setReturnType(method.getReturnType() != null ? method.getReturnType().getPresentableText() : "void");
        // 获取@RequestMapping 属性
        PsiAnnotation mapping = MediatorUtils.parseRequestAnnotated(element);
        if (Objects.nonNull(mapping)) {
            apiDetail.setUrl(parseAnnotationAttr(mapping, "value"));
            apiDetail.setHttpMethod(MediatorUtils.parseHttpMethod(element));
        }
        // 解析参数（包含 @RequestBody 实体）
        Set<String> processedClasses = new HashSet<>();

        apiDetail.setComment(parseMethodMainComment(method));
        List<ParamInfo> dataParamList = new ArrayList<>();
        // comment
        Map<String, String> paramCommentMap = MediatorUtils.parseMethodComments(method);
        for (PsiParameter param : method.getParameterList().getParameters()) {
            ParamInfo paramInfo = new ParamInfo();
            paramInfo.setName(param.getName());
            PsiType paramType = param.getType();

            paramInfo.setType(paramType.getPresentableText());
            paramInfo.setFullyQualifiedName(paramType.getPresentableText());
            // required
            MediatorUtils.parseParamAnnotations(param, paramInfo);
            if (paramCommentMap.containsKey(paramInfo.getName())) {
                paramInfo.setComment(paramCommentMap.get(paramInfo.getName()));
            }
            dataParamList.add(paramInfo);
            if (!(paramType instanceof PsiClassType) || Objects.isNull(((PsiClassType) paramType).resolve())) {
                continue;
            }
            // 有参数包括@RequestBody ， 有参数是实体类型
            PsiClass psiClass = ((PsiClassType) paramType).resolve();
            if (Objects.isNull(psiClass)) {
                continue;
            }
            PsiAnnotation requestBody = param.getAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "RequestBody");
            if (Objects.nonNull(requestBody) || isImplicitEntity(psiClass)) {
                paramInfo.setRequestBody(true);
                apiDetail.setRequestBody(true);
                // List<EntityField> fields = parseParamFields(paramType, paramInfo);
                parseParamFields(paramType, paramInfo);
                //List<EntityField> fields2 = parseEntityFields(paramType, psiClass, paramInfo, processedClasses);
                //System.out.println(fields2);
            }
        }
        apiDetail.setParams(dataParamList);


        // 解析返回结果（新增部分）
        PsiType returnType = method.getReturnType();
        if (Objects.isNull(returnType)) {
            return apiDetail;
        }

        //ReturnInfo returnInfo = new ReturnInfo();
        EntityField entityFields = parseReturnFields(returnType, new HashSet<>());
        if (Objects.isNull(entityFields)) {
            entityFields = new EntityField();
        }
        entityFields.setType(returnType.getPresentableText());
        //System.out.println(entityFields);
        apiDetail.setReturnInfo(entityFields);
        return apiDetail;
    }

    private static String parseAnnotationAttr(PsiAnnotation annotation, String attrName) {
        if (annotation == null) {
            return "";
        }
        // 获取注解属性值（支持 value/path 别名处理）
        PsiAnnotationMemberValue value = annotation.findAttributeValue(attrName);
        if (Objects.isNull(value) && "value".equals(attrName)) {
            value = annotation.findAttributeValue("path");
        }
        // 转换属性值为字符串，也处理数组类型属性（如 method={RequestMethod.GET}）
        if (value instanceof PsiLiteralExpression) {
            Object val = ((PsiLiteralExpression) value).getValue();
            return Objects.nonNull(val) ? val.toString() : "";
        } else if (value instanceof PsiArrayInitializerMemberValue) {
            return Arrays.stream(((PsiArrayInitializerMemberValue) value).getInitializers())
                    .map(e -> Objects.requireNonNull(((PsiLiteralExpression) e).getValue()).toString())
                    .collect(Collectors.joining(","));
        }
        return "";
    }

    private static boolean isImplicitEntity(PsiClass psiClass) {
        // 排除基础类型和常用包装类
        String qualifiedName = psiClass.getQualifiedName();
        boolean hasFields = qualifiedName != null && (
                qualifiedName.startsWith("java.lang.") ||
                        qualifiedName.startsWith("java.util.") ||
                        qualifiedName.startsWith("java.time.")
        );
        if (hasFields) {
            return false;
        }
        return psiClass.getFields().length > 0;
    }

    /**
     * 解析PsiClass获取实例字段信息
     *
     * @param paramType paramType
     * @param paramInfo paramInfo
     * @return List
     */
    private static void parseParamFields(PsiType paramType, ParamInfo paramInfo) {
        List<EntityField> fieldList = EntityParser.parseStructure(paramType, new HashSet<>());
        paramInfo.setType(fieldList.size() == 1 && MediatorConstant.ARRAY.equals(fieldList.get(0).getType())
                ? MediatorConstant.ARRAY : MediatorConstant.OBJECT);
        paramInfo.setEntityFields(fieldList);
    }

    /**
     * 结果解析
     *
     * @param returnType   returnType
     * @param processedSet processedSet
     * @return EntityField
     */
    private static EntityField parseReturnFields(PsiType returnType, Set<String> processedSet) {
        if (!(returnType instanceof PsiClassType)) {
            EntityField field = new EntityField();
            field.setName(returnType.getPresentableText());
            field.setFullyQualifiedName(returnType.getCanonicalText());
            return field;
        }
        PsiClassType classType = (PsiClassType) returnType;
        PsiClass psiClass = classType.resolve();
        if (psiClass == null) {
            return null;
        }
        // 避免循环引用（如双向关联的Entity）
        String qualifiedName = psiClass.getQualifiedName();
        //if (!processedSet.contains(qualifiedName)) {
        processedSet.add(qualifiedName);
        //}
        // 构建当前层级的EntityField
        EntityField currentField = new EntityField();
        currentField.setFullyQualifiedName(qualifiedName);
        currentField.setName(classType.getPresentableText());
        // 获取实际替换后的泛型类型
        PsiType[] typeParams = ((PsiClassType) returnType).getParameters();
        List<EntityField> nestedFields = new ArrayList<>();
        // 处理嵌套泛型（如List<Entity>中的Entity）
        for (PsiType paramType : typeParams) {
            if (paramType instanceof PsiClassType) {
                // 递归解析嵌套类型
                EntityField nestedField = parseReturnFields(paramType, new HashSet<>(processedSet));
                nestedFields.add(nestedField);
            } else {
                // 处理基本类型泛型参数（如String）
                nestedFields.add(createBasicTypeField(paramType));
            }
        }
        // 合并当前类结构的字段（如Entity的成员变量）
        //if (nestedFields.isEmpty()) {
        List<EntityField> structureFields = EntityParser.parseStructure(classType, processedSet);
        nestedFields.addAll(structureFields);
        //}
        currentField.setNestedFields(nestedFields);
        return currentField;
    }

    // 创建基本类型字段结构
    private static EntityField createBasicTypeField(PsiType type) {
        EntityField field = new EntityField();
        field.setName(type.getPresentableText());
        field.setFullyQualifiedName(type.getCanonicalText());
        return field;
    }


    /**
     * 获取接口注释
     *
     * @param method method
     * @return String
     */
    private static String parseMethodMainComment(PsiMethod method) {
        PsiDocComment docComment = method.getDocComment();
        if (docComment == null) {
            return "";
        }
        StringBuilder description = new StringBuilder();
        boolean isFirstLine = true;
        for (PsiElement element : docComment.getChildren()) {
            if (element instanceof PsiDocTag) {
                break;
            }
            if (!(element instanceof PsiDocToken) || StringUtils.isBlank(element.getText())) {
                continue;
            }
            String line = element.getText().replaceAll("/\\*\\*", "")
                    .replaceAll("^\\s*\\*+\\s*", "")
                    .replaceAll("\\s+", " ").trim();
            if (StringUtils.isNotBlank(line)) {
                if (!isFirstLine) {
                    description.append(" ");
                }
                description.append(line);
                isFirstLine = false;
            }
        }
        return description.toString();
    }

}

