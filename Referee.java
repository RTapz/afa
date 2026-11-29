import java.time.LocalDate;

public class Referee extends Person {

    // Referee attributes
    private int gamesOfficiated;
    private int cardsGiven;
    private String role;   // e.g. "Main Referee", "Assistant Referee", "Fourth Official"

    // Default constructor
    public Referee() {
        super();
    }

    // Parameterized constructor
    public Referee(String name, char gender, String nationality,
                   double heightInCm, double weightInKg, LocalDate dateOfBirth,
                   String role) {
        super(name, gender, nationality, heightInCm, weightInKg, dateOfBirth);
        setRole(role);
        this.gamesOfficiated = 0;   // a new referee starts with no games or cards
        this.cardsGiven = 0;
    }

    // Getters
    public int getGamesOfficiated() {
        return gamesOfficiated;
    }

    public int getCardsGiven() {
        return cardsGiven;
    }

    // Overrides Person.getRole(): returns the referee's role for the game
    @Override
    public String getRole() {
        return role;
    }

    // Setters
    public final void setGamesOfficiated(int gamesOfficiated) {
        if (gamesOfficiated < 0) {
            throw new IllegalArgumentException("Games officiated cannot be negative");
        }
        this.gamesOfficiated = gamesOfficiated;
    }

    public final void setCardsGiven(int cardsGiven) {
        if (cardsGiven < 0) {
            throw new IllegalArgumentException("Cards given cannot be negative");
        }
        this.cardsGiven = cardsGiven;
    }

    public final void setRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role cannot be empty");
        }
        this.role = role;
    }

    // Records one officiated game and the cards shown in it
    public void logGame(int cards) {
        if (cards < 0) {
            throw new IllegalArgumentException("Cards cannot be negative");
        }
        gamesOfficiated++;
        cardsGiven += cards;
    }
}