package com.regulator.license.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.regulator.license.domain.License;
import com.regulator.license.repository.LicenseRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportingService {

    private final LicenseRepository licenseRepository;

    public byte[] generatePdfReport() throws DocumentException, IOException {
        List<License> licenses = licenseRepository.findAll();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, baos);

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph title = new Paragraph("License Management Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph("\n"));

        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);

        addTableHeader(table, "ID", "Company", "Type", "Issue Date", "GPS", "Email",
                      "App Fee", "License Fee", "Validity", "Years to Expiry");

        for (License license : licenses) {
            addTableCell(table, license.getId().toString());
            addTableCell(table, license.getCompanyName());
            addTableCell(table, license.getClass().getSimpleName());
            addTableCell(table, license.getIssueDate().toString());
            addTableCell(table, license.getGpsCoordinates());
            addTableCell(table, license.getEmail());
            addTableCell(table, "$" + license.getApplicationFee());
            addTableCell(table, "$" + license.getLicenseFee());
            addTableCell(table, license.getValidityPeriodYears() + " years");
            addTableCell(table, license.yearsBeforeExpiry() + " years");
        }

        document.add(table);
        document.close();

        return baos.toByteArray();
    }

    public byte[] generateDocxReport() throws IOException {
        List<License> licenses = licenseRepository.findAll();

        XWPFDocument document = new XWPFDocument();

        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        org.apache.poi.xwpf.usermodel.XWPFRun titleRun = title.createRun();
        titleRun.setText("License Management Report");
        titleRun.setBold(true);
        titleRun.setFontSize(16);

        document.createParagraph();

        XWPFTable table = document.createTable();

        XWPFTableRow headerRow = table.getRow(0);
        headerRow.getCell(0).setText("ID");
        headerRow.addNewTableCell().setText("Company");
        headerRow.addNewTableCell().setText("Type");
        headerRow.addNewTableCell().setText("Issue Date");
        headerRow.addNewTableCell().setText("GPS");
        headerRow.addNewTableCell().setText("Email");
        headerRow.addNewTableCell().setText("App Fee");
        headerRow.addNewTableCell().setText("License Fee");
        headerRow.addNewTableCell().setText("Validity");
        headerRow.addNewTableCell().setText("Years to Expiry");

        for (License license : licenses) {
            XWPFTableRow row = table.createRow();
            row.getCell(0).setText(license.getId().toString());
            row.getCell(1).setText(license.getCompanyName());
            row.getCell(2).setText(license.getClass().getSimpleName());
            row.getCell(3).setText(license.getIssueDate().toString());
            row.getCell(4).setText(license.getGpsCoordinates());
            row.getCell(5).setText(license.getEmail());
            row.getCell(6).setText("$" + license.getApplicationFee());
            row.getCell(7).setText("$" + license.getLicenseFee());
            row.getCell(8).setText(license.getValidityPeriodYears() + " years");
            row.getCell(9).setText(license.yearsBeforeExpiry() + " years");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        document.write(baos);
        document.close();

        return baos.toByteArray();
    }

    public byte[] generateCsvReport() throws IOException {
        List<License> licenses = licenseRepository.findAll();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CSVPrinter csvPrinter = new CSVPrinter(
                new OutputStreamWriter(baos, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.withHeader("ID", "Company", "Type", "Issue Date", "GPS", "Email",
                        "Application Fee", "License Fee", "Validity Years", "Years to Expiry")
        );

        for (License license : licenses) {
            csvPrinter.printRecord(
                    license.getId(),
                    license.getCompanyName(),
                    license.getClass().getSimpleName(),
                    license.getIssueDate(),
                    license.getGpsCoordinates(),
                    license.getEmail(),
                    license.getApplicationFee(),
                    license.getLicenseFee(),
                    license.getValidityPeriodYears(),
                    license.yearsBeforeExpiry()
            );
        }

        csvPrinter.flush();
        csvPrinter.close();

        return baos.toByteArray();
    }

    public byte[] generateXlsxReport() throws IOException {
        List<License> licenses = licenseRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Licenses");

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Company", "Type", "Issue Date", "GPS", "Email",
                "Application Fee", "License Fee", "Validity Years", "Years to Expiry"};

        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        for (License license : licenses) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(license.getId());
            row.createCell(1).setCellValue(license.getCompanyName());
            row.createCell(2).setCellValue(license.getClass().getSimpleName());
            row.createCell(3).setCellValue(license.getIssueDate().toString());
            row.createCell(4).setCellValue(license.getGpsCoordinates());
            row.createCell(5).setCellValue(license.getEmail());
            row.createCell(6).setCellValue("$" + license.getApplicationFee());
            row.createCell(7).setCellValue("$" + license.getLicenseFee());
            row.createCell(8).setCellValue(license.getValidityPeriodYears() + " years");
            row.createCell(9).setCellValue(license.yearsBeforeExpiry() + " years");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();

        return baos.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(new java.awt.Color(200, 200, 200));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }

    private void addTableCell(PdfPTable table, String text) {
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
        PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
        table.addCell(cell);
    }
}
