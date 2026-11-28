package balletnet.models;

public class Secretary extends User {

    private int secretaryID;

    public Secretary(int userID, String username, String password, String firstName, String lastName, String email, int secretaryID) {
        super(userID, username, password, firstName, lastName, email, Role.SECRETARY);
        this.secretaryID = secretaryID;
    }

    public int getSecretaryID() { 
        return secretaryID; 
    }

    public void setSecretaryID(int secretaryID) {
        this.secretaryID = secretaryID; 
    }

    public String getFormattedSecretaryCode() {
        return String.format("#SEC-%02d", this.secretaryID);
    }
}