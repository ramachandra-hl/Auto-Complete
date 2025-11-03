package autoqa.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.testng.TestNG;

import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.Properties;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class TestController {

    @Value("${app.environment:local}")   // "local" or "cloud"
    private String environment;

    @Value("${xml.folder:src/main/resources/xmlFiles}")
    private String xmlFolder;

    private static final String USER_PROPERTIES_FILE = "userConfigurations.properties";
    private static final String REPORTS_DIR = "reports";
    private static final String EXTENT_REPORTS_DIR = "reports/ExtentReports";

    // ✅ Frontend will call this to know backend URL
    @GetMapping("/config")
    public Map<String, Object> getConfig(HttpServletRequest request) {

        String proto = Optional.ofNullable(request.getHeader("X-Forwarded-Proto"))
                .orElse(request.getScheme());

        String host = Optional.ofNullable(request.getHeader("X-Forwarded-Host"))
                .orElse(request.getHeader("Host"));

        if (host == null || host.isEmpty()) {
            int port = request.getServerPort();
            host = request.getServerName() + (port == 80 || port == 443 ? "" : ":" + port);
        }

        return Map.of(
                "apiBaseUrl", proto + "://" + host + "/api"
        );
    }


    /* ✅ Resolve XML file path (local or inside JAR) */
    private File resolveXmlFile(String xmlFile) throws IOException {
        Path localPath = Paths.get(xmlFolder, xmlFile);
        System.out.println(localPath);
        if (Files.exists(localPath)) {
            return localPath.toFile();
        }

        Resource classpathFile = new ClassPathResource("xmlFiles/" + xmlFile);
        if (classpathFile.exists()) {
            File temp = File.createTempFile("suite-", ".xml");
            try (InputStream in = classpathFile.getInputStream();
                 OutputStream out = new FileOutputStream(temp)) {
                in.transferTo(out);
            }
            return temp;
        }
        return null;
    }

    @GetMapping("/test/suites")
    public ResponseEntity<List<String>> getAllXmlFiles() {
        try {
            // ✅ Change this path as needed
            Path xmlFolder = Paths.get("src/main/resources/xmlFiles");

            if (!Files.exists(xmlFolder)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(List.of("XML folder not found"));
            }

            List<String> xmlFiles = Files.list(xmlFolder)
                    .filter(path -> path.toString().endsWith(".xml"))
                    .map(path -> path.getFileName().toString())
                    .toList();

            return ResponseEntity.ok(xmlFiles);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(List.of("Error reading XML files: " + e.getMessage()));
        }
    }


    @PostMapping("/run")
    public ResponseEntity<?> runTestSuite(
            @RequestParam String xmlFile,
            @RequestBody(required = false) List<Map<String, Object>> testData,
            @RequestParam(required = false) Map<String, String> queryParams,
            HttpServletRequest request) {

        try {
            File xmlFilePath = resolveXmlFile(xmlFile);
           System.out.println(xmlFilePath);
            if (xmlFilePath == null || !xmlFilePath.exists()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "XML file NOT found: " + xmlFile
                ));
            }

             if (testData != null && !testData.isEmpty()) {
                String jsonString = new com.fasterxml.jackson.databind.ObjectMapper()
                        .writeValueAsString(testData);

                // store in JVM so DataProvider picks it
                System.setProperty("testDataJson", jsonString);
            } else {
                // ✅ No UI data? Clear system property so CSV is used
                System.clearProperty("testDataJson");
            }


            if (queryParams != null) updateUserProperties(queryParams);
            System.out.println("XML File Path: " + xmlFilePath.getAbsolutePath());
            TestNG testng = new TestNG();
            testng.setTestSuites(Collections.singletonList(xmlFilePath.getAbsolutePath()));
            testng.run();

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String zipFile = zipReports(timestamp);

            if (environment.equalsIgnoreCase("local")) {
                return getReportFile(zipFile);
            }

            String proto = Optional.ofNullable(request.getHeader("X-Forwarded-Proto"))
                    .orElse(request.getScheme());

            String host = Optional.ofNullable(request.getHeader("X-Forwarded-Host"))
                    .orElse(request.getHeader("Host"));

            String baseUrl = proto + "://" + host;

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Test completed",
                    "reportUrl", baseUrl + "/api/reports/download/" + timestamp
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/reports/download/{timestamp}")
    public ResponseEntity<byte[]> downloadReport(@PathVariable String timestamp) {
        try {
            File zip = new File("reports_" + timestamp + ".zip");
            if (!zip.exists()) return ResponseEntity.notFound().build();

            byte[] data = Files.readAllBytes(zip.toPath());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + zip.getName())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private ResponseEntity<byte[]> getReportFile(String zipFile) throws IOException {
        File file = new File(zipFile);
        byte[] data = Files.readAllBytes(file.toPath());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    private String zipReports(String timestamp) throws IOException {
        String zipFile = "reports_" + timestamp + ".zip";

        try (ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(zipFile))) {
            zipFolder(new File(EXTENT_REPORTS_DIR), "ExtentReports", zipOut);
            zipFolder(new File("target/surefire-reports"), "surefire-reports", zipOut);
            zipFolder(new File(REPORTS_DIR), "reports", zipOut);
        }
        return zipFile;
    }

    private void zipFolder(File folder, String prefix, ZipOutputStream zipOut) throws IOException {
        if (!folder.exists()) return;
        for (File file : Objects.requireNonNull(folder.listFiles())) {
            if (file.isDirectory()) {
                zipFolder(file, prefix + "/" + file.getName(), zipOut);
            } else {
                zipOut.putNextEntry(new ZipEntry(prefix + "/" + file.getName()));
                Files.copy(file.toPath(), zipOut);
                zipOut.closeEntry();
            }
        }
    }

    private void updateUserProperties(Map<String, String> props) throws IOException {
        Properties p = new Properties();
        File file = new File(USER_PROPERTIES_FILE);

        if (file.exists()) try (FileInputStream in = new FileInputStream(file)) {
            p.load(in);
        }

        props.forEach(p::setProperty);

        try (FileOutputStream out = new FileOutputStream(file)) {
            p.store(out, "Updated");
        }
    }

}
