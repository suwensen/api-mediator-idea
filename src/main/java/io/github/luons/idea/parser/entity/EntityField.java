package io.github.luons.idea.parser.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntityField {

    /**
     * 字段名
     */
    private String name;

    /**
     * 字段值
     */
    private Object value;

    /**
     * 字段类型
     */
    private String type;

    /**
     * 字段类型
     */
    private String comment;

    /**
     * 全方法名（如 "java.util.List"）
     */
    private String fullyQualifiedName;

    /**
     * 字段子类型列表
     */
    private List<EntityField> nestedFields;

}
