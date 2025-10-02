package com.regulator.license.web;

import com.lowagie.text.DocumentException;
import com.regulator.license.service.ReportingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Download reports in various formats")
@SecurityRequirement(name = "bearer-jwt")
public class ReportController {

    private final ReportingService reportingService;

    @GetMapping("/{format}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Download report in specified format (pdf, docx, csv, xlsx)")
    public ResponseEntity<byte[]> downloadReport(@PathVariable String format) throws IOException, DocumentException {
        byte[] data;
        String filename;
        MediaType mediaType;

        switch (format.toLowerCase()) {
            case "pdf":
                data = reportingService.generatePdfReport();
                filename = "licenses_report.pdf";
                mediaType = MediaType.APPLICATION_PDF;
                break;
            case "docx":
                data = reportingService.generateDocxReport();
                filename = "licenses_report.docx";
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
                break;
            case "csv":
                data = reportingService.generateCsvReport();
                filename = "licenses_report.csv";
                mediaType = MediaType.parseMediaType("text/csv");
                break;
            case "xlsx":
                data = reportingService.generateXlsxReport();
                filename = "licenses_report.xlsx";
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
                break;
            default:
                return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .body(data);
    }
}
