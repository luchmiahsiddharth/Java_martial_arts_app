package Code;

public class Facilities_officer extends User {

    public Facilities_officer(String username, String firstName, String lastName, String dateJoined,
                              String email, String birthDate, String loginPassword, String role) {
        super(username, firstName, lastName, dateJoined, email, birthDate, loginPassword, role);
    }

    @Override
    public void dashboard() {
        String[] args = null;
        FacilitiesOfficerDashboard.main(args);
    }
}