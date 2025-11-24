package io.github.luons.idea.utils;

import okhttp3.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/**
 * HTTP
 *
 * @author luons
 */
public class OkHttpUtils {

    private static final MediaType MEDIA_TYPE = MediaType.parse("application/json;charset=utf-8");

    /**
     * 组装URL
     *
     * @param url      url
     * @param paramMap paramMap
     * @return String
     */
    public static String assemblyUrl(String url, Map<String, Object> paramMap) {
        StringBuilder urlBuilder = new StringBuilder(url);
        if (paramMap != null && !paramMap.isEmpty()) {
            urlBuilder.append("?");
            for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                urlBuilder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue().toString(), StandardCharsets.UTF_8))
                        .append("&");
            }
            urlBuilder.deleteCharAt(urlBuilder.length() - 1);
        }
        return urlBuilder.toString();
    }

    /**
     * @param headerMap
     * @return Headers
     */
    public static Headers convertMapToHeaders(Map<String, Object> headerMap) {
        Headers.Builder headersBuilder = new Headers.Builder();
        if (headerMap != null && headerMap.size() > 0) {
            for (Map.Entry<String, Object> entry : headerMap.entrySet()) {
                headersBuilder.add(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        return headersBuilder.build();
    }

    /**
     * http Get 请求
     *
     * @param url      url
     * @param paramMap paramMap
     * @return String
     * @throws IOException io
     */
    public static String get(String url, Map<String, Object> paramMap, Headers headers) throws IOException {
        return get(assemblyUrl(url, paramMap), headers);
    }

    /**
     * http Get 请求
     *
     * @param url url
     * @return String
     * @throws IOException io
     */
    public static String get(String url, Headers headers) throws IOException {
        OkHttpClient httpClient = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .headers(headers == null ? new Headers.Builder().build() : headers)
                .build();
        Response response = httpClient.newCall(request).execute();
        if (Objects.isNull(response.body())) {
            return null;
        }
        return Objects.requireNonNull(response.body()).string();
    }

    public static String postForm(String url, Map<String, Object> paramMap) throws IOException {
        return postForm(url, paramMap, null);
    }

    /**
     * http PostForm
     *
     * @param url      url
     * @param paramMap 参数
     * @return String
     * @throws IOException io
     */
    public static String postForm(String url, Map<String, Object> paramMap, Headers headers) throws IOException {
        FormBody.Builder formBodyBuilder = new FormBody.Builder();
        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
            formBodyBuilder.add(entry.getKey(), entry.getValue().toString());
        }
        FormBody formBody = formBodyBuilder.build();
        Request request = new Request
                .Builder()
                .headers(headers == null ? new Headers.Builder().build() : headers)
                .post(formBody)
                .url(url)
                .build();
        Response response = new OkHttpClient().newCall(request).execute();
        if (Objects.isNull(response.body())) {
            return "";
        }
        return Objects.requireNonNull(response.body()).string();
    }

    /**
     * http postJson
     *
     * @param json json
     * @return String
     * @throws IOException io
     */
    public static String postJson(String url, String json, Headers headers) throws IOException {
        OkHttpClient httpClient = new OkHttpClient();
        RequestBody requestBody = RequestBody.create(json, MEDIA_TYPE);
        Request request = new Request.Builder()
                .url(url)
                .headers(Objects.isNull(headers) ? new Headers.Builder().build() : headers)
                .post(requestBody)
                .build();
        Response response = httpClient.newCall(request).execute();
        if (Objects.isNull(response.body())) {
            return "";
        }
        return Objects.requireNonNull(response.body()).string();
    }

    /**
     * http doDelete
     *
     * @param url      url
     * @param paramMap 参数
     * @return headers Header
     * @throws IOException io
     */
    public static String doDelete(String url, Map<String, Object> paramMap, Headers headers) throws IOException {
        OkHttpClient dOkHttpClient = new OkHttpClient();
        FormBody.Builder formBodyBuilder = new FormBody.Builder();
        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
            formBodyBuilder.add(entry.getKey(), entry.getValue().toString());
        }
        FormBody formBody = formBodyBuilder.build();
        Request request = new Request.Builder()
                .url(url)
                .headers(headers == null ? new Headers.Builder().build() : headers)
                .delete(formBody)
                .build();
        Response response = dOkHttpClient.newCall(request).execute();
        if (Objects.isNull(response.body())) {
            return null;
        }
        return Objects.requireNonNull(response.body()).string();
    }

}
