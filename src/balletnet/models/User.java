package balletnet.models;

/**
 * Abstract base domain model representing a system user (mapped to the {@code users} table).
 * Specialized roles ({@link Secretary}, {@link Teacher}, {@link Student}) inherit common
 * identity, authentication, and contact fields from this class.
 */
public abstract class User {
    protected int userID;
    protected String username;
    protected String password;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected Role role;

    /**
     * Constructs a {@code User} with all common profile and authentication attributes.
     *
     * @param userID    the unique user identifier
     * @param username  the login username
     * @param password  the user password (may be {@code null} when masked in read views)
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param email     the user's email address
     * @param role      the user's {@link Role}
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

    /**
     * Returns the formatted user code (e.g. {@code U01}).
     *
     * @return formatted user identifier string
     */
    public String getFormattedUserCode() {
        return String.format("U%02d", this.userID);
    }

    /**
     * Returns the user's full display name.
     *
     * @return concatenation of first name and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the two-letter initials of the user's full name for UI avatars.
     *
     * @return two-character initials string
     */
    public String getInitials() {
        return "" + firstName.charAt(0) + lastName.charAt(0);
    }
}
