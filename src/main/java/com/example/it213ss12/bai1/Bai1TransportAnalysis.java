package com.example.it213ss12.bai1;

public class Bai1TransportAnalysis {

    /*
     * ============================================================
     * BÀI 1: PHÂN TÍCH & LỰA CHỌN PHƯƠNG THỨC TRANSPORT CHO MCP
     * ============================================================
     *
     * Có 2 phương thức Transport:
     *
     * 1. Stdio Transport
     *    - MCP Client khởi chạy MCP Server dưới dạng process con.
     *    - Hai bên giao tiếp thông qua:
     *          Standard Input  (stdin)
     *          Standard Output (stdout)
     *    - Phù hợp với ứng dụng local, IDE, desktop app.
     *
     * 2. SSE Transport
     *    - MCP Client kết nối tới MCP Server thông qua HTTP.
     *    - Server sử dụng Server-Sent Events để truyền dữ liệu.
     *    - Phù hợp với hệ thống phân tán, cloud, microservices.
     */

    public static void main(String[] args) {

        printComparisonTable();

        System.out.println("\n================ KẾT QUẢ LỰA CHỌN ================\n");

        System.out.println("Kịch bản A: STdio Transport");
        System.out.println("Lý do: MCP Server chạy local trên máy lập trình viên,");
        System.out.println("không cần mở network port, latency thấp và cấu hình đơn giản.");

        System.out.println("\nKịch bản B: SSE Transport");
        System.out.println("Lý do: MCP Server nằm trên Cloud của đối tác vận tải,");
        System.out.println("cần giao tiếp qua mạng giữa các hệ thống phân tán.");

        System.out.println("\nKịch bản C: Stdio Transport");
        System.out.println("Lý do: Spring Boot và thư mục log đều nằm trên máy QA,");
        System.out.println("không cần triển khai MCP Server qua mạng.");

        printRiskAnalysis();
    }

    private static void printComparisonTable() {

        System.out.println("================ MA TRẬN SO SÁNH ================\n");

        System.out.printf(
                "%-25s %-35s %-35s%n",
                "Tiêu chí",
                "Stdio Transport",
                "SSE Transport"
        );

        System.out.println("------------------------------------------------------------------------------------------");

        System.out.printf(
                "%-25s %-35s %-35s%n",
                "Kênh truyền thông",
                "stdin / stdout của process",
                "HTTP + Server-Sent Events"
        );

        System.out.printf(
                "%-25s %-35s %-35s%n",
                "Phạm vi triển khai",
                "Local, cùng một máy",
                "Network, Cloud, hệ thống phân tán"
        );

        System.out.printf(
                "%-25s %-35s %-35s%n",
                "Latency",
                "Rất thấp",
                "Cao hơn do có HTTP/network"
        );

        System.out.printf(
                "%-25s %-35s %-35s%n",
                "Security / Auth",
                "Đơn giản, không cần network auth",
                "Phức tạp hơn: HTTPS, Auth, API Key/OAuth..."
        );
    }

    private static void printRiskAnalysis() {

        System.out.println("\n================ PHÂN TÍCH RỦI RO ================\n");

        /*
         * KỊCH BẢN A
         */
        System.out.println("KỊCH BẢN A - LOCAL IDE TOOLING");
        System.out.println("--------------------------------");

        System.out.println("Lựa chọn: STDIO");

        System.out.println("Nếu chọn SSE thay vì Stdio:");

        System.out.println("- Phải mở một HTTP endpoint trên máy lập trình viên.");
        System.out.println("- Tăng bề mặt tấn công do xuất hiện network endpoint.");
        System.out.println("- Phải xử lý authentication/authorization nếu endpoint có thể truy cập.");
        System.out.println("- Tăng độ phức tạp cấu hình.");
        System.out.println("- Có thêm network overhead trong khi Client và Server cùng máy.");
        System.out.println("- Không tận dụng được ưu điểm đơn giản của Stdio.");


        /*
         * KỊCH BẢN B
         */
        System.out.println("\nKỊCH BẢN B - CLOUD MULTI-TENANT MICROSERVICES");
        System.out.println("---------------------------------------------");

        System.out.println("Lựa chọn: SSE");

        System.out.println("Nếu chọn Stdio thay vì SSE:");

        System.out.println("- Client và MCP Server phải cùng chạy trên một máy/process environment.");
        System.out.println("- Không phù hợp khi MCP Server nằm trên Cloud của đối tác.");
        System.out.println("- Khó giao tiếp trực tiếp giữa các hệ thống độc lập qua network.");
        System.out.println("- Làm mất lợi thế của kiến trúc microservices phân tán.");
        System.out.println("- Có thể phải triển khai thêm cơ chế trung gian không cần thiết.");
        System.out.println("- Tăng độ phức tạp vận hành và triển khai.");


        /*
         * KỊCH BẢN C
         */
        System.out.println("\nKỊCH BẢN C - LOCAL AUTOMATED TESTING");
        System.out.println("------------------------------------");

        System.out.println("Lựa chọn: STDIO");

        System.out.println("Nếu chọn SSE thay vì Stdio:");

        System.out.println("- Phải triển khai MCP Server thành HTTP service.");
        System.out.println("- Không cần thiết vì dữ liệu log nằm trên máy QA.");
        System.out.println("- Phải quản lý port và network endpoint.");
        System.out.println("- Tăng security/authentication overhead.");
        System.out.println("- Tăng latency so với giao tiếp local qua process.");
        System.out.println("- Lãng phí tài nguyên hạ tầng cho một nhu cầu local.");
    }
}