package my.utm.payout.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.LoginRecord;
import my.utm.payout.domain.SecurityLog;
import my.utm.payout.domain.SuspiciousActivity;

/**
 * M7 Security & Fraud Analysis (Hady).
 * Analyses the login and audit logs owned by M1 (same pair).
 */
@Service
public class SecurityService {

    private final List<SecurityLog> logs = List.of(
            new SecurityLog(1L, LocalDateTime.of(2026, 11, 29, 8, 42), "customer", "Login success", "Info", "175.139.22.10", "Chrome on Windows, Johor Bahru"),
            new SecurityLog(2L, LocalDateTime.of(2026, 11, 28, 23, 17), "customer", "Login failed", "Warning", "36.84.12.201", "Wrong password from Jakarta, ID"),
            new SecurityLog(3L, LocalDateTime.of(2026, 11, 28, 15, 47), "kavitha", "Withdrawal requested", "Info", "60.53.10.77", "RM 95.40 to RHB Bank"),
            new SecurityLog(4L, LocalDateTime.of(2026, 11, 28, 15, 40), "kavitha", "Bank account added", "Warning", "60.53.10.77", "New RHB Bank account, then withdrawal 7 minutes later"),
            new SecurityLog(5L, LocalDateTime.of(2026, 11, 28, 9, 12), "weijie", "Withdrawal requested", "Info", "113.210.5.42", "RM 300.00 to Public Bank"),
            new SecurityLog(6L, LocalDateTime.of(2026, 11, 27, 22, 5), "faizal", "Login success", "Critical", "185.220.101.4", "Login from Germany 40 minutes after login from Malaysia"),
            new SecurityLog(7L, LocalDateTime.of(2026, 11, 27, 14, 30), "admin", "Role changed", "Info", "10.0.0.12", "Daniel Wong set to Claims Officer"),
            new SecurityLog(8L, LocalDateTime.of(2026, 11, 26, 11, 2), "meiling", "Account frozen", "Critical", "10.0.0.12", "Frozen by admin after 5 failed logins"),
            new SecurityLog(9L, LocalDateTime.of(2026, 11, 26, 10, 51), "meiling", "Login failed", "Warning", "103.6.150.9", "5 failed logins in 3 minutes"),
            new SecurityLog(10L, LocalDateTime.of(2026, 11, 25, 9, 15), "customer", "Password changed", "Info", "175.139.22.10", "Password changed from profile page"),
            new SecurityLog(11L, LocalDateTime.of(2026, 11, 24, 16, 20), "finance", "Login success", "Info", "10.0.0.31", "Office network"),
            new SecurityLog(12L, LocalDateTime.of(2026, 11, 23, 13, 8), "weijie", "Withdrawal requested", "Warning", "113.210.5.42", "3 withdrawals within 10 minutes"));

    // ---------- UC019 Login activity (customer) ----------

    public List<LoginRecord> myLoginActivity() {
        return List.of(
                new LoginRecord(LocalDateTime.of(2026, 11, 29, 8, 42), "Windows laptop", "Chrome 131", "175.139.22.10", "Johor Bahru, MY", "Success", false),
                new LoginRecord(LocalDateTime.of(2026, 11, 28, 23, 17), "Unknown Android phone", "Samsung Internet", "36.84.12.201", "Jakarta, ID", "Failed", true),
                new LoginRecord(LocalDateTime.of(2026, 11, 27, 19, 3), "iPhone 15", "Etiqa+ app", "115.164.88.20", "Johor Bahru, MY", "Success", false),
                new LoginRecord(LocalDateTime.of(2026, 11, 25, 9, 10), "Windows laptop", "Chrome 131", "175.139.22.10", "Johor Bahru, MY", "Success", false),
                new LoginRecord(LocalDateTime.of(2026, 11, 22, 21, 45), "iPhone 15", "Etiqa+ app", "115.164.88.20", "Kuala Lumpur, MY", "Success", false),
                new LoginRecord(LocalDateTime.of(2026, 11, 20, 16, 38), "Windows laptop", "Chrome 130", "175.139.22.10", "Johor Bahru, MY", "Success", false));
    }

    // ---------- UC020 Suspicious activity (admin) ----------

    public List<SuspiciousActivity> suspiciousActivities() {
        return List.of(
                new SuspiciousActivity(1L, "Ahmad Faizal bin Osman", "faizal", "Logins from 2 countries within 1 hour", "High", 2, LocalDateTime.of(2026, 11, 27, 22, 5), "New"),
                new SuspiciousActivity(2L, "Kavitha Raman", "kavitha", "Bank account added, then withdrawal within 10 minutes", "Medium", 1, LocalDateTime.of(2026, 11, 28, 15, 47), "New"),
                new SuspiciousActivity(3L, "Lim Wei Jie", "weijie", "3 withdrawals within 10 minutes", "Medium", 3, LocalDateTime.of(2026, 11, 23, 13, 8), "Investigating"),
                new SuspiciousActivity(4L, "Tan Mei Ling", "meiling", "5 failed logins, then success from a new device", "High", 5, LocalDateTime.of(2026, 11, 26, 10, 51), "Frozen"));
    }

    public SuspiciousActivity findSuspicious(Long id) {
        return suspiciousActivities().stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
    }

    // ---------- UC021 Security log analytics (admin) ----------

    /** Filter by severity and/or event. An empty value means "any". */
    public List<SecurityLog> findLogs(String severity, String event) {
        return logs.stream()
                .filter(l -> severity == null || severity.isBlank() || l.severity().equals(severity))
                .filter(l -> event == null || event.isBlank() || l.event().equals(event))
                .toList();
    }

    public List<String> severities() {
        return List.of("Info", "Warning", "Critical");
    }

    public List<String> eventTypes() {
        return logs.stream().map(SecurityLog::event).distinct().sorted().toList();
    }

    /** Number of log entries per event type, for the bar chart. */
    public Map<String, Long> countByEvent(List<SecurityLog> list) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (SecurityLog log : list) {
            counts.merge(log.event(), 1L, Long::sum);
        }
        return counts;
    }

    public long countBySeverity(List<SecurityLog> list, String severity) {
        return list.stream().filter(l -> l.severity().equals(severity)).count();
    }
}
