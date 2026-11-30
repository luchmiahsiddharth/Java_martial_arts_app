
package Code;
public class Student extends User{
    
    public Student(String username, String firstName, String lastName, String dateJoined, String email, String birthDate, String loginPassword, String role) {
        super(username, firstName, lastName, dateJoined, email, birthDate, loginPassword, role);
    }

    @Override
    public void dashboard() {
        String[] args = null;
        StudentDashboard.main(args);
    }
}

