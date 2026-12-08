package vn.skillbridge.dao;

import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Criterion;
import vn.skillbridge.util.DBUtil;

public class CriterionDAO {
    public List<Criterion> listByJob(int jobId, int version) throws SQLException {
        List<Criterion> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT cr.skill_id, s.name, cr.required_level, cr.weight FROM CRITERION cr JOIN SKILL s ON s.skill_id=cr.skill_id " +
                "WHERE cr.job_id=? AND cr.version_no=? ORDER BY cr.weight DESC, s.name")) {
            ps.setInt(1, jobId); ps.setInt(2, version);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Criterion k = new Criterion();
                    k.setSkillId(rs.getInt(1)); k.setSkillName(rs.getString(2)); k.setRequiredLevel(rs.getInt(3)); k.setWeight(rs.getDouble(4));
                    out.add(k);
                }
            }
        }
        return out;
    }
}
