import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

// reads and writes the csv files
public class DataManager {

    // file names and headers
    private static final String TEAMS_FILE = "teams.csv";
    private static final String PLAYERS_FILE = "players.csv";
    private static final String COACHES_FILE = "coaches.csv";
    private static final String ASSISTANTS_FILE = "assistant_coaches.csv";
    private static final String REFEREES_FILE = "referees.csv";

    private static final String TEAMS_HEADER =
        "name,yearFounded,points,matchesPlayed,wins,draws,losses,goalsFor,goalsAgainst,playerCount,assistantCoachCount";
    private static final String PLAYERS_HEADER =
        "Name,Gender,Nationality,heightInCm,weightInKg,dateOfBirth,position,jerseyNumber,goals,appearances,minutesPlayed,condition,team";
    private static final String COACHES_HEADER =
        "name,gender,nationality,heightInCm,weightInKg,dateOfBirth,yearsExperience,team";
    private static final String ASSISTANTS_HEADER =
        "name,gender,nationality,heightInCm,weightInKg,dateOfBirth,team,speciality";
    private static final String REFEREES_HEADER =
        "name,gender,nationality,heightInCm,weightInKg,dateOfBirth,gamesOfficiated,cardsGiven,role";



    public static boolean loadAll(String folder, League mensLeague, League womensLeague){
        try {
            // find the team for each row by its name
            HashMap<String, Team> teamsByName = new HashMap<>();

            ArrayList<Team> allTeams = loadTeams(folder + "/" + TEAMS_FILE, teamsByName);
            loadPlayers(folder + "/" + PLAYERS_FILE, teamsByName);
            loadCoaches(folder + "/" + COACHES_FILE, teamsByName);
            loadAssistantCoaches(folder + "/" + ASSISTANTS_FILE, teamsByName);
            ArrayList<Referee> referees = loadReferees(folder + "/" + REFEREES_FILE);

            ArrayList<Team> mensTeams = new ArrayList<>();
            ArrayList<Team> womensTeams = new ArrayList<>();
            for (int i = 0; i < allTeams.size(); i++){
                Team team = allTeams.get(i);
                if (divisionOf(team) == 'F'){
                    womensTeams.add(team);
                } else {
                    mensTeams.add(team);
                }
            }

            mensLeague.setTeams(mensTeams.toArray(new Team[0]));
            womensLeague.setTeams(womensTeams.toArray(new Team[0]));

            Referee[] refereeArray = referees.toArray(new Referee[0]);
            mensLeague.setReferees(refereeArray);
            womensLeague.setReferees(refereeArray);

            int players = 0;
            for (int i = 0; i < allTeams.size(); i++){
                players += allTeams.get(i).getPlayerCount();
            }
            System.out.println("Loaded " + mensTeams.size() + " men's teams, " + womensTeams.size()
                + " women's teams, " + players + " players and " + referees.size() + " referees.");
            return true;

        } catch (IOException e) {
            System.out.println("Could not read the data files: " + e.getMessage());
            return false;
        }
    }

