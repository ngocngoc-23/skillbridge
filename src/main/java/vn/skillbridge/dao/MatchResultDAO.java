package vn.skillbridge.dao;

import java.sql.*;
import vn.skillbridge.util.DBUtil;

public class MatchResultDAO {
    public void upsert(int candidateId, int jobId, int version, double total, String detailJson) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "MERGE MATCH_RESULT AS t USING (SELECT ? AS cid, ? AS jid) AS s ON t.candidate_id=s.cid AND t.job_id=s.jid " +
                "WHEN MATCHED THEN UPDATE SET criteria_version=?, total_score=?, detail_json=?, computed_at=SYSDATETIME() " +
                "WHEN NOT MATCHED THEN INSERT(candidate_id,job_id,criteria_version,total_score,detail_json) VALUES(s.cid,s.jid,?,?,?);")) {
            ps.setInt(1, candidateId); ps.setInt(2, jobId);
            ps.setInt(3, version); ps.setDouble(4, total); ps.setString(5, detailJson);
            ps.setInt(6, version); ps.setDouble(7, total); ps.setString(8, detailJson);
            ps.executeUpdate();
        }
    }
}
