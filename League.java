import java.util.Arrays;

public class League {
    private final String ASSOCIATION = "ASHESI FOOTBALL ASSOCIATION";
    private String name;
    private Team[] teams = new Team[20];
    private Match[] fixtures = new Match[380];
    private Referee[] referees = new Referee[12];



    // Constructors
    public League(){}

    
    public League(String name){
        setName(name);
    }

    public League(String name, Team[] teams, Match[] fixtures, Referee[] referees){
        setName(name);
        setTeams(teams);
        setFixtures(fixtures);
        setReferees(referees);
    }



    // getters and setters
    public String getName(){
        return this.name;
    }

    public void setName(String name){
        if (name != null && !name.isBlank()){
            this.name = name;
        } else {
            System.out.println("Name cannot be empty.");
        }
    }

    public Team[] getTeams(){
        if (this.teams == null){
            return null;
        } else {
            return Arrays.copyOf(this.teams, this.teams.length);
        }
    }

    // For arrays, handle null
    public void setTeams(Team[] teams){
        if (teams == null){
            throw new IllegalArgumentException("Teams cannot be null");
        }

        // check for duplicates, then place the team in the first empty slot and stop
        for (int i = 0; i < teams.length; i++){
            Team newTeam = teams[i];

            // if there are null teams in the incoming array, skip them
            if (newTeam == null){
                continue;
            }

            // check for dupilcates and move on to the next team if there are duplicates
            boolean alreadyInLeague = false;
            for (int j = 0; j < this.teams.length; j++){
                if (this.teams[j] == newTeam){
                    alreadyInLeague = true;
                    break;
                }
            }
            if (alreadyInLeague){
                continue;
            }

            // put the team in the first empty slot
            boolean placed = false;
            for (int j = 0; j < this.teams.length; j++){
                if (this.teams[j] == null){
                    this.teams[j] = newTeam;
                    placed = true;
                    break;
                }
            }

            // if no empty slot was found, the league is full
            if (!placed){
                System.out.println("League is full. Could not add " + newTeam.getName());
            }
        }
    }

    public Match[] getFixtures(){
        if (this.fixtures == null){
            return null;
        } else {
            return Arrays.copyOf(this.fixtures, this.fixtures.length);
        }
    }

    public void setFixtures(Match[] fixtures){
        if (fixtures == null){
            throw new IllegalArgumentException("Fixtures cannot be null");
        }
        for (int i = 0; i < fixtures.length; i++){
            if (fixtures[i] != null){
                createFixture(fixtures[i]);
            }
        }
    }

    public Referee[] getReferees(){
        if (this.referees == null){
            return null;
        } else {
            return Arrays.copyOf(this.referees, this.referees.length);
        }
    }

    // For arrays, handle null
    public void setReferees(Referee[] referees){
        if (referees == null){
            throw new IllegalArgumentException("Referees cannot be null");
        }

        // check for duplicates, then place the player in the first empty slot and stop
        for (int i = 0; i < referees.length; i++){
            Referee newReferee = referees[i];

            // if there are null referees in the incoming array, skip them
            if (newReferee == null){
                continue;
            }

            // check for dupilcates and move on to the next referee if there are duplicates
            boolean alreadyInLeague = false;
            for (int j = 0; j < this.referees.length; j++){
                if (this.referees[j] == newReferee){
                    alreadyInLeague = true;
                    break;
                }
            }
            if (alreadyInLeague){
                continue;
            }

            // put the player in the first empty slot
            boolean placed = false;
            for (int j = 0; j < this.referees.length; j++){
                if (this.referees[j] == null){
                    this.referees[j] = newReferee;
                    placed = true;
                    break;
                }
            }
            // if no empty slot was found, the referee slots are full is full
            if (!placed){
                System.out.println("Referee list is full. Could not add " + newReferee.getName());
            }
        }
    }



    // Methods

    // check whether a team is in this league
    private boolean hasTeam(Team team){
        for (int i = 0; i < this.teams.length; i++){
            if (this.teams[i] != null && this.teams[i] == team){
                return true;
            }
        }
        return false;
    }

    public void createFixture(Match match){
        if(match == null){
            throw new IllegalArgumentException("Match cannot be null");
        }

        // both teams must be in this league, so a match can never be between two divisions
        if (!hasTeam(match.getHomeTeam()) || !hasTeam(match.getAwayTeam())){
            System.out.println("Both teams in a fixture must be in " + getName() + ".");
            return;
        }

        // check for whehter the fixture already exists
        for (int i = 0; i < this.fixtures.length; i++){
            if (this.fixtures[i] == match){
                System.out.println("Fixture already exists");
                return;   
            }
        }

        // put the match in the first empty slot
        for (int i = 0; i < this.fixtures.length; i++){
            if (this.fixtures[i] == null){
                this.fixtures[i] = match;
                return;
            }
        }

        // if the fixture doesn't already exist or hasn't been put in the array, then the array is full
        System.out.println("Fixture list is full. Could not add the match.");
    }
        