    private static ArrayList<String> readDataLines(String path) throws IOException {
        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null){
                if (!line.isBlank()){
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    // split a line into cells, no cell may contain a comma
    private static String[] splitLine(String line, int expectedColumns){
        String[] parts = line.split(",", -1);
        if (parts.length < expectedColumns){
            throw new IllegalArgumentException("expected " + expectedColumns + " columns but found " + parts.length);
        }
        for (int i = 0; i < parts.length; i++){
            parts[i] = parts[i].trim();
        }
        return parts;
    }


    private static LocalDate parseDate(String text){
        return LocalDate.parse(text);
    }


    private static char parseGender(String text){
        if (text.isEmpty()){
            throw new IllegalArgumentException("gender is empty");
        }
        return text.charAt(0);
    }

    private static ArrayList<Team> loadTeams(String path, HashMap<String, Team> teamsByName) throws IOException {
        ArrayList<Team> teams = new ArrayList<>();
        ArrayList<String> lines = readDataLines(path);

        for (int i = 0; i < lines.size(); i++){
            // skip a bad row instead of stopping the load
            try {
                String[] p = splitLine(lines.get(i), 11);
                int year = Integer.parseInt(p[1]);

                if (teamsByName.containsKey(p[0].toLowerCase())){
                    throw new IllegalArgumentException("team " + p[0] + " appears twice");
                }

                Team team = new Team(p[0], year);
                // check the year was accepted
                if (team.getYearFounded() != year){
                    System.out.println("  Warning: " + p[0] + " has yearFounded " + year + " in " + path
                        + ", which Team does not allow. It is stored as " + team.getYearFounded() + ".");
                }

                team.setPoints(Integer.parseInt(p[2]));
                team.setMatchesPlayed(Integer.parseInt(p[3]));
                team.setWins(Integer.parseInt(p[4]));
                team.setDraws(Integer.parseInt(p[5]));
                team.setLosses(Integer.parseInt(p[6]));
                team.setGoalsFor(Integer.parseInt(p[7]));
                team.setGoalsAgainst(Integer.parseInt(p[8]));


                teams.add(team);
                teamsByName.put(team.getName().toLowerCase(), team);
            } catch (RuntimeException e) {
                System.out.println("Skipping row " + (i + 1) + " of " + path + ": " + e.getMessage());
            }
        }
        return teams;
    }

    private static void loadPlayers(String path, HashMap<String, Team> teamsByName) throws IOException {
        ArrayList<String> lines = readDataLines(path);

        for (int i = 0; i < lines.size(); i++){
            try {
                String[] p = splitLine(lines.get(i), 13);

                Team team = teamsByName.get(p[12].toLowerCase());
                if (team == null){
                    throw new IllegalArgumentException("unknown team '" + p[12] + "'");
                }

                Player player = new Player(p[0], parseGender(p[1]), p[2],
                    Double.parseDouble(p[3]), Double.parseDouble(p[4]), parseDate(p[5]));
                player.setPosition(p[6]);
                player.setJerseyNumber(Integer.parseInt(p[7]));
                player.setGoals(Integer.parseInt(p[8]));
                player.setAppearances(Integer.parseInt(p[9]));
                player.setMinutesPlayed(Integer.parseInt(p[10]));
                player.setCondition(p[11]);

                // check the player was added
                int before = team.getPlayerCount();
                team.addPlayers(new Player[]{player});
                if (team.getPlayerCount() == before){
                    throw new IllegalArgumentException("the squad of " + team.getName() + " is full or the jersey number is already taken");
                }

                // link the player to the team
                player.setTeam(team);
            } catch (RuntimeException e) {
                System.out.println("Skipping row " + (i + 1) + " of " + path + ": " + e.getMessage());
            }
        }
    }

    private static void loadCoaches(String path, HashMap<String, Team> teamsByName) throws IOException {
        ArrayList<String> lines = readDataLines(path);

        for (int i = 0; i < lines.size(); i++){
            try {
                String[] p = splitLine(lines.get(i), 8);

                Team team = teamsByName.get(p[7].toLowerCase());
                if (team == null){
                    throw new IllegalArgumentException("unknown team '" + p[7] + "'");
                }
                if (team.getCoach() != null){
                    throw new IllegalArgumentException(team.getName() + " already has a coach");
                }

                Coach coach = new Coach(p[0], parseGender(p[1]), p[2],
                    Double.parseDouble(p[3]), Double.parseDouble(p[4]), parseDate(p[5]));
                coach.setYearsExperience(Integer.parseInt(p[6]));
                
                // link both sides
                team.setCoach(coach);
                coach.setTeam(team);
            } catch (RuntimeException e) {
                System.out.println("Skipping row " + (i + 1) + " of " + path + ": " + e.getMessage());
            }
        }
    }

    private static void loadAssistantCoaches(String path, HashMap<String, Team> teamsByName) throws IOException {
        ArrayList<String> lines = readDataLines(path);

        for (int i = 0; i < lines.size(); i++){
            try {
                String[] p = splitLine(lines.get(i), 8);

                Team team = teamsByName.get(p[6].toLowerCase());
                if (team == null){
                    throw new IllegalArgumentException("unknown team '" + p[6] + "'");
                }

                AssistantCoach assistant = new AssistantCoach(p[0], parseGender(p[1]), p[2],
                    Double.parseDouble(p[3]), Double.parseDouble(p[4]), parseDate(p[5]), 0, team, p[7]);

                // getAssistantCoaches returns a copy, so place the assistant in the copy and set it back
                AssistantCoach[] current = team.getAssistantCoaches();
                boolean placed = false;
                for (int j = 0; j < current.length; j++){
                    if (current[j] == null){
                        current[j] = assistant;
                        placed = true;
                        break;
                    }
                }
                if (!placed){
                    throw new IllegalArgumentException(team.getName() + " already has " + current.length + " assistant coaches");
                }
                team.setAssistantCoaches(current);
            } catch (RuntimeException e) {
                System.out.println("Skipping row " + (i + 1) + " of " + path + ": " + e.getMessage());
            }
        }
    }

    private static ArrayList<Referee> loadReferees(String path) throws IOException {
        ArrayList<Referee> referees = new ArrayList<>();
        ArrayList<String> lines = readDataLines(path);

        for (int i = 0; i < lines.size(); i++){
            try {
                String[] p = splitLine(lines.get(i), 9);

                Referee referee = new Referee(p[0], parseGender(p[1]), p[2],
                    Double.parseDouble(p[3]), Double.parseDouble(p[4]), parseDate(p[5]), p[8]);
                referee.setGamesOfficiated(Integer.parseInt(p[6]));
                referee.setCardsGiven(Integer.parseInt(p[7]));

                referees.add(referee);
            } catch (RuntimeException e) {
                System.out.println("Skipping row " + (i + 1) + " of " + path + ": " + e.getMessage());
            }
        }
        return referees;
    }

    private static char divisionOf(Team team){
        Player[] players = team.getPlayers();
        for (int i = 0; i < players.length; i++){
            if (players[i] != null){
                return players[i].getGender();
            }
        }
        System.out.println("  Warning: " + team.getName() + " has no players, so it was put in the men's division.");
        return 'M';
    }


    public static boolean saveAll(String folder, League mensLeague, League womensLeague){
        ArrayList<Team> teams = new ArrayList<>();
        Team[] mensTeams = mensLeague.getTeams();
        for (int i = 0; i < mensTeams.length; i++){
            if (mensTeams[i] != null){
                teams.add(mensTeams[i]);
            }
        }
        Team[] womensTeams = womensLeague.getTeams();
        for (int i = 0; i < womensTeams.length; i++){
            if (womensTeams[i] != null){
                teams.add(womensTeams[i]);
            }
        }

        try {
            File directory = new File(folder);
            if (!directory.exists()){
                directory.mkdirs();
            }

            saveTeams(folder + "/" + TEAMS_FILE, teams);
            savePlayers(folder + "/" + PLAYERS_FILE, teams);
            saveCoaches(folder + "/" + COACHES_FILE, teams);
            saveAssistantCoaches(folder + "/" + ASSISTANTS_FILE, teams);
            saveReferees(folder + "/" + REFEREES_FILE, mensLeague.getReferees());

            System.out.println("Saved the data to the folder: " + folder);
            return true;
        } catch (IOException e) {
            System.out.println("Could not write the data files: " + e.getMessage());
            return false;
        }
    }

    // replace commas with spaces so a value stays in one cell
    private static String clean(String text){
        if (text == null){
            return "";
        }
        return text.replace(",", " ");
    }

    
    private static String number(double value){
        if (value == Math.rint(value)){
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private static String personColumns(Person person){
        return clean(person.getName()) + "," + person.getGender() + "," + clean(person.getNationality()) + ","
            + number(person.getHeightInCm()) + "," + number(person.getWeightInKg()) + ","
            + person.getDateOfBirth();
    }

    private static void saveTeams(String path, ArrayList<Team> teams) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println(TEAMS_HEADER);
            for (int i = 0; i < teams.size(); i++){
                Team team = teams.get(i);
                writer.println(clean(team.getName()) + "," + team.getYearFounded() + "," + team.getPoints() + ","
                    + team.getMatchesPlayed() + "," + team.getWins() + "," + team.getDraws() + ","
                    + team.getLosses() + "," + team.getGoalsFor() + "," + team.getGoalsAgainst() + ","
                    + team.getPlayerCount() + "," + team.getAssistantCoachCount());
            }
        }
    }

    private static void savePlayers(String path, ArrayList<Team> teams) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println(PLAYERS_HEADER);
            for (int i = 0; i < teams.size(); i++){
                Team team = teams.get(i);
                Player[] players = team.getPlayers();
                for (int j = 0; j < players.length; j++){
                    Player player = players[j];
                    if (player == null){
                        continue;
                    }
                    // use the team name from the loop
                    writer.println(personColumns(player) + "," + clean(player.getPosition()) + ","
                        + player.getJerseyNumber() + "," + player.getGoals() + "," + player.getAppearances() + ","
                        + player.getMinutesPlayed() + "," + player.getCondition() + ","
                        + clean(team.getName()));
                }
            }
        }
    }

