package Code;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class AttendanceRecord {
    public static final String PRESENT = "PRESENT";
    public static final String LATE = "LATE";
    public static final String ABSENT = "ABSENT";
    public static final String[] STATUSES = {PRESENT, LATE, ABSENT};
    
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final int MAX_REMARKS = 100;
    
    private String attendanceId;
    private String classId;
    private String username;
    private String status;
    private String remarks;
    private String recordedBy;
    private String recordedAt;
    
    public AttendanceRecord(String attendanceId, String classId, String username,
                            String status, String remarks, String recordedBy, LocalDateTime recordedAt){
        this.attendanceId = attendanceId;
        this.classId = classId;
        this.username = username;
        this.recordedBy = recordedBy;
        this.recordedAt = recordedAt.format(TIME_FORMAT);
        setResult(status, remarks);
    }
    
    //update
    public void correct(String newStatus, String newRemarks, 
                        String officerUsername, LocalDateTime when){
        setResult(newStatus, newRemarks);
        this.recordedBy = officerUsername;
        this.recordedAt = when.format(TIME_FORMAT);
    }
    
    //validation 
    private void setResult(String newStatus, String newRemarks){
        if (!isValidStatus(newStatus)){
            throw new IllegalArgumentException("Status must be PRESENT, LATE or ABSENT");
        }
        String cleaned = (newRemarks == null) ? "" : newRemarks.trim();
        if (cleaned.length() > MAX_REMARKS){
            throw new IllegalArgumentException("Remarks must be "+ MAX_REMARKS + " characters or fewer");
            
        }
        this.status = newStatus.trim().toUpperCase();
        this.remarks = cleaned;
    }
    
    //true if the text matches one of the three status 
    public static boolean isValidStatus(String text){
        if (text ==null){
            return false;
        }
        for(String s : STATUSES){
            if(s.equalsIgnoreCase(text.trim())){
                return true;
            }
        }
        return false;
    }
    public String getAttendanceId() {return attendanceId;}
    public String getClassId()      { return classId; }
    public String getUsername()     { return username; }
    public String getStatus()       { return status; }
    public String getRemarks()      { return remarks == null ? "" : remarks; }
    public String getRecordedBy()   { return recordedBy; }
    public String getRecordedAt()   { return recordedAt; }
}
