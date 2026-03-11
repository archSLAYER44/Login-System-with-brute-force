// Abstract layer for authentication according to requirement
public abstract class BaseAuth {
    // Declares the abstract authentication method
    public abstract boolean authenticate(String username, String password);
}
