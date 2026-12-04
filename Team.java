import java.time.Year;
import java.util.Arrays;

public class Team{
    private String name;
    private int yearFounded;
    private int points;
    private int matchesPlayed;
    private int wins;
    private int draws;
    private int losses;
    private int goalsFor;
    private int goalsAgainst;
    private Coach coach;
    private Player[] players = new Player[26];
    private AssistantCoach[] assistantCoaches = new AssistantCoach[2];


    // Constructors
    public Team(){}

    public Team(String name, int yearFounded){
        setName(name);
        setYearFounded(yearFounded);
    }

    public Team(String name, int yearFounded, Coach coach, Player[] players, AssistantCoach[] assistantCoaches){
        setName(name);
        setYearFounded(yearFounded);
        setCoach(coach);
        setPlayers(players);
        setAssistantCoaches(assistantCoaches);
    }


    // Getters and Setters
    public String getName(){
        return this.name;
    }

    public void setName(String name){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        this.name = name;
    }

    public int getYearFounded(){
        return this.yearFounded;
    }

    public void setYearFounded(int yearFounded){
        int currentYear = Year.now().getValue();
        if(yearFounded < 2002 || yearFounded > currentYear){
            System.out.println("Year must be between 2002 and current year inclusive.");
            return;
        }
        this.yearFounded = yearFounded;
    }

    public int getPoints(){
        return this.points;
    }

    public void setPoints(int points){
        if (points < 0){
            throw new IllegalArgumentException("Points cannot be negative.");
        }
        this.points = points;
    }
    

    public int getGoalsFor(){
        return this.goalsFor;
    }

    public void setGoalsFor(int goalsFor){
        if (goalsFor < 0){
            throw new IllegalArgumentException("Goals for cannot be negative.");
        }
        this.goalsFor = goalsFor;
    }

    public int getGoalsAgainst(){
        return this.goalsAgainst;
    }

    public void setGoalsAgainst(int goalsAgainst){
        if (goalsAgainst < 0){
            throw new IllegalArgumentException("Goals against cannot be negative.");
        }
        this.goalsAgainst = goalsAgainst;
    }

    public int getMatchesPlayed(){
        return this.matchesPlayed;
    }

    public void setMatchesPlayed(int matchesPlayed){
        if (matchesPlayed < 0){
            throw new IllegalArgumentException("Matches played cannot be negative.");
        }
        this.matchesPlayed = matchesPlayed;
    }

    public int getWins(){
        return this.wins;
    }

    public void setWins(int wins){
        if (wins < 0){
            throw new IllegalArgumentException("Wins cannot be negative.");
        }
        this.wins = wins;
    }

    public int getDraws(){
        return this.draws;
    }

    public void setDraws(int draws){
        if (draws < 0){
            throw new IllegalArgumentException("Draws cannot be negative");
        }
        this.draws = draws;
    }

    public int getLosses(){
        return this.losses;
    }

    public void setLosses(int losses){
        if (losses < 0){
            throw new IllegalArgumentException("Losses cannot be negative");
        }
        this.losses = losses;
    }

    public int getGoalDifference(){
        return this.goalsFor - this.goalsAgainst;
    }

    public int getPlayerCount(){
        int count = 0;
        for(int i = 0; i < this.players.length; i++){
            if (this.players[i] != null){
                count++;
            }
        }
        return count;
    }

    public int getAssistantCoachCount(){
        int count = 0;
        for(int i = 0; i < this.assistantCoaches.length; i++){
            if (this.assistantCoaches[i] != null){
                count++;
            }
        }
        return count;
    }

    public Coach getCoach(){
        if (this.coach == null){
            return null;
        }
        return this.coach;
    }

    public void setCoach(Coach coach){
        if (coach == null){
            throw new IllegalArgumentException("Coach cannot be null");
        }
        this.coach = coach;
    }

    // For arrays, handle null and return a copy of the original
    public Player[] getPlayers(){
        if (this.players == null){
            return null;
        }
        return Arrays.copyOf(this.players, this.players.length);
    }

    // For arrays, handle null
    public void setPlayers(Player[] players){
        if(players == null){
            throw new IllegalArgumentException("Players cannot be null");
        }

        // check for duplicates, then place the player in the first empty slot and stop
        for (int i = 0; i < players.length; i++){
            Player newPlayer = players[i];

            // if there are null players in the incoming array, skip them
            if (newPlayer == null){
                continue;
            }

            // check for dupilcates and move on to the next player if there are duplicates
            boolean alreadyInTeam = false;
            for (int j = 0; j < this.players.length; j++){
                if (this.players[j] == newPlayer){
                    alreadyInTeam = true;
                    break;
                }
            }
            if (alreadyInTeam){
                continue;
            }

            // check that no one in the squad already wears this jersey number
            boolean jerseyTaken = false;
            if (newPlayer.getJerseyNumber() != 0){
                for (int j = 0; j < this.players.length; j++){
                    if (this.players[j] != null && this.players[j].getJerseyNumber() == newPlayer.getJerseyNumber()){
                        jerseyTaken = true;
                        break;
                    }
                }
            }
            if (jerseyTaken){
                System.out.println("Jersey number " + newPlayer.getJerseyNumber() + " is already taken. Could not add " + newPlayer.getName());
                continue;
            }

            // put the player in the first empty slot
            boolean placed = false;
            for (int j = 0; j < this.players.length; j++){
                if (this.players[j] == null){
                    this.players[j] = newPlayer;
                    placed = true;
                    break;
                }
            }

            // if no empty slot was found, the squad is full
            if (!placed){
                System.out.println("Squad is full. Could not add " + newPlayer.getName());
            }
        }
    }

    public AssistantCoach[] getAssistantCoaches(){
        if (this.assistantCoaches == null){
            return null;
        }
        return Arrays.copyOf(this.assistantCoaches, this.assistantCoaches.length);
    }

    public void setAssistantCoaches(AssistantCoach[] assistantCoaches){
        if (assistantCoaches == null){
            throw new IllegalArgumentException("Assistant coaches cannot be null");
        }            
        this.assistantCoaches = Arrays.copyOf(assistantCoaches, assistantCoaches.length);
    }



    // Methods
    public void addPlayers(Player[] players){
        setPlayers(players);
    }

    public void removePlayers(Player[] players){
        for (int i = 0; i < players.length; i++){
            for (int j = 0; j < this.players.length; j++){
                if (this.players[j] == players[i]){
                    this.players[j] = null;
                }
            }
        }

    }

    public void updateStats(Match match){
        int scored;
        int conceded;
        if (this == match.getHomeTeam()) {
            scored = match.getHomeGoals();
            conceded = match.getAwayGoals();
        } else if (this == match.getAwayTeam()) {
            scored = match.getAwayGoals();
            conceded = match.getHomeGoals();
        } else {
            throw new IllegalArgumentException("This team is not part of the match.");
        }

        // update matches played
        this.setMatchesPlayed(this.getMatchesPlayed() + 1);
        // update goals for
        this.setGoalsFor(this.getGoalsFor() + scored);
        // update goals against
        this.setGoalsAgainst(this.getGoalsAgainst() + conceded);

        // update wins, draws, losses, goal difference and points based on goals
        if (scored > conceded){
            this.setWins(this.getWins() + 1);
            this.setPoints(this.getPoints() + 3);
        } else if (scored == conceded){
            this.setDraws(this.getDraws() + 1);
            this.setPoints(this.getPoints() + 1);
        } else {
            this.setLosses(this.getLosses() + 1);
        }
    }

    public void displayStats(){
        TablePrinter.printTeamStats(this);
    }
}