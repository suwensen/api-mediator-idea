package io.github.luons.idea.parser.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParamInfo {

    /**
     * 字段名
     */
    private String name;

    /**
     * 字段只是类型名
     */
    private String type;

    /**
     * 字段类型值
     */
    private Object value;

    /**
     * 字段全类型
     */
    private String fullyQualifiedName;

    /**
     * 是否为请求结构体
     */
    private boolean required;

    /**
     * 是否为请求结构体
     */
    private boolean requestBody;

    /**
     * 字段类型
     */
    private String comment;

    /**
     * 字段子类型列表
     */
    private List<EntityField> entityFields;

}
