package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.model.BulkImportResponse;
import com.hackerrank.challenge.security.SecurityUtils;
import com.hackerrank.challenge.service.BulkImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class ImportController {

    private final BulkImportService bulkImportService;

    @PostMapping(value = "/catalogs/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkImportResponse> importCatalogs(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(bulkImportService.importCatalogs(SecurityUtils.currentSellerId(), file));
    }

    @PostMapping(value = "/products/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkImportResponse> importProducts(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(bulkImportService.importProducts(SecurityUtils.currentSellerId(), file));
    }
}
