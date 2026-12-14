package lotto.model;

import java.util.Hashtable;

public class RunHistory {
    // key = run number, value = the numbers from that run
    private Hashtable<Integer, String> runResults = new Hashtable<>();

    public int getCompletedRuns() {
        return runResults.size();
    }

    // add a run after it is saved in the database
    public void addResult(String result) {
        int runNumber = runResults.size() + 1;
        runResults.put(runNumber, result);
    }

    // makes the text for the Run History box
    public String getFormattedHistory() {
        String history = "";
        for (int i = 1; i <= runResults.size(); i++) {
            history += "Run " + i + ": " + runResults.get(i) + "\n";
        }
        return history;
    }
}
