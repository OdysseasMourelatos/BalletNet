package balletnet.models;

/**
 * Domain model representing a dance school secretary (mapped to the {@code secretaries} table).
 */
public class Secretary extends User {

    private int secretaryID;

    /**
     * Constructs a {@code Secretary} user instance.
     *
     * @param userID      the base user identifier
     * @param username    the login username
     * @param password    the account password
     * @param firstName   the secretary's first name
     * @param lastName    the secretary's last name
     * @param email       the secretary's email address
     * @param secretaryID the unique secretary identifier
     */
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

    /**
     * Returns the formatted secretary code (e.g. {@code #SEC-01}).
     *
     * @return formatted secretary code string
     */
    public String getFormattedSecretaryCode() {
        return String.format("#SEC-%02d", this.secretaryID);
    }
}