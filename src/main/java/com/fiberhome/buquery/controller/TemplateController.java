package com.fiberhome.buquery.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;

/**
 * 模板控制器
 * 提供模板文件下载接口
 */
@RestController
@RequestMapping("/api/template")
public class TemplateController {

    private static final Logger logger = LoggerFactory.getLogger(TemplateController.class);

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadKeywordTemplate() {
        try {
            ClassPathResource resource = new ClassPathResource("templates/keyword.xlsx");
            InputStream inputStream = resource.getInputStream();
            byte[] data = new byte[inputStream.available()];
            inputStream.read(data);
            inputStream.close();

            String fileName = URLEncoder.encode("查询模板.xlsx", "UTF-8").replaceAll("\\+", "%20");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);
            headers.add("Access-Control-Expose-Headers", "Content-Disposition");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(data);
        } catch (IOException e) {
            logger.error("下载模板文件失败", e);
            return ResponseEntity.notFound().build();
        }
    }
}
