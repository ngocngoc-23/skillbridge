package vn.skillbridge.model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Job {
    private int id, criteriaVersion, industryId; private String title, description, requirements, benefits, workAddress, workType;
    private String companyName, industryName, locationName;
    private Integer salaryMin, salaryMax; private boolean negotiable; private Date deadline; private long daysLeft;
    private List<String> skillNames = new ArrayList<>();
    private MatchResult match;
    public int getId() { return id; } public void setId(int v) { id = v; }
    public int getCriteriaVersion() { return criteriaVersion; } public void setCriteriaVersion(int v) { criteriaVersion = v; }
    public int getIndustryId() { return industryId; } public void setIndustryId(int v) { industryId = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public String getRequirements() { return requirements; } public void setRequirements(String v) { requirements = v; }
    public String getBenefits() { return benefits; } public void setBenefits(String v) { benefits = v; }
    public String getWorkAddress() { return workAddress; } public void setWorkAddress(String v) { workAddress = v; }
    public String getWorkType() { return workType; } public void setWorkType(String v) { workType = v; }
    public String getCompanyName() { return companyName; } public void setCompanyName(String v) { companyName = v; }
    public String getIndustryName() { return industryName; } public void setIndustryName(String v) { industryName = v; }
    public String getLocationName() { return locationName; } public void setLocationName(String v) { locationName = v; }
    public Integer getSalaryMin() { return salaryMin; } public void setSalaryMin(Integer v) { salaryMin = v; }
    public Integer getSalaryMax() { return salaryMax; } public void setSalaryMax(Integer v) { salaryMax = v; }
    public boolean isNegotiable() { return negotiable; } public void setNegotiable(boolean v) { negotiable = v; }
    public Date getDeadline() { return deadline; } public void setDeadline(Date v) { deadline = v; }
    public long getDaysLeft() { return daysLeft; } public void setDaysLeft(long v) { daysLeft = v; }
    public List<String> getSkillNames() { return skillNames; }
    public MatchResult getMatch() { return match; } public void setMatch(MatchResult v) { match = v; }
    private boolean companyVerified;
    public boolean isCompanyVerified() { return companyVerified; } public void setCompanyVerified(boolean v) { companyVerified = v; }
    private static List<String> lines(String t) {
        List<String> out = new ArrayList<>();
        if (t != null) for (String x : t.split("\\r?\\n")) if (!x.trim().isEmpty()) out.add(x.trim());
        return out;
    }
    public List<String> getDescriptionLines() { return lines(description); }
    public List<String> getRequirementLines() { return lines(requirements); }
    public List<String> getBenefitLines() { return lines(benefits); }
    public String getInitials() {
        if (companyName == null || companyName.isEmpty()) return "?";
        StringBuilder b = new StringBuilder();
        for (String w : companyName.split("\\s+")) { if (!w.isEmpty() && b.length() < 2) b.append(Character.toUpperCase(w.charAt(0))); }
        return b.toString();
    }
    public String getSalaryText() {
        if (negotiable || salaryMin == null || salaryMax == null) return "Thỏa thuận";
        return salaryMin + " - " + salaryMax + " triệu";
    }
}
