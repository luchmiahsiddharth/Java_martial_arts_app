package Code;

public class FacilityIssue {

    private String issueId;
    private String issueTitle;
    private String issueDescription;
    private String instructorFirstName;
    private String instructorLastName;
    private String status;

    public FacilityIssue() {
    }

    public FacilityIssue(String issueId, String issueTitle, String issueDescription,
                         String instructorFirstName, String instructorLastName, String status) {
        this.issueId = issueId;
        this.issueTitle = issueTitle;
        this.issueDescription = issueDescription;
        this.instructorFirstName = instructorFirstName;
        this.instructorLastName = instructorLastName;
        this.status = status;
    }

    public String getIssueId() {
        return issueId;
    }

    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }

    public String getIssueTitle() {
        return issueTitle;
    }

    public void setIssueTitle(String issueTitle) {
        this.issueTitle = issueTitle;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getInstructorFirstName() {
        return instructorFirstName;
    }

    public void setInstructorFirstName(String instructorFirstName) {
        this.instructorFirstName = instructorFirstName;
    }

    public String getInstructorLastName() {
        return instructorLastName;
    }

    public void setInstructorLastName(String instructorLastName) {
        this.instructorLastName = instructorLastName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}