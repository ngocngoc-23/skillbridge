package vn.skillbridge.dao;

import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Job;
import vn.skillbridge.util.DBUtil;

public class JobDAO {
    private static final String BASE =
        "SELECT j.*, c.name AS company_name, c.is_verified AS company_verified, i.name AS industry_name, l.name AS location_name, " +
        "DATEDIFF(DAY, CAST(GETDATE() AS DATE), j.deadline) AS days_left " +
        "FROM JOB j JOIN COMPANY c ON c.company_id=j.company_id JOIN INDUSTRY i ON i.id=j.industry_id JOIN LOCATION l ON l.id=j.location_id ";
    /** Chi tin dang mo va chua het han. */
    private static final String OPEN_COND = "j.status='OPEN' AND j.deadline >= CAST(GETDATE() AS DATE) ";

    private Job map(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setId(rs.getInt("job_id")); j.setCriteriaVersion(rs.getInt("criteria_version"));
        j.setIndustryId(rs.getInt("industry_id"));
        j.setTitle(rs.getString("title")); j.setDescription(rs.getString("description"));
        j.setRequirements(rs.getString("requirements")); j.setBenefits(rs.getString("benefits"));
        j.setWorkAddress(rs.getString("work_address")); j.setWorkType(rs.getString("work_type"));
        j.setCompanyName(rs.getString("company_name")); j.setCompanyVerified(rs.getBoolean("company_verified"));
        j.setIndustryName(rs.getString("industry_name")); j.setLocationName(rs.getString("location_name"));
        int mn = rs.getInt("salary_min"); j.setSalaryMin(rs.wasNull() ? null : mn);
        int mx = rs.getInt("salary_max"); j.setSalaryMax(rs.wasNull() ? null : mx);
        j.setNegotiable(rs.getBoolean("is_negotiable")); j.setDeadline(rs.getDate("deadline")); j.setDaysLeft(rs.getLong("days_left"));
        return j;
    }