    public void updateFixture(int fixturePosition, Match match){
        if(match == null){
            throw new IllegalArgumentException("Match cannot be null");
        }

        // both teams must be in this league
        if (!hasTeam(match.getHomeTeam()) || !hasTeam(match.getAwayTeam())){
            System.out.println("Both teams in a fixture must be in " + getName() + ".");
            return;
        }

        if (fixturePosition < 0 || fixturePosition >= fixtures.length){
            System.out.println("Fixture position must be between 0 and " + (fixtures.length - 1) + ".");
            return;
        }
        for (int i = 0; i < fixtures.length; i++){
            if (fixtures[i] != null && fixtures[i] == match){
                System.out.println("Fixture already exists");
                return;
            }
        }
        fixtures[fixturePosition] = match;
    }

    public void displayFixtures(){
        System.out.println(getName() + " Fixtures");
        TablePrinter.printFixtures(fixtures);
    }

    
    public void transferPlayer(Player player, Team transferFrom, Team transferTo){
        // make sure arguments are not null
        if (player == null){
            throw new IllegalArgumentException("Player cannot be null");
        }
        if (transferFrom == null || transferTo == null){
            throw new IllegalArgumentException("Teams cannot be null");
        }

        // check whether both teams exist in this league
        boolean t1Exists = false;
        boolean t2Exists = false;
        for (int i = 0; i < teams.length; i++){
            if (teams[i] == transferFrom){
                t1Exists = true;
            }
            if (teams[i] == transferTo){
                t2Exists = true;
            }
        }
        if (!t1Exists || !t2Exists){
            System.out.println("Both teams must be in " + getName() + ". Players cannot transfer between divisions.");
            return;
        }

        // check the player is really in transferFrom
        boolean playerFound = false;
        Player[] fromPlayers = transferFrom.getPlayers();
        for (int i = 0; i < fromPlayers.length; i++){
            if (fromPlayers[i] == player){
                playerFound = true;
                break;
            }
        }
        if (!playerFound){
            System.out.println("Player does not exist.");
            return;
        }

        // check there is at least one empty slot in transferTo
        boolean hasSpace = false;
        Player[] toPlayers = transferTo.getPlayers();
        for (int i = 0; i < toPlayers.length; i++){
            if (toPlayers[i] == null){
                hasSpace = true;
                break;
            }
        }
        if (!hasSpace){
            System.out.println(transferTo.getName() + " squad is full.");
            return;
        }

        // check the jersey number is free in transferTo
        for (int i = 0; i < toPlayers.length; i++){
            if (toPlayers[i] != null && player.getJerseyNumber() != 0 && toPlayers[i].getJerseyNumber() == player.getJerseyNumber()){
                System.out.println("Jersey number " + player.getJerseyNumber() + " is already taken in " + transferTo.getName() + ".");
                return;
            }
        }

        // move the player
        // remove them from the old team, add them to the new team, update the player's team
        // put the player in an array because the methods only accept arrays
        Player[] transferring = {player};
        transferFrom.removePlayers(transferring);
        transferTo.addPlayers(transferring);
        player.setTeam(transferTo);
    }


    public void recordResult(Match match, int homeGoals, int awayGoals){
        if (match == null){
            throw new IllegalArgumentException("Match cannot be null");
        }
        if (match.getHomeTeam() == null || match.getAwayTeam() == null){
            System.out.println("This match must have two teams else a result cannot be recorded.");
            return;
        }

        if (match.isPlayed()){
            System.out.println("A result has already been recorded for this match.");
            return;
        }

        match.setResult(homeGoals, awayGoals);

        // setResult rejects negative goals and leaves played as false, so only update the teams if it worked
        if (!match.isPlayed()){
            return;
        }

        match.getHomeTeam().updateStats(match);
        match.getAwayTeam().updateStats(match);
    }


    public void displayLeagueStats(){
        System.out.println(ASSOCIATION);
        System.out.println(getName() + " Stats");
        TablePrinter.printLeagueStats(teams);
    }

    public Team[] getSortedTeams(){
        Team[] sorted = getTeams();

        for (int i = 0; i < sorted.length - 1; i++){
            for (int j = 0; j < sorted.length - 1 - i; j++){
                Team a = sorted[j];
                Team b = sorted[j + 1];

                // only compare two real teams
                if (a != null && b != null){
                    // rank by points, then goal difference, then goals scored, then team name in alphabetical order
                    boolean swap = false;
                    if (a.getPoints() != b.getPoints()){
                        swap = a.getPoints() < b.getPoints();
                    } else if (a.getGoalDifference() != b.getGoalDifference()){
                        swap = a.getGoalDifference() < b.getGoalDifference();
                    } else if (a.getGoalsFor() != b.getGoalsFor()){
                        swap = a.getGoalsFor() < b.getGoalsFor();
                    } else if (a.getName() != null && b.getName() != null){
                        swap = a.getName().compareToIgnoreCase(b.getName()) > 0;
                    }

                    if (swap){
                        sorted[j] = b;
                        sorted[j + 1] = a;
                    }
                }
            }
        }
        return sorted;
    }


    public void displayLeagueTable(){
        System.out.println(ASSOCIATION);
        System.out.println(getName() + " Table");
        TablePrinter.printLeagueTable(getSortedTeams());
    }
}