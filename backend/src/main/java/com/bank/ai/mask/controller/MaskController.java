package com.bank.ai.mask.controller;

import com.bank.ai.mask.dto.R;
import com.bank.ai.mask.dto.TextMaskRequest;
import com.bank.ai.mask.service.MaskService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/mask")
public class MaskController {

    private final MaskService maskService;

    public MaskController(MaskService maskService) {
        this.maskService = maskService;
    }

    @PostMapping("/text")
    public R<String> maskText(@RequestBody TextMaskRequest request, HttpServletRequest httpRequest) {
        String result = maskService.maskText(request.getText(), request.getStrategy(), httpRequest);
        return R.ok(result);
    }

    @PostMapping("/file")
    public ResponseEntity<byte[]> maskFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "strategy", required = false) String strategy,
            HttpServletRequest httpRequest) throws IOException {
        byte[] result = maskService.maskFile(file, strategy, httpRequest);
        String originalName = file.getOriginalFilename();
        String downloadName = "masked_" + originalName;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment;filename=" + URLEncoder.encode(downloadName, StandardCharsets.UTF_8.name()))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(result);
    }
}
