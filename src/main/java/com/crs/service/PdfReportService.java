package com.crs.service;

import com.crs.exception.CrsException;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Renders an {@link com.crs.service.ReportService.AcademicReport} to PDF using
 * OpenPDF (LGPL fork of iText 4 — preserves the assignment's iText-style API
 * without the AGPL strings attached to modern iText 7+).
 *
 * <p>Output is a clean, transcript-style page with a heading, student details,
 * a courses table, and the cumulative GPA at the bottom.
 */
public class PdfReportService {

    private static final Font TITLE_FONT  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
    private static final Font BOLD_FONT   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font FOOTER_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

    private static final Color HEADER_BG = new Color(0x0B, 0x2A, 0x4A);

    public Path render(ReportService.AcademicReport report, Path outputDirectory) {
        try {
            Files.createDirectories(outputDirectory);
            Path out = outputDirectory.resolve(
                    "report_%s_sem%d.pdf".formatted(report.student().studentId(), report.semester()));
            try (OutputStream os = Files.newOutputStream(out)) {
                writeTo(report, os);
            }
            return out;
        } catch (IOException e) {
            throw new CrsException("Failed to write PDF report", e);
        }
    }

    /** Render to any output stream — handy for tests that don't want to touch disk. */
    public void writeTo(ReportService.AcademicReport report, OutputStream output) {
        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        try {
            PdfWriter.getInstance(doc, output);
            doc.open();

            doc.add(centred("Academic Performance Report", TITLE_FONT));
            doc.add(spacer(8));

            doc.add(labelled("Student Name", report.student().fullName()));
            doc.add(labelled("Student ID",   report.student().studentId()));
            doc.add(labelled("Programme",    report.student().programme()));
            doc.add(labelled("Semester",     "Semester " + report.semester()));
            doc.add(spacer(10));

            doc.add(coursesTable(report));
            doc.add(spacer(10));

            Paragraph cgpa = new Paragraph(
                    "Cumulative GPA (CGPA): %.2f".formatted(report.cgpa()), BOLD_FONT);
            cgpa.setAlignment(Element.ALIGN_RIGHT);
            doc.add(cgpa);

            Paragraph footer = new Paragraph(
                    "Generated " + LocalDate.now() + " — Course Recovery System",
                    FOOTER_FONT);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            doc.add(footer);
        } finally {
            doc.close();
        }
    }

    // ── helpers ──────────────────────────────────────────────────────

    private static Paragraph centred(String text, Font font) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        return p;
    }

    private static Paragraph labelled(String label, String value) {
        Paragraph p = new Paragraph();
        p.add(new Phrase(label + ": ", BOLD_FONT));
        p.add(new Phrase(value, NORMAL_FONT));
        return p;
    }

    private static Paragraph spacer(float height) {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(height);
        return p;
    }

    private static PdfPTable coursesTable(ReportService.AcademicReport report) {
        PdfPTable table = new PdfPTable(new float[]{2f, 5f, 1.5f, 1.2f, 1.8f});
        table.setWidthPercentage(100);
        addHeaderCell(table, "Course Code");
        addHeaderCell(table, "Course Title");
        addHeaderCell(table, "Credit Hrs");
        addHeaderCell(table, "Grade");
        addHeaderCell(table, "Grade Point");
        for (ReportService.ReportRow row : report.rows()) {
            addBodyCell(table, row.courseCode());
            addBodyCell(table, row.title());
            addBodyCell(table, Integer.toString(row.creditHours()));
            addBodyCell(table, row.grade());
            addBodyCell(table, "%.2f".formatted(row.gradePoint()));
        }
        return table;
    }

    private static void addHeaderCell(PdfPTable t, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(HEADER_BG);
        cell.setPadding(6);
        t.addCell(cell);
    }

    private static void addBodyCell(PdfPTable t, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, NORMAL_FONT));
        cell.setPadding(5);
        t.addCell(cell);
    }
}
