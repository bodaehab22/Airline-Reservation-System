public class Passenger {
    private String name;
    private String email;

public Passenger(String name, String email) throws InvalidInputException {
    if (name == null || !name.trim().matches("[\\p{L} ]{2,}"))
        throw new InvalidInputException("Invalid name (letters only, at least 2 characters)");
    if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
        throw new InvalidInputException("Invalid email");
    this.name = name.trim();
    this.email = email.trim();
}
    public String getName() { return name; }
    public String getEmail() { return email; }
}
