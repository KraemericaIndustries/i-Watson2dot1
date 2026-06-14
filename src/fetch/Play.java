package fetch;

import dataStructures.Dashboard;
import dataStructures.Turn;
import print.Colors;
import print.object;
import transactSQL.Delete;
import transactSQL.Select;

import java.sql.SQLException;
import java.util.*;

public class Play {

    public static List<String> nextPlay(Dashboard dashboard) throws SQLException {

        List<String> guesses = new ArrayList<>();

        System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "********************************************************************************  NEXT PLAY  ***********************************************************************************"));

        if (dashboard.Turns.isEmpty() && dashboard.knownTogether.isEmpty() && dashboard.numWordPairs != 0) {  //  SELECT WordPair from most frequent letters (to try and eliminate a most common letter)...
            System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "Since there are no previous turns, and I have no knowledge of any letters known to be together, Lets make a pair of guesses to try and eliminate the most common letter..."));
            guesses = selectWordPairFromMostFrequentLetters(dashboard);
            if (!guesses.isEmpty()) return guesses;
        } else if (!dashboard.knownTogether.isEmpty() && dashboard.numWordPairs != 0) {  //  At least 1 pair of letters are knownTogether...
            System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "I there are letters known to be together, Lets try and make a determination on those..."));
            guesses = checkWordPairsForTwoInOneOutFromAnyKT(dashboard);
            if (!guesses.isEmpty()) return guesses;
            else guesses = checkWordPairsForOneWithOtherWithoutFromAnyKT(dashboard);
            if (!guesses.isEmpty()) return guesses;
        } else if (dashboard.numWordPairs != 0) {
            guesses = selectWordPairFromMostFrequentLetters(dashboard);
            System.out.println("BREAK!");
            System.out.println();
            if (!guesses.isEmpty()) return guesses;

            // THIS is where it BREAKS!
            // Need a 'select pair from WordPairs table' here

        }
        System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "********************************************************************************************************************************************************************************"));
        return guesses;
    }

    private static List<String> checkWordPairsForOneWithOtherWithoutFromAnyKT (Dashboard dashboard) throws SQLException {
                //  Check ALL sets knownTogether for ANY WordPair where one word contains ANY letter from the set, and the other word contains NO letters from the set...
                //  (This would eliminate ALL letters in a given set)
                //  SEE comment in findAsymmetricCharMatch().  This *SHOULD* scour ALL letters in ALL kT SETS!  Be DELIBERATE when TESTING this!!!
                List<String> guesses;
                System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "\nLet's check for any pair of words where one word contains ANY of: "));
                object.knownTogether(dashboard);
                System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, " while the other word DOES NOT..."));
                guesses = Select.findAsymmetricCharMatch(dashboard);
                if (guesses.isEmpty())
                    printNoMatch("\n > Of the pairs of words I know that differ by one letter, none of the pairs contain any of ", "\n > While the other does not.", dashboard);
                return guesses;
            }

    private static List<String> checkWordPairsForTwoInOneOutFromAnyKT (Dashboard dashboard) throws SQLException {
        //  Look for any word pairs where one of the words contains ANY TWO letters in the set, and the other word contains ONE letter of those two
        //  (This WILL eliminate TWO of the most common letters)
        //  SEE comment in findTwoInOneOutFromWordPairs().  This *SHOULD* scour ALL letters in ALL kT SETS!  Be DELIBERATE when TESTING this!!!

        List<String> guesses = null;

        System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "Trying to use a pair of guesses to determine if "));
        object.knownTogether(dashboard);
        System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, " are ALL IN or ALL OUT...\n"));

        guesses = Select.findTwoInOneOutFromWordPairs(dashboard);

        if (guesses.isEmpty()) printNoMatch("\n > Of the pairs of words I know that differ by one letter, none of the pairs contain any TWO of ", "\n > While the other contains ONE.", dashboard);

        return guesses;
    }

    private static List<String> selectWordPairFromMostFrequentLetters (Dashboard dashboard) {
                List<String> guesses;
                guesses = Select.bestWordPair(dashboard);
                guesses = new ArrayList<>(new LinkedHashSet<>(guesses));  // Attempting to remove duplicates...
                return guesses;
            }

    private static List<String> guessesFromTurns (Dashboard dashboard) throws SQLException {

                /*
                I *think* guessesFromTurns() renders this commented idea/logic moot - but I am going to stash it here *just in case* this concept is needed in the future...
                STASHING:
                    System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "\nLet's check for any words that contains ANY of: "));
                    print.object.knownTogether(dashboard);
                    System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, " and as many letters in the turn that has the HIGHEST (updated) response as possible..."));  //  <-- ToDo: Write the code that identifies this?
                    //  ToDo:  Next tier is pull all words from words_tbl that contain kT Set, and as many letters in turn that has the highest updatedResponse as possible.  Play these guesses one at a time
                    //  ToDo:       > order these guesses by most in set, descending.  Play in that order
                    }

                    if (guesses.isEmpty()) {
                        System.out.print("");  //  <-- ToDo: Write a fancy print statement, here
                        System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, " > I don't know any pair of words that can DOE DEE DOE DEE DOE "));
                        object.knownTogether(dashboard);
                        System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "\nLet's check for any words that contains ANY of: "));
                        object.knownTogether(dashboard);
                        System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, " and as many letters in the turn that has the LOWEST (updated) response as possible..."));  //  <-- ToDo: Write the code that identifies this
                        //  ToDo:  Next tier is pull all words from words_tbl that contain kT Set, and as many letters in turn that has the lowest updatedResponse as possible.  Play these guesses one at a time
                        //  ToDo:       > order these guesses by fewest in set, ascending.  Play in that order
                    } else {
                        System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "\n > I am unable to draw any conclusions from previous turns, or any letters known to be together.\n\nLets make a pair of guesses to try and eliminate the most common letter, and bolster what we know..."));
                        guesses = Select.bestWordPair(dashboard);
                        playWordPairConsecutively(guesses);
                    }*/

                String longestString;
                int maxStringLength = 0;
                List<String> guessesFromTurns = null;

                if (!(dashboard.numWordPairs == 0)) {  // Check guesses with updatedResponse == 1 against wordPairs
                    for (Turn t : dashboard.Turns) {
                        if (t.updatedResponse == 1) {
                            if (t.updatedGuess.length() > maxStringLength) {
                                maxStringLength = t.updatedGuess.length();
                                longestString = t.updatedGuess;
                            }
                        }
                    }
                    guessesFromTurns = Select.findTurnsWithTwoInOneOutFromWordPairs(dashboard);
                    if (!guessesFromTurns.isEmpty()) {
                        return guessesFromTurns;
                    } else {  // Go after some other existing turn against wordPairs
                        for (Turn t : dashboard.Turns) {
                            if (!(t.updatedResponse == 1)) {
                                if (t.updatedGuess.length() > maxStringLength) {
                                    maxStringLength = t.updatedGuess.length();
                                    longestString = t.updatedGuess;
                                }
                            }
                        }
                        guessesFromTurns = Select.findTurnsWithTwoInOneOutFromWordPairs(dashboard);
                        if (!guessesFromTurns.isEmpty()) {
                            return guessesFromTurns;
                        }
                    }
                } else {  //(END GAME) (dashboard.numWordPairs == 0)
                    // souts for endgame
                    // dump all that remain into guesses
                    // pick one at random and play it (while removing it from guesses)
                }
                return guessesFromTurns;
            }

    private static void printNoMatch (String header, String footer, Dashboard dashboard){
                System.out.print("");
                System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, header));
                object.knownTogether(dashboard);
                System.out.print(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, footer + ".\n"));
            }

    private static void playWordPairConsecutively (List < String > guesses) throws SQLException {
                System.out.println(Colors.Ansi.paint(Colors.Ansi.BRIGHT_YELLOW, "Let's play these two guesses back to back: "));
                for (String s : guesses) {
                    System.out.println(Colors.Ansi.paint(Colors.Ansi.BG_BLACK, s));
                }
                Delete.rowFromWordPairs(guesses.get(0));  //  PREVENT previously selected bestWordPairs from being selected again
            }
}