package vn.skillbridge.dao;

import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Skill;
import vn.skillbridge.util.DBUtil;

public class SkillDAO {
    /** Toan bo danh muc ky nang, kem muc cua ung vien (null neu chua khai bao). */
    public List<Skill> listWithLevels(int candidateId) throws SQLException {
        List<Skill> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT s.skill_id, s.name, cs.skill_level FROM SKILL s " +
                "LEFT JOIN CAND_SKILL cs ON cs.skill_id=s.skill_id AND cs.candidate_id=? ORDER BY s.name")) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int lv = rs.getInt(3); Integer level = rs.wasNull() ? null : lv;
                    out.add(new Skill(rs.getInt(1), rs.getString(2), level));
                }
            }
        }
        return out;
    }
    /** levels: skillId -> muc (0..5); muc null = xoa khai bao (tro ve "chua co du lieu"). */
    public void saveLevels(int candidateId, Map<Integer, Integer> levels) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement del = c.prepareStatement("DELETE FROM CAND_SKILL WHERE candidate_id=? AND skill_id=?");
                 PreparedStatement mrg = c.prepareStatement(
                    "MERGE CAND_SKILL AS t USING (SELECT ? AS cid, ? AS sid) AS s ON t.candidate_id=s.cid AND t.skill_id=s.sid " +
                    "WHEN MATCHED THEN UPDATE SET skill_level=? WHEN NOT MATCHED THEN INSERT(candidate_id,skill_id,skill_level) VALUES(s.cid,s.sid,?);")) {
                for (Map.Entry<Integer, Integer> e : levels.entrySet()) {
                    if (e.getValue() == null) { del.setInt(1, candidateId); del.setInt(2, e.getKey()); del.executeUpdate(); }
                    else { mrg.setInt(1, candidateId); mrg.setInt(2, e.getKey()); mrg.setInt(3, e.getValue()); mrg.setInt(4, e.getValue()); mrg.executeUpdate(); }
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    /** skillId -> level cua ung vien (chi cac ky nang da khai bao). */
    public Map<Integer, Integer> levelMap(int candidateId) throws SQLException {
        Map<Integer, Integer> m = new HashMap<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id, skill_level FROM CAND_SKILL WHERE candidate_id=?")) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) m.put(rs.getInt(1), rs.getInt(2)); }
        }
        return m;
    }
}
