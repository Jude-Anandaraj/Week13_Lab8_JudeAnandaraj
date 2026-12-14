package lotto.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;

public class LottoService {

    // Checks the input. Returns an error message, or null if the input is OK.
    public static String validate(int min, int max, int quantity) {
        if (min < 0 || min > 100 || max < 0 || max > 100) {
            return "Minimum and maximum must be between 0 and 100.";
        }
        if (min > max) {
            return "Minimum cannot be greater than maximum.";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }
        if (quantity > max - min + 1) {
            return "Quantity exceeds the available unique numbers.";
        }
        return null;
    }

    // Makes unique random numbers using SecureRandom and returns them sorted, like "3, 15, 27"
    public String generateNumbers(int min, int max, int quantity) {
        SecureRandom random = new SecureRandom();
        ArrayList<Integer> numbers = new ArrayList<>();

        while (numbers.size() < quantity) {
            int number = random.nextInt(max - min + 1) + min;
            // only add the number if it is not already in the list
            if (!numbers.contains(number)) {
                numbers.add(number);
            }
        }

        Collections.sort(numbers);

        // put the numbers in one string with commas
        String result = "";
        for (int i = 0; i < numbers.size(); i++) {
            result += numbers.get(i);
            if (i < numbers.size() - 1) {
                result += ", ";
            }
        }
        return result;
    }
}
