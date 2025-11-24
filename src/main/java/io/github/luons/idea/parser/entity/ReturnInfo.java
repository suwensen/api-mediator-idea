package io.github.luons.idea.parser.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReturnInfo {

    /**
     * 字段名
     */
    private String name;

    /**
     * 字段类型
     */
    private String type;

    /**
     * 泛型结构
     */
    private GenericType genericType;

    /**
     * 字段子类型列表
     */
    private List<EntityField> fields;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GenericType {

        /**
         * 类型
         */
        private String rawType;

        /**
         * 子类型列表
         */
        private List<GenericType> subTypes = new ArrayList<>();

    }
}
