package com.campuscart.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Campus campus = new Campus();
    private Jwt jwt = new Jwt();
    private Upload upload = new Upload();
    private Cors cors = new Cors();
    private AdminBootstrap adminBootstrap = new AdminBootstrap();
    private Reservation reservation = new Reservation();

    public Campus getCampus() {
        return campus;
    }

    public void setCampus(Campus campus) {
        this.campus = campus;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }

    public Upload getUpload() {
        return upload;
    }

    public void setUpload(Upload upload) {
        this.upload = upload;
    }

    public Cors getCors() {
        return cors;
    }

    public void setCors(Cors cors) {
        this.cors = cors;
    }

    public AdminBootstrap getAdminBootstrap() {
        return adminBootstrap;
    }

    public void setAdminBootstrap(AdminBootstrap adminBootstrap) {
        this.adminBootstrap = adminBootstrap;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public static class Campus {
        private String name = "Campus Cart Institute of Technology";
        private String allowedEmailDomain = "";
        private String studentIdRegex = "^[A-Z0-9]{6,15}$";

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAllowedEmailDomain() {
            return allowedEmailDomain;
        }

        public void setAllowedEmailDomain(String allowedEmailDomain) {
            this.allowedEmailDomain = allowedEmailDomain;
        }

        public String getStudentIdRegex() {
            return studentIdRegex;
        }

        public void setStudentIdRegex(String studentIdRegex) {
            this.studentIdRegex = studentIdRegex;
        }
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }

    public static class Upload {
        private String dir = "./uploads";
        private long maxImageSizeBytes = 5242880L;
        private int maxImagesPerProduct = 5;

        public String getDir() {
            return dir;
        }

        public void setDir(String dir) {
            this.dir = dir;
        }

        public long getMaxImageSizeBytes() {
            return maxImageSizeBytes;
        }

        public void setMaxImageSizeBytes(long maxImageSizeBytes) {
            this.maxImageSizeBytes = maxImageSizeBytes;
        }

        public int getMaxImagesPerProduct() {
            return maxImagesPerProduct;
        }

        public void setMaxImagesPerProduct(int maxImagesPerProduct) {
            this.maxImagesPerProduct = maxImagesPerProduct;
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:5173"));

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class AdminBootstrap {
        private boolean enabled = false;
        private String email = "";
        private String password = "";
        private String fullName = "Campus Cart Admin";
        private String studentId = "ADMIN001";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }
    }

    public static class Reservation {
        private long durationHours = 48L;
        private long warningHours = 6L;
        private long expiryCheckIntervalMs = 60000L;

        public long getDurationHours() {
            return durationHours;
        }

        public void setDurationHours(long durationHours) {
            this.durationHours = durationHours;
        }

        public long getWarningHours() {
            return warningHours;
        }

        public void setWarningHours(long warningHours) {
            this.warningHours = warningHours;
        }

        public long getExpiryCheckIntervalMs() {
            return expiryCheckIntervalMs;
        }

        public void setExpiryCheckIntervalMs(long expiryCheckIntervalMs) {
            this.expiryCheckIntervalMs = expiryCheckIntervalMs;
        }
    }
}
