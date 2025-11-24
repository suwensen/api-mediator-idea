package io.github.luons.idea.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.parser.entity.EntityField;
import io.github.luons.idea.parser.entity.ParamInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class PostmanGenerator {

    private static final String BASE_URL = "{{baseUrl}}";

    /**
     * 生成 Postman Collection JSON
     *
     * @param projectName 项目名称
     * @param data        接口信息
     * @param envHost     环境地址
     * @return Postman JSON 字符串
     */
    public String generate(String projectName, ApiDetailData data, String envHost) {
        String apiName = StringUtils.isNotBlank(projectName) ? projectName : data.getMethodName();
        return generate(apiName, data.getHttpMethod(), envHost, data.getUrl(), data.isRequestBody(), data.getParams());
    }

    /**
     * 批量生成 Postman Collection JSON（多个接口）
     *
     * @param projectName 项目名称
     * @param apiList     接口数据列表
     * @param envHost     环境地址
     * @return Postman Collection JSON 字符串
     */
    public String generate(String projectName, List<ApiDetailData> apiList, String envHost) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (ApiDetailData data : apiList) {
            String apiName = StringUtils.isNotBlank(projectName) ? data.getMethodName() : projectName;
            items.add(buildItem(apiName, data.getHttpMethod(), envHost, data.getUrl(), data.isRequestBody(), data.getParams()));
        }
        JsonObject collection = buildCollection(projectName, items);
        return new Gson().toJson(collection);
    }


    /**
     * 生成 Postman Collection JSON
     *
     * @param apiName 接口名称（如 "创建用户"）
     * @param method  请求方法（GET/POST/PUT/DELETE）
     * @param apiPath 接口路径（如 "/users/{id}"）
     * @param params  参数列表
     * @return Postman JSON 字符串
     */
    public String generate(String apiName, String method, String envHost, String apiPath, boolean isRequestBody, List<ParamInfo> params) {
        Map<String, Object> item = buildItem(apiName, method, envHost, apiPath, isRequestBody, params);
        JsonObject collection = buildCollection(apiName, Collections.singletonList(item));
        return new Gson().toJson(collection);
    }

    /**
     * 构建 Postman Collection JsonObject
     */
    private JsonObject buildCollection(String name, List<Map<String, Object>> items) {
        JsonObject collection = new JsonObject();
        JsonObject info = new JsonObject();
        info.addProperty("name", name);
        info.addProperty("schema", "https://schema.getpostman.com/json/collection/v2.1.0/collection.json");
        collection.add("info", info);
        collection.add("item", new Gson().toJsonTree(items));
        return collection;
    }

    /**
     * 构建单个 Postman item（抽象方法，便于批量生成）
     */
    private Map<String, Object> buildItem(String apiName, String method, String envHost, String apiPath, boolean isRequestBody, List<ParamInfo> params) {
        // 构建 URL 结构
        envHost = StringUtils.isBlank(envHost) ? "http://localhost:8080" : envHost;
        JsonObject url = buildUrl(envHost, apiPath, params);
        String requestJson = buildRequestBody(params);
        Map<String, Object> request = new HashMap<>();
        request.put("method", method.toUpperCase());
        request.put("url", url);
        if (isRequestBody) {
            Map<String, Object> body = new HashMap<>();
            body.put("mode", "raw");
            body.put("raw", requestJson);
            // 用于语言类型标记
            JsonObject language = new JsonObject();
            language.addProperty("language", "json");
            Map<String, Object> raw = new HashMap<>();
            raw.put("raw", language);

            body.put("options", raw);
            request.put("body", body);
        }
        Map<String, Object> item = new HashMap<>();
        item.put("name", apiName);
        item.put("request", request);
        return item;
    }

    /**
     * 构建 URL（含路径参数和查询参数）
     */
    private JsonObject buildUrl(String envHost, String apiPath, List<ParamInfo> params) {
        // 处理路径参数（如 /users/{id} → /users/{{id}}）
        String rawPath = apiPath.replaceAll("\\{(.+?)}", "{{$1}}");
        //String fullUrl = BASE_URL + rawPath;
        String fullUrl = envHost + rawPath;

        // 解析路径参数和查询参数
        List<String> pathVariables = Arrays.stream(apiPath.split("/"))
                .filter(seg -> seg.startsWith("{") && seg.endsWith("}"))
                .map(seg -> seg.substring(1, seg.length() - 1)).toList();

        List<ParamInfo> queryParams = params.stream()
                .filter(p -> !p.isRequestBody() && !pathVariables.contains(p.getName())).toList();

        // 构建 URL JSON
        JsonObject urlJson = new JsonObject();
        urlJson.addProperty("raw", fullUrl);
        //urlJson.add("host", new Gson().toJsonTree(Arrays.asList(BASE_URL.split("/"))));
        urlJson.add("host", new Gson().toJsonTree(Arrays.asList(envHost)));
        urlJson.add("path", new Gson().toJsonTree(Arrays.asList(rawPath.split("/"))));

        // 添加查询参数
        if (!queryParams.isEmpty()) {
            List<Map<String, String>> query = queryParams.stream()
                    .map(p -> {
                        Map<String, String> param = new HashMap<>();
                        param.put("key", p.getName());
                        param.put("value", p.getValue() != null ? p.getValue().toString() : "");
                        return param;
                    })
                    .collect(Collectors.toList());
            urlJson.add("query", new Gson().toJsonTree(query));
        }

        return urlJson;
    }

    /**
     * 构建请求体（支持嵌套结构）
     */
    private String buildRequestBody(List<ParamInfo> params) {
        if (params == null || params.isEmpty()) {
            return "{}";
        }
        // TODO 暂时支持 1种结构体参数，多种结构体需要合并在一起
        for (ParamInfo paramInfo : params) {
            if (paramInfo.isRequestBody()) {
                List<EntityField> entityFields = paramInfo.getEntityFields();
                if (Objects.isNull(entityFields) || entityFields.isEmpty()) {
                    return paramInfo.getValue().toString();
                }
                return MediatorConstant.ARRAY.equals(paramInfo.getType()) ?
                        JacksonUtils.toJson(Collections.singletonList(MediatorUtils.entity2Map(entityFields.get(0))))
                        : JacksonUtils.toJson(MediatorUtils.entity2Map(entityFields.get(0)));
            }
        }
        return "{}";
    }

}
