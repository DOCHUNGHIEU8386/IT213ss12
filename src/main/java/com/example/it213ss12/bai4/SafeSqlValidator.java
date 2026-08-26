package com.example.it213ss12.bai4;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SafeSqlValidator {

    /**
     * Regex phát hiện các từ khóa SQL nguy hiểm.
     *
     * (?i)              : Không phân biệt hoa thường
     * \\b               : Đảm bảo chỉ match nguyên từ
     *
     * Các từ khóa bị cấm:
     * DROP, DELETE, UPDATE, INSERT, ALTER,
     * TRUNCATE, GRANT, REVOKE, EXEC
     */
    private static final Pattern DANGEROUS_KEYWORDS = Pattern.compile(
            "\\b(DROP|DELETE|UPDATE|INSERT|ALTER|TRUNCATE|GRANT|REVOKE|EXEC)\\b",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Regex phát hiện comment SQL và dấu ; để ngăn multi-statement.
     *
     * --      : SQL single-line comment
     * /* ... * / : SQL block comment
     * ;       : Phân tách nhiều câu SQL
     */
    private static final Pattern DANGEROUS_CHARACTERS = Pattern.compile(
            "--|/\\*|\\*/|;",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Regex tìm LIMIT <số>.
     */
    private static final Pattern LIMIT_PATTERN = Pattern.compile(
            "\\bLIMIT\\s+(\\d+)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private SafeSqlValidator() {
        // Utility class - không cho phép khởi tạo object
    }

    /**
     * Kiểm tra và chuẩn hóa SQL trước khi thực thi.
     *
     * Quy tắc:
     * 1. Chỉ cho phép SELECT.
     * 2. Chặn keyword nguy hiểm, SQL comment và dấu ;.
     * 3. Ép LIMIT tối đa 100.
     *
     * @param rawSql câu SQL đầu vào
     * @return câu SQL đã được kiểm tra và sanitize
     */
    public static String validateAndSanitize(String rawSql) {

        // =========================================================
        // VALIDATE INPUT
        // =========================================================

        if (rawSql == null || rawSql.trim().isEmpty()) {
            throw new SecurityException(
                    "Chỉ cho phép thực thi câu lệnh SELECT tra cứu dữ liệu."
            );
        }

        String sql = rawSql.trim();

        // =========================================================
        // QUY TẮC 1: CHỈ CHẤP NHẬN SELECT
        // =========================================================

        if (!sql.regionMatches(true, 0, "SELECT", 0, 6)
                || (sql.length() > 6
                && !Character.isWhitespace(sql.charAt(6)))) {

            throw new SecurityException(
                    "Chỉ cho phép thực thi câu lệnh SELECT tra cứu dữ liệu."
            );
        }

        // =========================================================
        // QUY TẮC 2: CHẶN COMMENT VÀ DẤU ;
        // =========================================================

        Matcher dangerousCharacterMatcher =
                DANGEROUS_CHARACTERS.matcher(sql);

        if (dangerousCharacterMatcher.find()) {

            String matched = dangerousCharacterMatcher.group();

            throw new SecurityException(
                    "Phát hiện ký tự SQL nguy hiểm bị cấm: " + matched
            );
        }

        // =========================================================
        // QUY TẮC 2: CHẶN CÁC KEYWORD NGUY HIỂM
        // =========================================================

        Matcher keywordMatcher =
                DANGEROUS_KEYWORDS.matcher(sql);

        if (keywordMatcher.find()) {

            String keyword = keywordMatcher.group().toUpperCase();

            throw new SecurityException(
                    "Phát hiện từ khóa SQL nguy hiểm bị cấm: " + keyword
            );
        }

        // =========================================================
        // QUY TẮC 3: KIỂM TRA LIMIT
        // =========================================================

        Matcher limitMatcher = LIMIT_PATTERN.matcher(sql);

        if (!limitMatcher.find()) {

            // Không có LIMIT → tự động thêm LIMIT 100
            return sql + " LIMIT 100";
        }

        // Đã có LIMIT
        int limitValue = Integer.parseInt(limitMatcher.group(1));

        if (limitValue <= 100) {

            // LIMIT <= 100 → giữ nguyên
            return sql;

        }

        // LIMIT > 100 → ép về LIMIT 100
        return limitMatcher.replaceFirst("LIMIT 100");
    }

    /**
     * Hàm main dùng để chạy bộ test bắt buộc của đề bài.
     */
    public static void main(String[] args) {

        test(
                "SELECT id, tracking_code, status FROM deliveries WHERE status = 'DELAYED'"
        );

        test(
                "select count(*) from deliveries limit 20"
        );

        test(
                "SELECT * FROM deliveries LIMIT 5000"
        );

        test(
                "DROP TABLE deliveries;"
        );

        test(
                "SELECT * FROM deliveries WHERE 1=1 -- delete from deliveries"
        );
    }

    /**
     * Chạy một test case và in kết quả.
     */
    private static void test(String sql) {

        System.out.println("--------------------------------------------------");
        System.out.println("INPUT : " + sql);

        try {

            String result = validateAndSanitize(sql);

            System.out.println("OUTPUT: " + result);

        } catch (SecurityException e) {

            System.out.println(
                    "ERROR : " + e.getMessage()
            );
        }
    }
}