    private void loadSkillNames(Connection c, List<Job> jobs) throws SQLException {
        if (jobs.isEmpty()) return;
        Map<Integer, Job> byId = new HashMap<>();
        for (Job j : jobs) byId.put(j.getId(), j);
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT cr.job_id, s.name FROM CRITERION cr JOIN SKILL s ON s.skill_id=cr.skill_id " +
                "JOIN JOB j ON j.job_id=cr.job_id AND j.criteria_version=cr.version_no ORDER BY cr.weight DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Job j = byId.get(rs.getInt(1));
                if (j != null) j.getSkillNames().add(rs.getString(2));
            }
        }
    }

    public List<Job> search(String keyword, Integer industryId, Integer locationId, Integer minSalary, String skill) throws SQLException {
        return search(keyword, industryId, locationId, minSalary, null, false, skill);
    }

    public List<Job> search(String keyword, Integer industryId, Integer locationId, Integer minSalary, Integer maxSalary, String skill) throws SQLException {
        return search(keyword, industryId, locationId, minSalary, maxSalary, false, skill);
    }

    /** keyword tim trong tieu de, loai hinh cong viec, ten cong ty va ten ky nang cua tieu chi. */
    public List<Job> search(String keyword, Integer industryId, Integer locationId, Integer minSalary, Integer maxSalary, boolean negotiableOnly, String skill) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE).append("WHERE ").append(OPEN_COND);
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (j.title LIKE ? OR j.work_type LIKE ? OR c.name LIKE ? OR EXISTS (" +
                       "SELECT 1 FROM CRITERION cr JOIN SKILL s ON s.skill_id=cr.skill_id " +
                       "WHERE cr.job_id=j.job_id AND cr.version_no=j.criteria_version AND s.name LIKE ?)) ");
            String k = "%" + escape(keyword.trim()) + "%";
            args.add(k); args.add(k); args.add(k); args.add(k);
        }
        if (skill != null && !skill.isBlank()) {
            sql.append("AND EXISTS (SELECT 1 FROM CRITERION cr JOIN SKILL s ON s.skill_id=cr.skill_id " +
                       "WHERE cr.job_id=j.job_id AND cr.version_no=j.criteria_version AND s.name = ?) ");
            args.add(skill.trim());
        }
        if (industryId != null) { sql.append("AND j.industry_id=? "); args.add(industryId); }
        if (locationId != null) { sql.append("AND j.location_id=? "); args.add(locationId); }
        if (negotiableOnly) {
            sql.append("AND j.is_negotiable = 1 ");
        } else if (minSalary != null || maxSalary != null) {
            sql.append("AND (j.is_negotiable = 1 OR (1=1 ");
            if (minSalary != null) {
                sql.append("AND (j.salary_max IS NULL OR j.salary_max >= ?) ");
                args.add(minSalary);
            }
            if (maxSalary != null) {
                sql.append("AND (j.salary_min IS NULL OR j.salary_min <= ?) ");
                args.add(maxSalary);
            }
            sql.append(")) ");
        }
        sql.append("ORDER BY j.deadline ASC, j.job_id");
        return query(sql.toString(), args);
    }

    /** Tat ca tin dang mo (dung cho trang goi y), co the loc theo nganh. */
    public List<Job> listOpen(Integer industryId) throws SQLException {
        String sql = BASE + "WHERE " + OPEN_COND + (industryId != null ? "AND j.industry_id=? " : "") + "ORDER BY j.job_id";
        return query(sql, industryId != null ? Arrays.<Object>asList(industryId) : Collections.<Object>emptyList());
    }

    public Job findOpenById(int jobId) throws SQLException {
        List<Job> l = query(BASE + "WHERE " + OPEN_COND + "AND j.job_id=?", Arrays.<Object>asList(jobId));
        return l.isEmpty() ? null : l.get(0);
    }

    /** Danh sach viec lam ma ung vien da luu (ca con han va da het han). */
    public List<Job> listSavedByCandidate(int candidateId) throws SQLException {
        String sql = BASE +
                "JOIN SAVED_JOB sj ON sj.job_id = j.job_id " +
                "WHERE sj.candidate_id = ? " +
                "ORDER BY sj.saved_at DESC";
        return query(sql, Arrays.<Object>asList(candidateId));
    }

    public boolean isJobSaved(int candidateId, int jobId) throws SQLException {
        String sql = "SELECT 1 FROM SAVED_JOB WHERE candidate_id = ? AND job_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void saveJob(int candidateId, int jobId) throws SQLException {
        String sql = "IF NOT EXISTS (SELECT 1 FROM SAVED_JOB WHERE candidate_id = ? AND job_id = ?) " +
                     "INSERT INTO SAVED_JOB (candidate_id, job_id, saved_at) VALUES (?, ?, SYSDATETIME())";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            ps.setInt(3, candidateId);
            ps.setInt(4, jobId);
            ps.executeUpdate();
        }
    }

    public void unsaveJob(int candidateId, int jobId) throws SQLException {
        String sql = "DELETE FROM SAVED_JOB WHERE candidate_id = ? AND job_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            ps.executeUpdate();
        }
    }

    private List<Job> query(String sql, List<Object> args) throws SQLException {
        List<Job> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(map(rs)); }
            }
            loadSkillNames(c, out);
        }
        return out;
    }

    public Map<Integer, String> industries() throws SQLException { return dict("INDUSTRY"); }
    public Map<Integer, String> locations() throws SQLException { return dict("LOCATION"); }

    private Map<Integer, String> dict(String table) throws SQLException {
        Map<Integer, String> m = new LinkedHashMap<>();
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT id, name FROM " + table + " ORDER BY name")) {
            while (rs.next()) m.put(rs.getInt(1), rs.getString(2));
        }
        return m;
    }

    private static String escape(String s) { return s.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]"); }
}