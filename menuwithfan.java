import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {
    private static final String ADMIN_PASSCODE = "AFA2026";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        League mensLeague = new League("AFA Men's Division");
        League womensLeague = new League("AFA Women's Division");

        int roleChoice;
        do {
            System.out.println("\n===============================");
            System.out.println("   AFA LEAGUE MANAGER SYSTEM");
            System.out.println("===============================");
            System.out.println("1. Fan");
            System.out.println("2. Admin");
            System.out.println("0. Exit");
            System.out.print("Select role: ");

            roleChoice = readInt(scanner);

            switch (roleChoice) {
                case 1:
                    fanMenu(scanner, mensLeague, womensLeague);
                    break;
                case 2:
                    System.out.print("Enter Admin passcode: ");
                    String code = scanner.nextLine().trim();
                    if (code.equals(ADMIN_PASSCODE)) {
                        adminMenu(scanner, mensLeague, womensLeague);
                    } else {
                        System.out.println("Invalid passcode. Returning to main menu.");
                    }
                    break;
                case 0:
                    System.out.println("Exiting AFA League Manager. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0, 1, or 2.");
            }
        } while (roleChoice != 0);

        scanner.close();
    }

    public static void adminMenu(Scanner scanner, League mensLeague, League womensLeague) {
        int choice;
        do {
            System.out.println("\n--- ADMINISTRATOR MENU ---");
            System.out.println("1. Add Team");
            System.out.println("2. Add Player");
            System.out.println("3. Remove Player");
            System.out.println("4. Transfer Player");
            System.out.println("5. Create Fixture");
            System.out.println("6. Update Fixture");
            System.out.println("7. Record Match Result");
            System.out.println("0. Back to Role Selection");
            System.out.print("Choose an action: ");

            choice = readInt(scanner);

            if (choice >= 1 && choice <= 7) {
                League selectedLeague = selectDivision(scanner, mensLeague, womensLeague);
                if (selectedLeague == null) {
                    continue;
                }

                switch (choice) {
                    case 1:
                        handleAddTeam(scanner, selectedLeague);
                        break;
                    case 2:
                        handleAddPlayer(scanner, selectedLeague);
                        break;
                    case 3:
                        handleRemovePlayer(scanner, selectedLeague);
                        break;
                    case 4:
                        handleTransferPlayer(scanner, selectedLeague);
                        break;
                    case 5:
                        handleCreateFixture(scanner, selectedLeague);
                        break;
                    case 6:
                        handleUpdateFixture(scanner, selectedLeague);
                        break;
                    case 7:
                        handleRecordMatchResult(scanner, selectedLeague);
                        break;
                }
            } else if (choice != 0) {
                System.out.println("Invalid option. Please select 0 - 7.");
            }
        } while (choice != 0);
    }

    public static void fanMenu(Scanner scanner, League mensLeague, League womensLeague) {
        int choice;
        do {
            System.out.println("\n--- FAN MENU ---");
            System.out.println("1. View League Table");
            System.out.println("2. View Fixtures");
            System.out.println("3. View League Stats");
            System.out.println("4. View a Team's Stats");
            System.out.println("5. View a Team's Players");
            System.out.println("0. Back to Role Selection");
            System.out.print("Choose an action: ");

            choice = readInt(scanner);

            if (choice >= 1 && choice <= 5) {
                League selectedLeague = selectDivision(scanner, mensLeague, womensLeague);
                if (selectedLeague == null) {
                    continue;
                }

                switch (choice) {
                    case 1:
                        selectedLeague.displayLeagueTable();
                        break;
                    case 2:
                        selectedLeague.displayFixtures();
                        break;
                    case 3:
                        selectedLeague.displayLeagueStats();
                        break;
                    case 4:
                        handleViewTeamStats(scanner, selectedLeague);
                        break;
                    case 5:
                        handleViewTeamPlayers(scanner, selectedLeague);
                        break;
                }
            } else if (choice != 0) {
                System.out.println("Invalid option. Please select 0 - 5.");
            }
        } while (choice != 0);
    }

    public static League selectDivision(Scanner scanner, League mensLeague, League womensLeague) {
        System.out.println("Select Division: 1. Men's  |  2. Women's");
        System.out.print("Division: ");
        int div = readInt(scanner);
        if (div == 1) return mensLeague;
        if (div == 2) return womensLeague;
        System.out.println("Invalid division selected.");
        return null;
    }

    public static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.nextLine();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private static void handleAddTeam(Scanner scanner, League league) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
        System.out.print("Enter year founded: ");
        int yearFounded = readInt(scanner);
        System.out.println("Team '" + teamName + "' (" + yearFounded + ") ready to add to " + league.getName());
    }

    private static void handleAddPlayer(Scanner scanner, League league) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
    }

    private static void handleRemovePlayer(Scanner scanner, League league) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
    }

    private static void handleTransferPlayer(Scanner scanner, League league) {
        System.out.print("Enter source team name: ");
        String fromTeamName = scanner.nextLine().trim();
        System.out.print("Enter destination team name: ");
        String toTeamName = scanner.nextLine().trim();
    }

    private static void handleCreateFixture(Scanner scanner, League league) {
        System.out.print("Enter home team name: ");
        String homeName = scanner.nextLine().trim();
        System.out.print("Enter away team name: ");
        String awayName = scanner.nextLine().trim();
    }

    private static void handleUpdateFixture(Scanner scanner, League league) {
    }

    private static void handleRecordMatchResult(Scanner scanner, League league) {
    }

    // ---------- FAN HELPERS ----------
    private static Team findTeam(League league, String teamName) {
        Team[] teams = league.getTeams();
        if (teams == null) {
            return null;
        }
        for (int i = 0; i < teams.length; i++) {
            if (teams[i] != null && teams[i].getName().equalsIgnoreCase(teamName)) {
                return teams[i];
            }
        }
        return null;
    }

    private static void handleViewTeamStats(Scanner scanner, League league) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
        Team team = findTeam(league, teamName);
        if (team == null) {
            System.out.println("Team not found.");
        } else {
            team.displayStats();
        }
    }

    private static void handleViewTeamPlayers(Scanner scanner, League league) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
        Team team = findTeam(league, teamName);
        if (team == null) {
            System.out.println("Team not found.");
            return;
        }
        if (team.getPlayerCount() == 0) {
            System.out.println("This team has no players yet.");
            return;
        }
        Player[] players = team.getPlayers();
        for (int i = 0; i < team.getPlayerCount(); i++) {
            players[i].displayStats();
        }
    }
}
