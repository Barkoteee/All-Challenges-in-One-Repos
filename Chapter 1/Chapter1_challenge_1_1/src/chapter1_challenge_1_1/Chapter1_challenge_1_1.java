import java.util.Scanner;

public class Chapter1_Challenge_1_1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a positive integer (e.g., 13579): ");
        long num = sc.nextLong();

        // number of digits: n = floor(log10(num))
        // highest power of ten is 10^n where n = floor(log10(num))
        int n = (int) Math.log10(num); // e.g., for 13579 -> log10=4.x -> n=4

        long pow10_n = (long) Math.pow(10, n);         // 10^(digits-1)
        long pow10_n_minus1 = (long) Math.pow(10, n - 1); // 10^(digits-2) used for second from left

        // first digit (leftmost)
        int firstDigit = (int) (num / pow10_n);

        // last digit (rightmost)
        int lastDigit = (int) (num % 10);

        // second digit (from left): remove first digit, then get leftmost of remainder
        // formula: (num / 10^(n-1)) % 10
        int secondDigit = (int) ((num / pow10_n_minus1) % 10);

        // second-last digit (from right): tens place
        int secondLastDigit = (int) ((num / 10) % 10);

        int product = firstDigit * lastDigit;
        int sum = secondDigit + secondLastDigit;

        // final code is concatenation of product and sum
        String finalCode = String.valueOf(product) + String.valueOf(sum);

        System.out.println("The decrypted code is: " + finalCode);

        sc.close();
    }
}