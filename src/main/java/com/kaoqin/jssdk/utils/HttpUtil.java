package com.kaoqin.jssdk.utils;

/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-17 11:50
 */
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 通用HTTP请求工具类
 */
public class HttpUtil {

    /**
     * 发送GET请求
     * @param url 请求地址
     * @param headers 请求头
     * @return 响应内容
     */
    public static String doGet(String url, Map<String, String> headers) {
        return doRequest(url, "GET", headers, null, null);
    }

    /**
     * 发送GET请求
     * @param url 请求地址
     * @param params 请求参数
     * @param headers 请求头
     * @return 响应内容
     */
    public static String doGet(String url, Map<String, String> params, Map<String, String> headers) {
        return doRequest(buildUrlWithParams(url, params), "GET", headers, null, null);
    }

    /**
     * 发送POST请求 - JSON格式
     * @param url 请求地址
     * @param jsonBody JSON请求体
     * @param headers 请求头
     * @return 响应内容
     */
    public static String doPostJson(String url, String jsonBody, Map<String, String> headers) {
        if (headers != null) {
            headers.put("Content-Type", "application/json;charset=UTF-8");
        }
        return doRequest(url, "POST", headers, jsonBody, null);
    }

    /**
     * 发送POST请求 - 表单格式
     * @param url 请求地址
     * @param formData 表单数据
     * @param headers 请求头
     * @return 响应内容
     */
    public static String doPostForm(String url, Map<String, String> formData, Map<String, String> headers) {
        if (headers != null) {
            headers.put("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        return doRequest(url, "POST", headers, buildFormData(formData), null);
    }

    /**
     * 发送POST请求 - 文件上传
     * @param url 请求地址
     * @param formData 表单数据
     * @param fileParam 文件参数名
     * @param file 要上传的文件
     * @param headers 请求头
     * @return 响应内容
     */
    public static String doPostFile(String url, Map<String, String> formData,
                                    String fileParam, File file, Map<String, String> headers) {
        return doRequest(url, "POST", headers, null, new FileUploadData(formData, fileParam, file));
    }

    /**
     * 通用请求方法
     */
    private static String doRequest(String url, String method, Map<String, String> headers,
                                    String body, FileUploadData fileData) {
        HttpURLConnection connection = null;
        try {
            // 创建连接
            URL urlObj = new URL(url);
            connection = (HttpURLConnection) urlObj.openConnection();

            // 设置基本参数
            connection.setRequestMethod(method);
            connection.setConnectTimeout(10000); // 10秒连接超时
            connection.setReadTimeout(30000);    // 30秒读取超时
            connection.setDoInput(true);

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    connection.setRequestProperty(header.getKey(), header.getValue());
                }
            }

            // 处理文件上传
            if (fileData != null) {
                return handleFileUpload(connection, fileData);
            }

            // 处理普通请求体
            if (body != null && !body.isEmpty()) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream();
                     BufferedWriter writer = new BufferedWriter(
                             new OutputStreamWriter(os, StandardCharsets.UTF_8))) {
                    writer.write(body);
                    writer.flush();
                }
            }

            // 获取响应
            return handleResponse(connection);

        } catch (Exception e) {
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 处理文件上传
     */
    private static String handleFileUpload(HttpURLConnection connection, FileUploadData fileData)
            throws IOException {
        String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        connection.setDoOutput(true);

        try (OutputStream outputStream = connection.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8), true)) {

            // 写入表单数据
            if (fileData.formData != null) {
                for (Map.Entry<String, String> entry : fileData.formData.entrySet()) {
                    writer.append("--").append(boundary).append("\r\n");
                    writer.append("Content-Disposition: form-data; name=\"").append(entry.getKey()).append("\"\r\n\r\n");
                    writer.append(entry.getValue()).append("\r\n");
                }
            }

            // 写入文件
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"").append(fileData.fileParam)
                    .append("\"; filename=\"").append(fileData.file.getName()).append("\"\r\n");
            writer.append("Content-Type: ").append(HttpURLConnection.guessContentTypeFromName(fileData.file.getName()))
                    .append("\r\n\r\n");
            writer.flush();

            try (FileInputStream fileInputStream = new FileInputStream(fileData.file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }

            writer.append("\r\n");
            writer.append("--").append(boundary).append("--\r\n");
        }

        return handleResponse(connection);
    }

    /**
     * 处理响应
     */
    private static String handleResponse(HttpURLConnection connection) throws IOException {
        int responseCode = connection.getResponseCode();
        InputStream inputStream;
        if (responseCode >= 200 && responseCode < 300) {
            inputStream = connection.getInputStream();
        } else {
            inputStream = connection.getErrorStream();
        }

        if (inputStream == null) {
            throw new RuntimeException("HTTP请求失败，响应码: " + responseCode);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            if (responseCode >= 400) {
                throw new RuntimeException("HTTP请求失败，响应码: " + responseCode +
                        "，响应内容: " + response.toString());
            }

            return response.toString();
        }
    }

    /**
     * 构建带参数的URL
     */
    private static String buildUrlWithParams(String url, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return url;
        }

        StringBuilder urlBuilder = new StringBuilder(url);
        if (!url.contains("?")) {
            urlBuilder.append("?");
        } else if (!url.endsWith("?")) {
            urlBuilder.append("&");
        }

        boolean first = true;
        for (Map.Entry<String, String> param : params.entrySet()) {
            if (!first) {
                urlBuilder.append("&");
            }
            try {
                urlBuilder.append(param.getKey())
                        .append("=")
                        .append(java.net.URLEncoder.encode(param.getValue(), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            first = false;
        }

        return urlBuilder.toString();
    }

    /**
     * 构建表单数据
     */
    private static String buildFormData(Map<String, String> formData) {
        if (formData == null || formData.isEmpty()) {
            return "";
        }

        StringBuilder formBody = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : formData.entrySet()) {
            if (!first) {
                formBody.append("&");
            }
            try {
                formBody.append(entry.getKey())
                        .append("=")
                        .append(java.net.URLEncoder.encode(entry.getValue(), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            first = false;
        }
        return formBody.toString();
    }

    /**
     * 文件上传数据封装类
     */
    private static class FileUploadData {
        Map<String, String> formData;
        String fileParam;
        File file;

        FileUploadData(Map<String, String> formData, String fileParam, File file) {
            this.formData = formData;
            this.fileParam = fileParam;
            this.file = file;
        }
    }
}
