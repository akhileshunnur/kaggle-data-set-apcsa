public class GameAnalyzer {
    private Game[] games;

    /**
     * Constructs a GameAnalyzer by converting the parallel arrays in KaggleGameData
     * into a single 1D array of Game objects.
     * @author Akhilesh H
     * @reviewer Rohan S
     */
    public GameAnalyzer() {
        // TODO: Instantiate the games array using KaggleGameData.TITLES.length
        games = new Game[KaggleGameData.TITLES.length];
        // TODO: Loop through the parallel arrays and populate each index with a new Game object      }
    for (int i = 0; i < games.length; i++) {
            games[i] = new Game(
                KaggleGameData.TITLES[i],
                KaggleGameData.PUBLISHERS[i],
                KaggleGameData.GENRES[i],
                KaggleGameData.RELEASE_YEARS[i],
                KaggleGameData.GLOBAL_SALES_MILLIONS[i],
                KaggleGameData.CRITIC_SCORES[i]
            );
        }
    }

    /**
     * Returns the Game with the SECOND highest global sales in the dataset.
     * 
     * Symptom: the original code returned the highest selling game instead of the second highest
     * 
     * Root Cause: the original code was only keeping track of the highest selling game and not the second highest
     * 
     * Fix: we added a second variable to keep track of the second highest selling game and updated it whenever we found a new highest selling game
     * @author Rohan S
     * @reviewer Akhilesh M
     */
    public Game getSecondHighestSales() {
    Game highest = null;
    Game secondHighest = null;

    for (int i = 0; i < games.length; i++) {
        if (games[i] == null) {
            continue;
        }
        if (highest == null || games[i].getGlobalSales() > highest.getGlobalSales()) {
            secondHighest = highest;
            highest = games[i];
        } else if (secondHighest == null || games[i].getGlobalSales() > secondHighest.getGlobalSales()) {
            secondHighest = games[i];
        }
    }
    return secondHighest;
}

    /**
     * Counts how many games contain the given keyword in their genre (case-insensitive).
     * Example: keyword "rpg" should match "RPG" and "Action RPG".
     * Symptom: searching for rpg returned 0 instead of 5 even though its in the dataset
     * 
     * Root Cause: indexOf() method is case senstive so rpg != RPG, so upper and lower were treated differently
     * 
     * Fix: we converted both the genre and keyword to lower case before comparing them
     * @author Rohan S
     * @reviewer Akhilesh M
     */
    public int countByGenreKeyword(String keyword) {
        int Count = 0;
        if (keyword == null) {
        return 0;
        }
        for (int i = 0; i < games.length; i++) {
            if (games[i] == null || games[i].getGenre() == null) {
                continue;
            }
            if (games[i].getGenre().toLowerCase().indexOf(keyword.toLowerCase()) != -1) {
                Count++;
            }
        }   

        return Count;
    } 

    /**
     * Calculates the average critic score for games released in a given decade
     * (e.g., decade = 2010 covers years 2010 through 2019 inclusive).
     * Returns 0.0 if no games were released in that decade.
     * Symptom: the original code included an extra year,10 instead of 9,
     * so it returned NaN 
     * 
     * Root Cause: the if loop condtion was checking for decaddeStart +10 instead of +9. 
     * because the index starts from 0 it was going to 11 years instead of 10. 
     * also, totalScore was int even though critic scoure is double
     * 
     * Fix: we changed the +10 to +9 and changed totalScore to double
     * we return 0.0 if count is 0 and skips null
     * 
     * @author Akhilesh M
     * @reviewer Rohan S
     */
    public double getAverageScoreByDecade(int decadeStart) {
        double totalScore = 0.0; 
	    int count = 0;
        for (int i = 0; i < games.length; i++) {
            if (games[i] == null) {
                continue;
            }
            int year = games[i].getReleaseYear();
            if (year >= decadeStart && year <= decadeStart + 9) {
                totalScore += games[i].getCriticScore();
                count++;
            }
        }
        
	if (count == 0) {
    return 0.0;
    }
    return totalScore / count;
    }

    // =========================================================================
    // TODO: STUDENT ANALYTICAL METHODS (Write from scratch below)
    // =========================================================================


    /**
    * returns an array of games that meet both the minimum sales and critic score
    * the first loop counts how many games meet the threshold 
    * then create an array of that exact size and use the second loop to fill it with the matching games
    * both loops skip null games to avoid errors
    * @author Rohan S
    * @reviewer Akhilesh M
    */
    public Game[] filterBlockbusters(double minSales, double minCriticScore) {
        int count = 0;
        for (int i = 0; i < games.length; i++) {
            if (games[i] == null) {
                continue;
            }
            if (games[i].getGlobalSales() >= minSales && games[i].getCriticScore() >= minCriticScore) {
                count++;
            }
        }

        Game[] blockbusters = new Game[count];
        int index = 0;
        for (int i = 0; i < games.length; i++) {
            if (games[i] == null) {
                continue;
            }
            if (games[i].getGlobalSales() >= minSales && games[i].getCriticScore() >= minCriticScore) {
                blockbusters[index] = games[i];
                index++;
            }
        }
        return blockbusters; 
    }

    /**
    * returns the publisher with the highest average critic score
    * the outer loop picks a publisher and the inner loop finds all games from that publisher
    * calculate their average score and compare it to the highest average found so far
    * both loops skip null games or publishers
    *
    * @author Akhilesh H
    * @reviewer Rohan S
    */
           public String findMostConsistentPublisher() {
        String bestPublisher = "";
        double bestAverage = 0.0;

        for (int i = 0; i < games.length; i++) {
            if (games[i] == null || games[i].getPublisher() == null) {
                continue;
            }
            String publisher = games[i].getPublisher();
            double total = 0.0;
            int count = 0;

            for (int j = 0; j < games.length; j++) {
                if (games[j] == null || games[j].getPublisher() == null) {
                    continue;
                }
                if (games[j].getPublisher().equals(publisher)) {
                    total += games[j].getCriticScore();
                    count++;
                }
            }

            double average = total / count;
            if (average > bestAverage) {
                bestAverage = average;
                bestPublisher = publisher;
            }
        }
        return bestPublisher;
    }
    /**
    * returns the game with the highest critic score for each decade 
    * loop through the array and update top whenever we find a game with a higher score
    * skip null games to avoid errors
    *
    * @author Akhilesh M
    * @reviewer Rohan S
    */
    public Game getTopRatedGameByDecade(int decadeStart) {
    Game top = null;
    for (int i = 0; i < games.length; i++) {
        if (games[i] == null) {
            continue;
        }
        int year = games[i].getReleaseYear();

        if (year >= decadeStart && year <= decadeStart + 9) {
            if (top == null || games[i].getCriticScore() > top.getCriticScore()) {
                top = games[i];
            }
        }
    }
    return top;
}
} 