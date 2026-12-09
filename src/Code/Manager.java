package Code;

public class Manager extends User {

    public Manager(String username, String firstName, String lastName,
            String dateJoined, String email, String birthDate,
            String loginPassword, String role) {

        super(username, firstName, lastName, dateJoined, email,
                birthDate, loginPassword, role);
    }

    @Override
    public void dashboard() {
        java.awt.EventQueue.invokeLater(() ->
            new ManagerDashboard().setVisible(true)
        );
    }
}