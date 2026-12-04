import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final String ADMIN_PASSCODE = "AFA2026";

    private static final String DATA_FOLDER = "data";

    private static final int MIN_SQUAD = 11;
    private static final int MAX_SQUAD = 25;

    // saving is switched off if the files could not be loaded
    private static boolean dataLoaded = false;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        League mensLeague = new League("AFA Men's Division");
        League womensLeague = new League("AFA Women's Division");

        dataLoaded = DataManager.loadAll(DATA_FOLDER, mensLeague, womensLeague);
        if (!dataLoaded) {
            System.out.println("Starting with empty leagues. Changes will NOT be saved.");
        }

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

                // the division decides the gender of new players
                char divisionGender = 'M';
                League otherLeague = womensLeague;
                if (selectedLeague == womensLeague) {
                    divisionGender = 'F';
                    otherLeague = mensLeague;
                }

                switch (choice) {
                    case 1:
                        handleAddTeam(scanner, selectedLeague, otherLeague);
                        break;
                    case 2:
                        handleAddPlayer(scanner, selectedLeague, divisionGender);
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

                // save after every admin action
                saveData(mensLeague, womensLeague);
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

    // Admin helpers

    private static void handleAddTeam(Scanner scanner, League league, League otherLeague) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
        System.out.print("Enter year founded: ");
        int yearFounded = readInt(scanner);

        // team names must be unique across both divisions
        if (findTeam(league, teamName) != null || findTeam(otherLeague, teamName) != null) {
            System.out.println("A team called " + teamName + " already exists.");
            return;
        }

        try {
            Team team = new Team(teamName, yearFounded);

            // Team keeps the year as 0 if it refused it
            if (team.getYearFounded() != yearFounded) {
                System.out.println("Team not added.");
                return;
            }

            league.setTeams(new Team[]{team});

            // check the team was added, the league could be full
            if (findTeam(league, teamName) == null) {
                System.out.println("Team not added.");
                return;
            }
            System.out.println("Team '" + teamName + "' (" + yearFounded + ") added to " + league.getName()
                + ". Now add players to it.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add team: " + e.getMessage());
        }
    }

    private static void handleAddPlayer(Scanner scanner, League league, char gender) {
        System.out.print("Enter team name: ");
        String teamName = scanner.nextLine().trim();
        Team team = findTeam(league, teamName);
        if (team == null) {
            System.out.println("Team not found.");
            return;
        }
        if (team.getPlayerCount() >= MAX_SQUAD) {
            System.out.println("The squad is full (maximum " + MAX_SQUAD + " players).");
            return;
        }

        try {
            System.out.print("Enter player name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter nationality: ");
            String nationality = scanner.nextLine().trim();
            System.out.print("Enter height in cm: ");
            double height = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter weight in kg: ");
            double weight = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter date of birth (yyyy-mm-dd, for example 2003-05-21): ");
            LocalDate dateOfBirth = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("Enter position (Goalkeeper, Defender, Midfielder or Striker): ");
            String position = scanner.nextLine().trim();
            System.out.print("Enter jersey number (1 - 99): ");
            int jerseyNumber = readInt(scanner);

            if (position.isBlank()) {
                System.out.println("Position cannot be empty. Player not added.");
                return;
            }
            if (jerseyNumber < 1 || jerseyNumber > 99) {
                System.out.println("Jersey number must be between 1 and 99. Player not added.");
                return;
            }
            if (jerseyTaken(team, jerseyNumber)) {
                System.out.println("Jersey number " + jerseyNumber + " is already taken in " + team.getName()
                    + ". Player not added.");
                return;
            }

            Player player = new Player(name, gender, nationality, height, weight, dateOfBirth);
            player.setPosition(position);
            player.setJerseyNumber(jerseyNumber);

            team.addPlayers(new Player[]{player});
            player.setTeam(team);   
            System.out.println(name + " added to " + team.getName() + ".");

        } catch (NumberFormatException e) {
            System.out.println("Height and weight must be numbers. Player not added.");
        } catch (DateTimeParseException e) {
            System.out.println("Date of birth must be written like 2003-05-21. Player not added.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add player: " + e.getMessage());
        }
    }

    private static void handleRemovePlayer(Scanner scanner, League league) {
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

        TablePrinter.printSquad(team);
        System.out.print("Enter the name of the player to remove: ");
        Player player = findPlayer(team, scanner.nextLine().trim());
        if (player == null) {
            System.out.println("Player not found in this squad.");
            return;
        }

        // a squad needs at least 11 players and one goalkeeper
        if (team.getPlayerCount() == MIN_SQUAD) {
            System.out.println("A squad cannot have fewer than " + MIN_SQUAD + " players. Player not removed.");
            return;
        }
        if (isGoalkeeper(player) && countGoalkeepers(team) == 1) {
            System.out.println("A squad needs at least one goalkeeper. Player not removed.");
            return;
        }

        team.removePlayers(new Player[]{player});
        player.setTeam(null);
        System.out.println(player.getName() + " removed from " + team.getName() + ".");
    }

    private static void handleTransferPlayer(Scanner scanner, League league) {
        System.out.print("Enter source team name: ");
        String fromTeamName = scanner.nextLine().trim();
        System.out.print("Enter destination team name: ");
        String toTeamName = scanner.nextLine().trim();

        // both teams must be in this division
        Team from = findTeam(league, fromTeamName);
        Team to = findTeam(league, toTeamName);
        if (from == null || to == null) {
            System.out.println("Both teams must exist in the selected division.");
            return;
        }
        if (from == to) {
            System.out.println("The source and destination teams must be different.");
            return;
        }
        if (from.getPlayerCount() == 0) {
            System.out.println(from.getName() + " has no players to transfer.");
            return;
        }

        TablePrinter.printSquad(from);
        System.out.print("Enter the name of the player to transfer: ");
        Player player = findPlayer(from, scanner.nextLine().trim());
        if (player == null) {
            System.out.println("Player not found in " + from.getName() + ".");
            return;
        }

        // check the old squad stays valid and the new squad has room
        if (from.getPlayerCount() == MIN_SQUAD) {
            System.out.println(from.getName() + " would drop below " + MIN_SQUAD + " players. Transfer cancelled.");
            return;
        }
        if (isGoalkeeper(player) && countGoalkeepers(from) == 1) {
            System.out.println(from.getName() + " would have no goalkeeper. Transfer cancelled.");
            return;
        }
        if (to.getPlayerCount() >= MAX_SQUAD) {
            System.out.println(to.getName() + " already has " + MAX_SQUAD + " players. Transfer cancelled.");
            return;
        }

        // ask for a new jersey number if it is taken in the new team
        if (jerseyTaken(to, player.getJerseyNumber())) {
            System.out.print("Jersey number " + player.getJerseyNumber() + " is taken in " + to.getName()
                + ". Enter a new jersey number (1 - 99): ");
            int newNumber = readInt(scanner);
            if (newNumber < 1 || newNumber > 99 || jerseyTaken(to, newNumber)) {
                System.out.println("That jersey number cannot be used. Transfer cancelled.");
                return;
            }
            player.setJerseyNumber(newNumber);
        }

        league.transferPlayer(player, from, to);

        // check the transfer happened
        if (player.getTeam() == to) {
            System.out.println(player.getName() + " transferred from " + from.getName() + " to " + to.getName() + ".");
        }
    }

    private static void handleCreateFixture(Scanner scanner, League league) {
        System.out.print("Enter home team name: ");
        String homeName = scanner.nextLine().trim();
        System.out.print("Enter away team name: ");
        String awayName = scanner.nextLine().trim();

        Team home = findTeam(league, homeName);
        Team away = findTeam(league, awayName);
        if (home == null || away == null) {
            System.out.println("Both teams must exist in the selected division.");
            return;
        }
        if (home == away) {
            System.out.println("A team cannot play against itself.");
            return;
        }

        // check the fixture does not already exist
        Match[] fixtures = league.getFixtures();
        for (int i = 0; i < fixtures.length; i++) {
            Match existing = fixtures[i];
            if (existing != null && existing.getHomeTeam() == home && existing.getAwayTeam() == away) {
                System.out.println("That fixture already exists.");
                return;
            }
        }

        System.out.print("Enter the date and time (for example Sat 12 Dec 15:00), or press Enter for TBD: ");
        String schedule = scanner.nextLine().trim();

        Match match = new Match(schedule, home, away, null);
        league.createFixture(match);

        // check the match was added
        int slot = fixtureSlot(league, match);
        if (slot == -1) {
            System.out.println("Fixture not created.");
        } else {
            System.out.println("Fixture " + (slot + 1) + " created: " + home.getName() + " vs " + away.getName() + ".");
        }
    }

    private static void handleUpdateFixture(Scanner scanner, League league) {
        if (!hasFixtures(league)) {
            System.out.println("There are no fixtures to update.");
            return;
        }

        league.displayFixtures();
        System.out.print("Enter the fixture number to update: ");
        Match match = fixtureAt(league, readInt(scanner));
        if (match == null) {
            System.out.println("There is no fixture with that number.");
            return;
        }
        if (match.isPlayed()) {
            System.out.println("That match has already been played, so it cannot be changed.");
            return;
        }

        System.out.println("1. Change date and time");
        System.out.println("2. Assign a referee");
        System.out.print("Choose: ");
        int option = readInt(scanner);

        if (option == 1) {
            System.out.print("Enter the new date and time (for example Sat 12 Dec 15:00): ");
            String schedule = scanner.nextLine().trim();
            if (schedule.isBlank()) {
                System.out.println("Schedule not changed.");
            } else {
                match.setSchedule(schedule);
                System.out.println("Schedule changed to " + match.getSchedule() + ".");
            }
        } else if (option == 2) {
            Referee[] referees = league.getReferees();
            System.out.println("Referees:");
            for (int i = 0; i < referees.length; i++) {
                if (referees[i] != null) {
                    System.out.println((i + 1) + ". " + referees[i].getName() + " (" + referees[i].getRole() + ")");
                }
            }
            System.out.print("Enter the referee number: ");
            int number = readInt(scanner);
            if (number < 1 || number > referees.length || referees[number - 1] == null) {
                System.out.println("There is no referee with that number.");
            } else {
                match.setReferee(referees[number - 1]);
                System.out.println(referees[number - 1].getName() + " assigned to the match.");
            }
        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void handleRecordMatchResult(Scanner scanner, League league) {
        if (!hasFixtures(league)) {
            System.out.println("There are no fixtures to record a result for.");
            return;
        }

        league.displayFixtures();
        System.out.print("Enter the fixture number: ");
        Match match = fixtureAt(league, readInt(scanner));
        if (match == null) {
            System.out.println("There is no fixture with that number.");
            return;
        }
        if (match.isPlayed()) {
            System.out.println("A result has already been recorded for this match.");
            return;
        }

        System.out.print("Goals scored by " + match.getHomeTeam().getName() + ": ");
        int homeGoals = readInt(scanner);
        System.out.print("Goals scored by " + match.getAwayTeam().getName() + ": ");
        int awayGoals = readInt(scanner);

        league.recordResult(match, homeGoals, awayGoals);

        // only confirm if the score was accepted
        if (match.isPlayed()) {
            System.out.println("Result recorded: " + match.getHomeTeam().getName() + " " + homeGoals + " - "
                + awayGoals + " " + match.getAwayTeam().getName() + ". The league table is updated.");
        }
    }

    private static void saveData(League mensLeague, League womensLeague) {
        if (dataLoaded) {
            DataManager.saveAll(DATA_FOLDER, mensLeague, womensLeague);
        } else {
            System.out.println("The data was not loaded at the start, so nothing was saved.");
        }
    }

    // admin helpers

    // find a player by name, returns null if not found
    private static Player findPlayer(Team team, String playerName) {
        Player[] players = team.getPlayers();
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && players[i].getName() != null && players[i].getName().equalsIgnoreCase(playerName)) {
                return players[i];
            }
        }
        return null;
    }

    private static boolean isGoalkeeper(Player player) {
        return player.getPosition().equalsIgnoreCase("Goalkeeper");
    }

    private static int countGoalkeepers(Team team) {
        int count = 0;
        Player[] players = team.getPlayers();
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && isGoalkeeper(players[i])) {
                count++;
            }
        }
        return count;
    }

    // check if the jersey number is already used in the team
    private static boolean jerseyTaken(Team team, int jerseyNumber) {
        Player[] players = team.getPlayers();
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && players[i].getJerseyNumber() == jerseyNumber) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasFixtures(League league) {
        Match[] fixtures = league.getFixtures();
        for (int i = 0; i < fixtures.length; i++) {
            if (fixtures[i] != null) {
                return true;
            }
        }
        return false;
    }

    private static Match fixtureAt(League league, int number) {
        Match[] fixtures = league.getFixtures();
        if (number < 1 || number > fixtures.length) {
            return null;
        }
        return fixtures[number - 1];
    }

    // find where the match is in the fixture list
    private static int fixtureSlot(League league, Match match) {
        Match[] fixtures = league.getFixtures();
        for (int i = 0; i < fixtures.length; i++) {
            if (fixtures[i] == match) {
                return i;
            }
        }
        return -1;
    }

    // fan helpers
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
        System.out.println(team.getName() + " squad");
        TablePrinter.printSquad(team);
    }
}