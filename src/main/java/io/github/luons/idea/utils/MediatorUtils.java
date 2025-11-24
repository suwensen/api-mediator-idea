package io.github.luons.idea.utils;

import com.intellij.psi.*;
import com.intellij.psi.javadoc.PsiDocComment;
import com.intellij.psi.javadoc.PsiDocTag;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.EntityField;
import io.github.luons.idea.parser.entity.ParamInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 工具类
 *
 * @author luons
 */
public class MediatorUtils {

    private static final Pattern PATTERN = Pattern.compile("@param\\s+(\\S+)\\s*(.*)");

    private static final Set<String> NUMERIC_TYPES = new HashSet<>(Arrays.asList(
            "byte", "short", "int", "long", "float", "double", "BigInteger", "BigDecimal"));

    /**
     * 判断是否为 Spring 接口方法
     *
     * @param element element
     * @return boolean
     */
    public static boolean isSpringAnnotatedMethod(PsiElement element) {
        return Objects.nonNull(parseRequestAnnotated(element));
    }

    /**
     * 解析获取HTTP方法名
     *
     * @param element element
     * @return String
     */
    public static String parseHttpMethod(PsiElement element) {
        PsiAnnotation annotation = parseRequestAnnotated(element);
        String qualifiedName = annotation.getQualifiedName();
        if (StringUtils.isBlank(qualifiedName)) {
            return null;
        }
        if (qualifiedName.contains("GetMapping")) {
            return "GET";
        } else if (qualifiedName.contains("PostMapping")) {
            return "POST";
        } else if (qualifiedName.contains("PutMapping")) {
            return "PUT";
        } else if (qualifiedName.contains("DeleteMapping")) {
            return "DELETE";
        } else if (qualifiedName.contains("PatchMapping")) {
            return "DELETE";
        } else if (qualifiedName.contains("RequestMapping")) {
            PsiAnnotationMemberValue methodAttr = annotation.findAttributeValue("method");
            if (methodAttr instanceof PsiArrayInitializerMemberValue) {
                PsiAnnotationMemberValue[] values = ((PsiArrayInitializerMemberValue) methodAttr).getInitializers();
                return values.length > 0 ? values[0].getText() : "GET";
            }
            return methodAttr != null ? methodAttr.getText() : "GET";
        }
        return "UNKNOWN";
    }

    /**
     * 解析方法注释中的@param参数说明
     *
     * @param method 目标方法
     * @return 参数名与描述的映射表
     */
    public static Map<String, String> parseMethodComments(PsiMethod method) {
        Map<String, String> paramComments = new LinkedHashMap<>();
        PsiDocComment docComment = method.getDocComment();

        if (docComment != null) {
            Arrays.stream(docComment.getTags())
                    .filter(tag -> "param".equals(tag.getName()))
                    .forEach(tag -> processParamTag(tag, paramComments));
        }
        return paramComments;
    }

    /**
     * 处理单个@param标签
     */
    private static void processParamTag(PsiDocTag tag, Map<String, String> paramComments) {
        // 获取标签值文本（如 "@param demoUniqId demoUniqId"）
        String tagText = tag.getText().trim();
        // 解析参数名和描述
        Matcher matcher = PATTERN.matcher(tagText);
        if (matcher.find()) {
            String paramName = matcher.group(1);
            String comment = matcher.group(2).trim();
            // 清理多行注释中的星号和换行
            comment = Arrays.stream(comment.split("\\n"))
                    .map(line -> line.replaceAll("^\\s*\\*", "").trim())
                    .collect(Collectors.joining(" "));
            if (StringUtils.isNotBlank(comment)) {
                paramComments.put(paramName, comment);
            }
        }
    }

    public static Map<String, Object> entity2Map(EntityField entityField) {
        if (Objects.isNull(entityField) || Objects.isNull(entityField.getNestedFields()) || entityField.getNestedFields().isEmpty()) {
            return new HashMap<>();
        }
        // 这是Map类型
        if (MediatorConstant.OBJECT.equals(entityField.getType())) {
            Map<String, Object> map = new HashMap<>();
            for (EntityField e : entityField.getNestedFields()) {
                if (StringUtils.isNotBlank(e.getType()) && Objects.nonNull(e.getNestedFields())) {
                    map.put(e.getName(), entity2Map(e.getNestedFields().get(0)));
                } else {
                    map.put(e.getName(), MediatorUtils.isNumericType(e.getType()) ? 0 : e.getComment());
                }
            }
            return map;
        }
        // 否则为数组类型
        EntityField entityField2 = entityField.getNestedFields().get(0);
        return entity2Map(entityField2);
    }

    public static PsiAnnotation parseRequestAnnotated(PsiElement element) {
        if (!(element instanceof PsiIdentifier)) {
            return null;
        }
        PsiElement parent = element.getParent();
        if (!(parent instanceof PsiMethod)) {
            return null;
        }
        PsiMethod method = (PsiMethod) parent;
        return MediatorConstant.REQUEST_ANNOTATIONS.stream()
                .filter(anno -> method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + anno))
                .findFirst().map(anno -> method.getAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + anno))
                .orElse(null);

    }

    public static void parseParamAnnotations(PsiParameter param, ParamInfo paramInfo) {
        paramInfo.setRequired(true);
        for (PsiAnnotation anno : param.getAnnotations()) {
            String annoType = anno.getQualifiedName();
            if (StringUtils.isBlank(annoType)) {
                continue;
            }
            // need revert paramInfo name
            PsiAnnotationMemberValue memberValue = anno.findAttributeValue(MediatorConstant.VALUE);
            if (Objects.nonNull(memberValue)) {
                String value = memberValue.getText().replace("\"", "");
                if (StringUtils.isNotBlank(value)) {
                    paramInfo.setName(value);
                }
            }
            String requireName = "required";
            paramInfo.setRequired(!(Objects.nonNull(anno.findAttributeValue(requireName))
                    && "false".equals(anno.findAttributeValue(requireName).getText())));
        }
    }

    public static boolean isNumericType(String type) {
        return NUMERIC_TYPES.contains(type);
    }


    public static String getMappingPath(PsiMethod method) {
        if (Objects.isNull(method)) {
            return null;
        }
        PsiAnnotation[] annotations = method.getAnnotations();
        if (annotations.length == 0) {
            return null;
        }
        for (PsiAnnotation annotation : annotations) {
            if (annotation != null) {
                PsiAnnotationMemberValue value = annotation.findAttributeValue("value");
                return value != null ? value.getText().replaceAll("^\"|\"$", "") : "/";
            }
        }
        return "未找到路径";
    }

}
