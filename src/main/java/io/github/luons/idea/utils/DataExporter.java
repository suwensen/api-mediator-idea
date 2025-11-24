package io.github.luons.idea.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 数据导出工具类（支持CSV/JSON格式）
 */
public class DataExporter {

    private static final DateTimeFormatter FILE_NAME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 导出数据到指定文件夹
     *
     * @param data       要导出的数据
     * @param targetFile 目标文件
     * @param format     导出格式（CSV/JSON）
     * @return 导出文件的完整路径
     * @throws IOException 文件写入异常
     */
    public static String export(Object data, File targetFile, String format) throws IOException {
        if (data == null) {
            throw new IllegalArgumentException("数据为空！");
        }
        // 生成文件名（含时间戳，避免覆盖）
        if ("JSON".equalsIgnoreCase(format)) {
            exportToJson(data, targetFile);
        } else {
            throw new UnsupportedOperationException("不支持的导出格式：" + format);
        }

        return targetFile.getAbsolutePath();
    }

    /**
     * 导出为JSON格式（通用实现，支持任意实体类）
     */
    private static <T> void exportToJson(Object json, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(json.toString());
            writer.newLine();
        }
    }
}
