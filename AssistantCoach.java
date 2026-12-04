import java.time.LocalDate;

public class AssistantCoach extends Coach {
    private String specialty;

    public AssistantCoach() {
        super();
        this.specialty = "General";
    }

        
    public AssistantCoach(String name, char gender, String nationality, double heightInCm, double weightInKg, LocalDate dateOfBirth, int yearsExperience,
                          Team team, String specialty) {
        super(name, gender, nationality, heightInCm, weightInKg, dateOfBirth);
        setYearsExperience(yearsExperience);
        setTeam(team);
        this.specialty = "General";
        setSpecialty(specialty);
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        if (specialty == null || specialty.trim().isEmpty()) {
            System.out.println("Specialty cannot be empty.");
        } else {
            this.specialty = specialty.trim();
        }
    }

    public void displayInfo() {
        super.displayInfo();
        System.out.println("Specialty: " + specialty);
    }

    @Override
    public String getRole() {
        return "Assistant Coach";
    }
}