package vn.skillbridge.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vn.skillbridge.model.Criterion;
import vn.skillbridge.util.DBUtil;

public class CriterionDAO {

    public List<Criterion> listByJob(int jobId, int version) throws SQLException {
        List<Criterion> out = new ArrayList<>();
        String sql =
                "SELECT cr.skill_id, s.name, cr.required_level, cr.weight " +
                "FROM CRITERION cr " +
                "JOIN SKILL s ON s.skill_id = cr.skill_id " +
                "WHERE cr.job_id = ? AND cr.version_no = ? " +
                "ORDER BY cr.weight DESC, s.name";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, version);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Criterion k = new Criterion();
                    k.setSkillId(rs.getInt(1));
                    k.setSkillName(rs.getString(2));
                    k.setRequiredLevel(rs.getInt(3));
                    k.setWeight(rs.getDouble(4));
                    out.add(k);
                }
            }
        }
        return out;
    }

    /**
     * Lấy danh sách tiêu chí của nhiều job đang mở theo (job_id, criteria_version)
     * để tránh truy vấn lặp nhiều lần khi tính điểm gợi ý việc làm.
     */
    public Map<Integer, List<Criterion>> mapByOpenJobs() throws SQLException {
        Map<Integer, List<Criterion>> map = new HashMap<>();
        String sql =
                "SELECT cr.job_id, cr.skill_id, s.name, cr.required_level, cr.weight " +
                "FROM CRITERION cr " +
                "JOIN JOB j ON j.job_id = cr.job_id AND j.criteria_version = cr.version_no " +
                "JOIN SKILL s ON s.skill_id = cr.skill_id " +
                "WHERE j.status = 'OPEN' " +
                "ORDER BY cr.job_id ASC, cr.weight DESC, s.name";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int jobId = rs.getInt(1);
                Criterion k = new Criterion();
                k.setSkillId(rs.getInt(2));
                k.setSkillName(rs.getString(3));
                k.setRequiredLevel(rs.getInt(4));
                k.setWeight(rs.getDouble(5));
                map.computeIfAbsent(jobId, id -> new ArrayList<>()).add(k);
            }
        }
        return map;
    }
}