    private static void saveCoaches(String path, ArrayList<Team> teams) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println(COACHES_HEADER);
            for (int i = 0; i < teams.size(); i++){
                Team team = teams.get(i);
                Coach coach = team.getCoach();
                if (coach != null){
                    writer.println(personColumns(coach) + "," + coach.getYearsExperience() + "," + clean(team.getName()));
                }
            }
        }
    }

    private static void saveAssistantCoaches(String path, ArrayList<Team> teams) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println(ASSISTANTS_HEADER);
            for (int i = 0; i < teams.size(); i++){
                Team team = teams.get(i);
                AssistantCoach[] assistants = team.getAssistantCoaches();
                for (int j = 0; j < assistants.length; j++){
                    AssistantCoach assistant = assistants[j];
                    if (assistant != null){
                        writer.println(personColumns(assistant) + "," + clean(team.getName()) + ","
                            + clean(assistant.getSpecialty()));
                    }
                }
            }
        }
    }

    private static void saveReferees(String path, Referee[] referees) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println(REFEREES_HEADER);
            for (int i = 0; i < referees.length; i++){
                Referee referee = referees[i];
                if (referee != null){
                    writer.println(personColumns(referee) + "," + referee.getGamesOfficiated() + ","
                        + referee.getCardsGiven() + "," + clean(referee.getRole()));
                }
            }
        }
    }
}