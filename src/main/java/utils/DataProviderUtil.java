package utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

/**
 * 数据驱动测试的工具类。
 * 支持从 CSV、Excel、JSON 文件和数据库中读取测试数据。
 */
public class DataProviderUtil {
    private static final Logger logger = LogManager.getLogger(DataProviderUtil.class);
    private static final String DATA_DIR = ConfigReader.getProperty("data.dir", "data");
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 从 CSV 文件中读取数据。
     *
     * @param fileName CSV 文件名（相对于数据目录）
     * @return 字符串数组列表，每个数组代表 CSV 中的一行
     */
    public static List<String[]> readCSV(String fileName) {
        String filePath = DATA_DIR + File.separator + fileName;
        List<String[]> data = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            while ((line = reader.readNext()) != null) {
                data.add(line);
            }
            logger.info("Successfully read {} rows from CSV file: {}", data.size(), fileName);
            return data;
        } catch (IOException | CsvValidationException e) {
            logger.error("Failed to read CSV file: {}", fileName, e);
            return Collections.emptyList();
        }
    }

    /**
     * 从 CSV 文件中读取数据并返回为 Map 列表。
     * 第一行用作 Map 的标头/键。
     *
     * @param fileName CSV 文件名（相对于数据目录）
     * @return Map 列表，每个 Map 代表 CSV 中的一行，以列标头作为键
     */
    public static List<Map<String, String>> readCSVAsMaps(String fileName) {
        List<String[]> rows = readCSV(fileName);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }

        String[] headers = rows.get(0);
        List<Map<String, String>> result = new ArrayList<>();

        for (int i = 1; i < rows.size(); i++) {
            String[] row = rows.get(i);
            Map<String, String> map = new HashMap<>();
            for (int j = 0; j < headers.length && j < row.length; j++) {
                map.put(headers[j], row[j]);
            }
            result.add(map);
        }

        logger.info("Successfully converted CSV to {} maps", result.size());
        return result;
    }

    /**
     * 从 Excel 文件中读取数据。
     *
     * @param fileName Excel 文件名（相对于数据目录）
     * @param sheetName 要读取的工作表名称（如果为 null，则读取第一个工作表）
     * @return Map 列表，每个 Map 代表 Excel 中的一行，以列标头作为键
     */
    public static List<Map<String, String>> readExcel(String fileName, String sheetName) {
        String filePath = DATA_DIR + File.separator + fileName;
        List<Map<String, String>> result = new ArrayList<>();

        try (InputStream is = Files.newInputStream(Paths.get(filePath));
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = (sheetName != null) ? workbook.getSheet(sheetName) : workbook.getSheetAt(0);
            if (sheet == null) {
                logger.error("Sheet not found: {}", sheetName);
                return Collections.emptyList();
            }

            // Get header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.error("Header row not found in Excel sheet");
                return Collections.emptyList();
            }

            // Extract headers
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValueAsString(cell));
            }

            // Process data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> rowMap = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    rowMap.put(headers.get(j), (cell != null) ? getCellValueAsString(cell) : "");
                }
                result.add(rowMap);
            }

            logger.info("Successfully read {} rows from Excel file: {}, sheet: {}", 
                    result.size(), fileName, sheetName != null ? sheetName : "first sheet");
            return result;
        } catch (IOException e) {
            logger.error("Failed to read Excel file: {}", fileName, e);
            return Collections.emptyList();
        }
    }

    /**
     * 无论单元格类型如何，都将 Excel 单元格值转换为字符串。
     *
     * @param cell Excel 单元格
     * @return 单元格值的字符串表示
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    // Avoid scientific notation and trailing zeros for numbers
                    double value = cell.getNumericCellValue();
                    if (value == (long) value) {
                        return String.format("%d", (long) value);
                    } else {
                        return String.valueOf(value);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception e2) {
                        return cell.getCellFormula();
                    }
                }
            default:
                return "";
        }
    }

    /**
     * 从 JSON 文件中读取数据。
     *
     * @param fileName JSON 文件名（相对于数据目录）
     * @param typeReference 目标类型的 TypeReference
     * @param <T> 目标类型
     * @return 从 JSON 反序列化的对象
     */
    public static <T> T readJSON(String fileName, TypeReference<T> typeReference) {
        String filePath = DATA_DIR + File.separator + fileName;

        try {
            T result = objectMapper.readValue(new File(filePath), typeReference);
            logger.info("Successfully read JSON file: {}", fileName);
            return result;
        } catch (IOException e) {
            logger.error("Failed to read JSON file: {}", fileName, e);
            return null;
        }
    }

    /**
     * 从 JSON 文件中读取数据为 Map 列表。
     *
     * @param fileName JSON 文件名（相对于数据目录）
     * @return 从 JSON 中获取的 Map 列表
     */
    public static List<Map<String, Object>> readJSONAsList(String fileName) {
        return readJSON(fileName, new TypeReference<List<Map<String, Object>>>() {});
    }

    /**
     * 从 JSON 文件中读取数据为 Map。
     *
     * @param fileName JSON 文件名（相对于数据目录）
     * @return 从 JSON 中获取的 Map
     */
    public static Map<String, Object> readJSONAsMap(String fileName) {
        return readJSON(fileName, new TypeReference<Map<String, Object>>() {});
    }

    /**
     * 执行 SQL 查询并返回结果。
     *
     * @param query 要执行的 SQL 查询
     * @return Map 列表，每个 Map 代表结果集中的一行，以列名作为键
     */
    public static List<Map<String, Object>> executeQuery(String query) {
        String url = ConfigReader.getProperty("db.url");
        String username = ConfigReader.getProperty("db.username");
        String password = ConfigReader.getProperty("db.password");
        List<Map<String, Object>> result = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                result.add(row);
            }

            logger.info("Successfully executed query and retrieved {} rows", result.size());
            return result;
        } catch (SQLException e) {
            logger.error("Failed to execute SQL query: {}", query, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取用于自定义 JSON 操作的 ObjectMapper 实例。
     *
     * @return ObjectMapper 实例
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * 获取数据目录的绝对路径。
     *
     * @return 数据目录的绝对路径
     */
    public static String getDataDirPath() {
        return new File(DATA_DIR).getAbsolutePath();
    }
}