package io.github.luons.idea.constant;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 常量
 *
 * @author luons
 */
public interface MediatorConstant {

    /**
     * Spring支持的请求方法-前缀
     */
    String REQUEST_ANNO_PREFIX = "org.springframework.web.bind.annotation.";
    /**
     * Spring支持的请求方法
     */
    List<String> REQUEST_ANNOTATIONS = Arrays.asList("RequestMapping", "GetMapping", "PostMapping", "PutMapping"
            , "DeleteMapping", "PatchMapping");

    /**
     * method
     */
    Set<String> METHODS = Set.of("GET", "POST", "PUT", "DELETE", "PATCH");

    /**
     * ARRAY
     */
    String ARRAY = "array";

    /**
     * OBJECT
     */
    String OBJECT = "object";

    /**
     * Header
     */
    String HEADER = "Header";

    /**
     * OBJECT
     */
    String PARAM = "Param";

    /**
     * OBJECT
     */
    String VALUE = "value";

}
