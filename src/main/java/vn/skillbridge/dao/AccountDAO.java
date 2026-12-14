package vn.skillbridge.dao;

import com.google.gson.Gson;
import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Account;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.util.DBUtil;

public class AccountDAO {
    private Account map(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setId(rs.getInt("account_id")); a.setEmail(rs.getString("email"));
        a.setPasswordHash(rs.getString("password_hash")); a.setRole(rs.getString("role")); a.setStatus(rs.getString("status"));
        return a;
    }
    public Account findByEmail(String email) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM ACCOUNT WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    /** Tao ACCOUNT (PENDING) + CANDIDATE trong cung mot transaction. Tra ve account_id. */
    public int createCandidateAccount(String email, String passwordHash, String fullName) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int accId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO ACCOUNT(email,password_hash,role,status) VALUES(?,?,'CANDIDATE','PENDING')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, email); ps.setString(2, passwordHash); ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); accId = k.getInt(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO CANDIDATE(account_id,full_name) VALUES(?,?)")) {
                    ps.setInt(1, accId); ps.setString(2, fullName); ps.executeUpdate();
                }
                c.commit();
                return accId;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void setStatus(int accountId, String status) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT SET status=? WHERE account_id=?")) {
            ps.setString(1, status); ps.setInt(2, accountId); ps.executeUpdate();
        }
    }
    public void setPasswordHash(int accountId, String hash) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT SET password_hash=? WHERE account_id=?")) {
            ps.setString(1, hash); ps.setInt(2, accountId); ps.executeUpdate();
        }
    }
    public void deleteAccount(int accountId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM ACCOUNT WHERE account_id=?")) {
            ps.setInt(1, accountId); ps.executeUpdate();
        }
    }
    public Candidate findCandidateByAccount(int accountId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT cd.*, a.email FROM CANDIDATE cd JOIN ACCOUNT a ON a.account_id=cd.account_id WHERE cd.account_id=?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Candidate cd = new Candidate();
                cd.setId(rs.getInt("candidate_id")); cd.setAccountId(accountId); cd.setFullName(rs.getString("full_name"));
                cd.setPhone(rs.getString("phone")); cd.setMajor(rs.getString("major")); cd.setEmail(rs.getString("email"));
                return cd;
            }
        }
    }
    public void updateMajor(int candidateId, String major) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "UPDATE CANDIDATE SET major=? WHERE candidate_id=?")) {
            if (major == null || major.trim().isEmpty()) ps.setNull(1, Types.NVARCHAR);
            else ps.setString(1, major.trim());
            ps.setInt(2, candidateId);
            ps.executeUpdate();
        }
    }
    // ---- OTP token ----
    public void saveToken(int accountId, String tokenHash, int ttlMinutes) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT_TOKEN SET used_at=SYSDATETIME() WHERE account_id=? AND used_at IS NULL")) {
                ps.setInt(1, accountId); ps.executeUpdate();   // vo hieu ma cu
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO ACCOUNT_TOKEN(account_id,token_hash,expires_at) VALUES(?,?,DATEADD(MINUTE,?,SYSDATETIME()))")) {
                ps.setInt(1, accountId); ps.setString(2, tokenHash); ps.setInt(3, ttlMinutes); ps.executeUpdate();
            }
        }
    }
    /** Ma dang con hieu luc gan nhat: {token_id, token_hash, attempts, expired(0/1)} hoac null. */
    public Object[] findActiveToken(int accountId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT TOP 1 token_id, token_hash, attempts, CASE WHEN expires_at < SYSDATETIME() THEN 1 ELSE 0 END AS expired " +
                "FROM ACCOUNT_TOKEN WHERE account_id=? AND used_at IS NULL ORDER BY token_id DESC")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4)} : null;
            }
        }
    }
    public void addAttempt(int tokenId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT_TOKEN SET attempts=attempts+1 WHERE token_id=?")) {
            ps.setInt(1, tokenId); ps.executeUpdate();
        }
    }

    /** Dùng OTP mới nhất còn hiệu lực cho cả xác thực và đặt lại mật khẩu. */
    public void consumeToken(int tokenId) throws SQLException { markTokenUsed(tokenId); }

    public void markTokenUsed(int tokenId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT_TOKEN SET used_at=SYSDATETIME() WHERE token_id=?")) {
            ps.setInt(1, tokenId); ps.executeUpdate();
        }
    }

    /** Thong ke thuc te cua ung vien: {don ung tuyen, da phong van, danh gia ky nang, du an da luu, chung chi}. */
    public int[] getProfileStats(int candidateId) throws SQLException {
        int[] stats = new int[]{0, 0, 0, 0, 0};
        String sql =
                "SELECT " +
                "(SELECT COUNT(*) FROM APPLICATION WHERE candidate_id = ?) AS app_cnt, " +
                "(SELECT COUNT(DISTINCT a.application_id) FROM APPLICATION a " +
                " LEFT JOIN INTERVIEW i ON i.application_id = a.application_id " +
                " WHERE a.candidate_id = ? AND (a.status = 'INTERVIEW' OR i.status IN ('SCHEDULED', 'DONE'))) AS int_cnt, " +
                "0 AS eval_cnt, " +
                "(SELECT COUNT(*) FROM CANDIDATE_EXPERIENCE WHERE candidate_id = ?) AS exp_cnt, " +
                "(SELECT COUNT(*) FROM CANDIDATE_CERTIFICATE WHERE candidate_id = ?) AS cert_cnt";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, candidateId);
            ps.setInt(3, candidateId);
            ps.setInt(4, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats[0] = rs.getInt("app_cnt");
                    stats[1] = rs.getInt("int_cnt");
                    stats[2] = rs.getInt("eval_cnt");
                    stats[3] = rs.getInt("exp_cnt");
                    stats[4] = rs.getInt("cert_cnt");
                }
            }
        }
        return stats;
    }

    public List<Map<String, Object>> listExperiences(int candidateId) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        String sql = "SELECT exp_id, milestone_date, duration, role_title, description, project_link, files_json " +
                     "FROM CANDIDATE_EXPERIENCE WHERE candidate_id = ? ORDER BY milestone_date DESC, exp_id DESC";
        Gson gson = new Gson();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("expId", rs.getInt("exp_id"));
                    row.put("milestoneDate", rs.getDate("milestone_date"));
                    row.put("duration", rs.getString("duration"));
                    row.put("roleTitle", rs.getString("role_title"));
                    row.put("description", rs.getString("description"));
                    row.put("projectLink", rs.getString("project_link"));
                    String fJson = rs.getString("files_json");
                    List<?> files = (fJson != null && !fJson.isEmpty()) ? gson.fromJson(fJson, List.class) : Collections.emptyList();
                    row.put("files", files != null ? files : Collections.emptyList());
                    out.add(row);
                }
            }
        }
        return out;
    }

    public void insertExperience(int candidateId, java.sql.Date milestoneDate, String duration,
                                 String roleTitle, String description, String projectLink, String filesJson) throws SQLException {
        String sql = "INSERT INTO CANDIDATE_EXPERIENCE(candidate_id, milestone_date, duration, role_title, description, project_link, files_json) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setDate(2, milestoneDate);
            ps.setString(3, duration);
            if (roleTitle == null || roleTitle.isEmpty()) ps.setNull(4, Types.NVARCHAR); else ps.setString(4, roleTitle);
            ps.setString(5, description);
            if (projectLink == null || projectLink.isEmpty()) ps.setNull(6, Types.NVARCHAR); else ps.setString(6, projectLink);
            if (filesJson == null || filesJson.isEmpty()) ps.setNull(7, Types.NVARCHAR); else ps.setString(7, filesJson);
            ps.executeUpdate();
        }
    }

    public void deleteExperience(int candidateId, int expId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM CANDIDATE_EXPERIENCE WHERE exp_id = ? AND candidate_id = ?")) {
            ps.setInt(1, expId);
            ps.setInt(2, candidateId);
            ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> listCertificates(int candidateId) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        String sql = "SELECT cert_id, name, issuer, issue_date, file_name, file_url " +
                     "FROM CANDIDATE_CERTIFICATE WHERE candidate_id = ? ORDER BY issue_date DESC, cert_id DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("certId", rs.getInt("cert_id"));
                    row.put("name", rs.getString("name"));
                    row.put("issuer", rs.getString("issuer"));
                    row.put("issueDate", rs.getDate("issue_date"));
                    row.put("fileName", rs.getString("file_name"));
                    row.put("fileUrl", rs.getString("file_url"));
                    out.add(row);
                }
            }
        }
        return out;
    }

    public void insertCertificate(int candidateId, String name, String issuer, java.sql.Date issueDate,
                                  String fileName, String fileUrl) throws SQLException {
        String sql = "INSERT INTO CANDIDATE_CERTIFICATE(candidate_id, name, issuer, issue_date, file_name, file_url) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setString(2, name);
            ps.setString(3, issuer);
            if (issueDate == null) ps.setNull(4, Types.DATE); else ps.setDate(4, issueDate);
            if (fileName == null || fileName.isEmpty()) ps.setNull(5, Types.NVARCHAR); else ps.setString(5, fileName);
            if (fileUrl == null || fileUrl.isEmpty()) ps.setNull(6, Types.NVARCHAR); else ps.setString(6, fileUrl);
            ps.executeUpdate();
        }
    }

    public void deleteCertificate(int candidateId, int certId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM CANDIDATE_CERTIFICATE WHERE cert_id = ? AND candidate_id = ?")) {
            ps.setInt(1, certId);
            ps.setInt(2, candidateId);
            ps.executeUpdate();
        }
    }
}
