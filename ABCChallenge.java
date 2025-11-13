import java.util.*;

public class ABCChallenge {

    private static int lcs(String[] a, String[] b) {
        int n = a.length;
        int[][] dp = new int[n + 1][n + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                if (a[i - 1].equals(b[j - 1])) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[n][n];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = Integer.parseInt(sc.nextLine().trim());
        String[] arr = sc.nextLine().trim().split(" ");
        int[] fixed = Arrays.stream(sc.nextLine().trim().split(" ")).mapToInt(Integer::parseInt).toArray();

        int cA = 0, cB = 0, cC = 0;
        for (String s : arr) {
            if (s.equals("A")) cA++;
            else if (s.equals("B")) cB++;
            else cC++;
        }

        String[] letters = {"A", "B", "C"};
        int best = Integer.MAX_VALUE;
        boolean found = false;

        for (String x : letters) {
            for (String y : letters) {
                for (String z : letters) {
                    if (!x.equals(y) && !y.equals(z) && !x.equals(z)) {
                        List<String> temp = new ArrayList<>();
                        for (String ch : new String[]{x, y, z}) {
                            if (ch.equals("A")) for (int i = 0; i < cA; i++) temp.add("A");
                            else if (ch.equals("B")) for (int i = 0; i < cB; i++) temp.add("B");
                            else for (int i = 0; i < cC; i++) temp.add("C");
                        }
                        String[] target = temp.toArray(new String[0]);
                        boolean ok = true;
                        for (int pos : fixed) {
                            if (!target[pos - 1].equals(arr[pos - 1])) {
                                ok = false;
                                break;
                            }
                        }
                        if (!ok) continue;
                        int common = lcs(arr, target);
                        int moves = n - common;
                        if (moves < best) {
                            best = moves;
                            found = true;
                        }
                    }
                }
            }
        }

        if (found) System.out.print(best);
        else System.out.print("Impossible");
        sc.close();
    }
}
