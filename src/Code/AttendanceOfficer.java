package Code;
public class AttendanceOfficer extends User {

    public AttendanceOfficer(String username, String firstName, String lastName, String dateJoined,
                             String email, String birthDate, String loginPassword, String role) {
        // pass everything to the User constructor - User stores these fields
        super(username, firstName, lastName, dateJoined, email, birthDate, loginPassword, role);
    }

    public String getFullName() {
        return getFirstName() + " " + getLastName();
    }

     /**
     * Each role opens its own menu after login.
     * LoginPage only calls dashboard() - Java runs this version for an Attendance Officer (polymorphism).
     */
    @Override
    public void dashboard() {
        AttendanceOfficerDashboard.main(null);
    }
}
