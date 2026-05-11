package com.springboot.IMS.service;

import com.springboot.IMS.constraint.Benenfits;
import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.constraint.LevelExp;
import com.springboot.IMS.constraint.Skill;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.entity.Offer;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class ExcelService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DataFormatter dataFormatter = new DataFormatter();

    public List<Job> readJobs(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn file Excel để import.");
        }

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            var sheet = workbook.getSheetAt(0);
            return java.util.stream.StreamSupport.stream(sheet.spliterator(), false)
                    .filter(row -> row.getRowNum() > 0)
                    .filter(this::hasContent)
                    .map(this::toJob)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Không đọc được file Excel.", ex);
        }
    }

    public byte[] writeOffers(List<Offer> offers) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Offers");
            Row header = sheet.createRow(0);
            String[] columns = {
                    "Offer ID", "Candidate", "Position", "Approver", "Status", "Contract Type",
                    "Level", "Department", "Salary", "Due Date", "Start Date", "End Date", "Note"
            };

            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIndex = 1;
            for (Offer offer : offers) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(offer.getOfferId() == null ? "" : offer.getOfferId().toString());
                row.createCell(1).setCellValue(offer.getCandidate() == null ? "" : offer.getCandidate().getFullName());
                row.createCell(2).setCellValue(valueOf(offer.getPosition()));
                row.createCell(3).setCellValue(offer.getApprover() == null ? "" : offer.getApprover().getName());
                row.createCell(4).setCellValue(valueOf(offer.getStatus()));
                row.createCell(5).setCellValue(valueOf(offer.getContractType()));
                row.createCell(6).setCellValue(valueOf(offer.getLevelExp()));
                row.createCell(7).setCellValue(valueOf(offer.getDepartment()));
                row.createCell(8).setCellValue(offer.getSalary());
                row.createCell(9).setCellValue(formatDate(offer.getDueDate()));
                row.createCell(10).setCellValue(formatDate(offer.getStartDate()));
                row.createCell(11).setCellValue(formatDate(offer.getEndDate()));
                row.createCell(12).setCellValue(offer.getNote() == null ? "" : offer.getNote());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể xuất file Excel.", ex);
        }
    }

    private Job toJob(Row row) {
        Job job = new Job();
        job.setJobTitle(requiredText(row, 0, "Job Title"));
        job.setSkillsRequire(parseEnumList(text(row, 1), Skill.class));
        job.setStartDate(date(row.getCell(2), "Start Date"));
        job.setEndDate(date(row.getCell(3), "End Date"));
        job.setMinSalary(number(row, 4, "Min Salary"));
        job.setMaxSalary(number(row, 5, "Max Salary"));
        job.setBenenfits(parseEnumList(text(row, 6), Benenfits.class));
        job.setLevelRequire(parseEnumList(text(row, 7), LevelExp.class));
        job.setWorkingAddress(requiredText(row, 8, "Working Address"));
        job.setDescription(requiredText(row, 9, "Description"));
        job.setJobStatus(JobStatus.OPEN);
        return job;
    }

    private boolean hasContent(Row row) {
        for (int i = 0; i < 10; i++) {
            if (!text(row, i).isBlank()) {
                return true;
            }
        }
        return false;
    }

    private String requiredText(Row row, int index, String label) {
        String value = text(row, index);
        if (value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống tại dòng " + (row.getRowNum() + 1) + ".");
        }
        return value;
    }

    private String text(Row row, int index) {
        Cell cell = row.getCell(index);
        return cell == null ? "" : dataFormatter.formatCellValue(cell).trim();
    }

    private float number(Row row, int index, String label) {
        String value = requiredText(row, index, label);
        try {
            return Float.parseFloat(value.replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " phải là số tại dòng " + (row.getRowNum() + 1) + ".");
        }
    }

    private LocalDate date(Cell cell, String label) {
        if (cell == null) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }

        if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        String value = dataFormatter.formatCellValue(cell).trim();
        try {
            return LocalDate.parse(value, DATE_FORMATTER);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(label + " phải có định dạng yyyy-MM-dd.");
        }
    }

    private <T extends Enum<T>> List<T> parseEnumList(String value, Class<T> type) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(type.getSimpleName() + " không được để trống.");
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .map(item -> Enum.valueOf(type, item.toUpperCase(Locale.ROOT).replace(" ", "_").replace("-", "_")))
                .toList();
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMATTER.format(date);
    }

    private String valueOf(Object value) {
        return value == null ? "" : value.toString();
    }
}
