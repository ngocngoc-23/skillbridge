package vn.skillbridge.dao;

import java.sql.*;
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
}
