import java.util.ArrayList;

public class TablePrinter {

    private static void show(String[] headers, ArrayList<String[]> rows){
        if (headers == null || headers.length == 0 || rows == null || rows.isEmpty()){
            System.out.println("Nothing to show yet.");
            return;
        }

        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++){
            widths[i] = text(headers[i]).length();
        }
        for (String[] row : rows){
            if (row == null){
                continue;
            }
            for (int i = 0; i < headers.length; i++){
                String value = i < row.length ? text(row[i]) : "-";
                widths[i] = Math.max(widths[i], value.length());
            }
        }

        printBorder(widths);
        printRow(headers, widths);
        printBorder(widths);
        for (String[] row : rows){
            if (row != null){
                printRow(row, widths);
            }
        }
        printBorder(widths);
    }

    private static void printBorder(int[] widths){
        StringBuilder border = new StringBuilder("+");
        for (int width : widths){
            border.append(repeat("-", width + 2)).append("+");
        }
        System.out.println(border);
    }

    private static void printRow(String[] values, int[] widths){
        StringBuilder row = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++){
            String value = values != null && i < values.length ? text(values[i]) : "-";
            row.append(" ").append(value).append(repeat(" ", widths[i] - value.length())).append(" |");
        }
        System.out.println(row);
    }

    private static String repeat(String value, int count){
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++){
            result.append(value);
        }
        return result.toString();
    }

    private static String text(String value){
        if (value == null){
            return "-";
        }
        return value;
    }

    public static void printLeagueTable(Team[] sortedTeams){
        if (sortedTeams == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        String[] headers = {"Pos", "Team", "P", "W", "D", "L", "GF", "GA", "GD", "Pts"};
        ArrayList<String[]> rows = new ArrayList<>();

        int position = 1;
        for (int i = 0; i < sortedTeams.length; i++){
            Team team = sortedTeams[i];
            if (team == null){
                continue;
            }
            rows.add(new String[]{
                String.valueOf(position), text(team.getName()),
                String.valueOf(team.getMatchesPlayed()), String.valueOf(team.getWins()),
                String.valueOf(team.getDraws()), String.valueOf(team.getLosses()),
                String.valueOf(team.getGoalsFor()), String.valueOf(team.getGoalsAgainst()),
                String.valueOf(team.getGoalDifference()), String.valueOf(team.getPoints())
            });
            position++;
        }
        show(headers, rows);
    }

    public static void printLeagueStats(Team[] teams){
        if (teams == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        String[] headers = {"Team", "P", "W", "D", "L", "GF", "GA"};
        ArrayList<String[]> rows = new ArrayList<>();

        for (int i = 0; i < teams.length; i++){
            Team team = teams[i];
            if (team == null){
                continue;
            }
            rows.add(new String[]{
                text(team.getName()),
                String.valueOf(team.getMatchesPlayed()), String.valueOf(team.getWins()),
                String.valueOf(team.getDraws()), String.valueOf(team.getLosses()),
                String.valueOf(team.getGoalsFor()), String.valueOf(team.getGoalsAgainst())
            });
        }
        show(headers, rows);
    }

    public static void printFixtures(Match[] fixtures){
        if (fixtures == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        String[] headers = {"No.", "Schedule", "Home", "Away", "Result"};
        ArrayList<String[]> rows = new ArrayList<>();

        for (int i = 0; i < fixtures.length; i++){
            Match match = fixtures[i];
            if (match == null || match.getHomeTeam() == null || match.getAwayTeam() == null){
                continue;
            }

            String result = "Not played";
            if (match.isPlayed()){
                result = match.getHomeGoals() + " - " + match.getAwayGoals();
            }

            rows.add(new String[]{
                String.valueOf(i + 1), text(match.getSchedule()),
                text(match.getHomeTeam().getName()), text(match.getAwayTeam().getName()), result
            });
        }
        show(headers, rows);
    }

    public static void printSquad(Team team){
        if (team == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        Player[] players = team.getPlayers();
        if (players == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        String[] headers = {"No.", "Name", "Position", "Age", "Apps", "Goals", "Mins", "Condition"};
        ArrayList<String[]> rows = new ArrayList<>();

        for (int i = 0; i < players.length; i++){
            Player player = players[i];
            if (player == null){
                continue;
            }

            String jersey = "-";
            if (player.getJerseyNumber() > 0){
                jersey = String.valueOf(player.getJerseyNumber());
            }
            String age = "-";
            if (player.getDateOfBirth() != null){
                age = String.valueOf(player.getAge());
            }

            rows.add(new String[]{
                jersey, text(player.getName()), text(player.getPosition()), age,
                String.valueOf(player.getAppearances()), String.valueOf(player.getGoals()),
                String.valueOf(player.getMinutesPlayed()), text(player.getCondition())
            });
        }
        show(headers, rows);
    }

    public static void printTeamStats(Team team){
        if (team == null){
            System.out.println("Nothing to show yet.");
            return;
        }
        String[] headers = {"Team", text(team.getName())};
        ArrayList<String[]> rows = new ArrayList<>();

        rows.add(new String[]{"Year founded", String.valueOf(team.getYearFounded())});

        String coachName = "None";
        if (team.getCoach() != null){
            coachName = text(team.getCoach().getName());
        }
        rows.add(new String[]{"Coach", coachName});

        String assistants = "";
        AssistantCoach[] assistantCoaches = team.getAssistantCoaches();
        if (assistantCoaches != null){
            for (int i = 0; i < assistantCoaches.length; i++){
                AssistantCoach assistant = assistantCoaches[i];
                if (assistant != null){
                    if (!assistants.isEmpty()){
                        assistants = assistants + ", ";
                    }
                    assistants = assistants + text(assistant.getName());
                }
            }
        }
        if (assistants.isEmpty()){
            assistants = "None";
        }
        rows.add(new String[]{"Assistant coaches", assistants});

        rows.add(new String[]{"Players", String.valueOf(team.getPlayerCount())});
        rows.add(new String[]{"Matches played", String.valueOf(team.getMatchesPlayed())});
        rows.add(new String[]{"Wins", String.valueOf(team.getWins())});
        rows.add(new String[]{"Draws", String.valueOf(team.getDraws())});
        rows.add(new String[]{"Losses", String.valueOf(team.getLosses())});
        rows.add(new String[]{"Goals for", String.valueOf(team.getGoalsFor())});
        rows.add(new String[]{"Goals against", String.valueOf(team.getGoalsAgainst())});
        rows.add(new String[]{"Goal difference", String.valueOf(team.getGoalDifference())});
        rows.add(new String[]{"Points", String.valueOf(team.getPoints())});

        show(headers, rows);
    }
}