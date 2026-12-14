package vn.skillbridge.model;

import java.util.ArrayList;
import java.util.List;

public class MatchResult {
    private int jobId, criteriaVersion; private double total; private boolean computed; private String message;
    private List<CriterionScore> details = new ArrayList<>();
    public int getJobId() { return jobId; } public void setJobId(int v) { jobId = v; }
    public int getCriteriaVersion() { return criteriaVersion; } public void setCriteriaVersion(int v) { criteriaVersion = v; }
    public double getTotal() { return total; } public void setTotal(double v) { total = v; }
    /** false neu tin khong du dieu kien de tinh diem (chua co tieu chi / tong trong so != 100). */
    public boolean isComputed() { return computed; } public void setComputed(boolean v) { computed = v; }
    public String getMessage() { return message; } public void setMessage(String v) { message = v; }
    public List<CriterionScore> getDetails() { return details; } public void setDetails(List<CriterionScore> v) { details = v; }
    public int getPercent() { return Math.max(0, Math.min(100, (int) Math.round(total))); }
}
