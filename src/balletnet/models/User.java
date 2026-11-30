package balletnet.models;

public abstract class User {
    protected int userID;
    protected String username;
    protected String password;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected Role role;

    /**
     * Full constuctor
     *   
     * @param userID
     * @param username
     * @param password
     * @param firstName
     * @param lastName
     * @param email
     * @param role
     */
    public User(int userID, String username, String password, String firstName, String lastName, String email, Role role) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getFormattedUserCode() {
        return String.format("U%02d", this.userID);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        return "" + firstName.charAt(0) + lastName.charAt(0);
    }
}
