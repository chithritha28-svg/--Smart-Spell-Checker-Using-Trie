
import java.util.*;
import java.nio.file.*;

class TrieNode {
    TrieNode[] children = new TrieNode[26];
    boolean isEnd;
}

class SpellChecker {
    TrieNode root = new TrieNode();

    void insert(String word) {
        TrieNode node = root;

        for (char ch : word.toLowerCase().toCharArray()) {
            if (ch < 'a' || ch > 'z') return;

            int index = ch - 'a';

            if (node.children[index] == null)
                node.children[index] = new TrieNode();

            node = node.children[index];
        }

        node.isEnd = true;
    }

    boolean search(String word) {
        TrieNode node = root;

        for (char ch : word.toLowerCase().toCharArray()) {
            if (ch < 'a' || ch > 'z') return false;

            int index = ch - 'a';

            if (node.children[index] == null)
                return false;

            node = node.children[index];
        }

        return node.isEnd;
    }

    void loadDictionary(String file) throws Exception {
        List<String> words = Files.readAllLines(
            Paths.get(file)
        );

        for (String word : words) {
            insert(word.trim());
        }

        System.out.println("Dictionary loaded: "
                           + words.size() + " words");
    }

    void collect(TrieNode node, String word,
                 List<String> words) {
        if (node.isEnd) words.add(word);

        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                collect(node.children[i],
                    word + (char)('a' + i), words);
            }
        }
    }

    int editDistance(String a, String b) {
        int[][] dp = new int[a.length()+1][b.length()+1];

        for (int i = 0; i <= a.length(); i++)
            dp[i][0] = i;

        for (int j = 0; j <= b.length(); j++)
            dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i-1) == b.charAt(j-1)
                           ? 0 : 1;

                dp[i][j] = Math.min(
                    Math.min(dp[i-1][j]+1,
                             dp[i][j-1]+1),
                    dp[i-1][j-1]+cost
                );
            }
        }

        return dp[a.length()][b.length()];
    }

    List<String> suggest(String word) {
        List<String> words = new ArrayList<>();
        List<String> result = new ArrayList<>();

        collect(root, "", words);

        for (String w : words) {
            if (Math.abs(w.length() - word.length()) <= 2
                && editDistance(word, w) <= 2) {
                result.add(w);
            }
        }

        result.sort(Comparator.comparingInt(
            w -> editDistance(word, w)
        ));

        return result.subList(0, Math.min(5, result.size()));
    }
}

public class Main {
    public static void main(String[] args) throws Exception {

        SpellChecker checker = new SpellChecker();

        checker.loadDictionary("dictionary.txt");

        Scanner sc = new Scanner(System.in);

        System.out.println("\nSPELL CHECKER USING TRIE");
        System.out.println("-----------------------");

        System.out.print("Enter a sentence: ");
        String sentence = sc.nextLine();

        String[] words = sentence.split("\\s+");

        for (String original : words) {

            String word = original.replaceAll(
                "^[^a-zA-Z]+|[^a-zA-Z]+$", ""
            ).toLowerCase();

            if (word.isEmpty()) continue;

            if (checker.search(word)) {
                System.out.println(original + " - Correct");
            } else {
                System.out.println(original + " - Incorrect");

                List<String> suggestions =
                    checker.suggest(word);

                if (suggestions.isEmpty()) {
                    System.out.println("No suggestions found.");
                } else {
                    System.out.println("Suggestions: " + suggestions);
                }
            }
        }

        sc.close();
    }
}
 class Main {
    
}
