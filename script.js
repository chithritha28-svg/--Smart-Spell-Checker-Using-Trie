
const dictionary = [
    "apple", "apply", "ample",
    "banana", "orange", "grapes",
    "mango", "computer", "science",
    "program", "java", "python",
    "school", "college", "student",
    "hello", "world", "friend"
];

function editDistance(a, b) {
    let dp = Array.from(
        { length: a.length + 1 },
        () => Array(b.length + 1).fill(0)
    );

    for (let i = 0; i <= a.length; i++) dp[i][0] = i;
    for (let j = 0; j <= b.length; j++) dp[0][j] = j;

    for (let i = 1; i <= a.length; i++) {
        for (let j = 1; j <= b.length; j++) {
            let cost = a[i - 1] === b[j - 1] ? 0 : 1;

            dp[i][j] = Math.min(
                dp[i - 1][j] + 1,
                dp[i][j - 1] + 1,
                dp[i - 1][j - 1] + cost
            );
        }
    }

    return dp[a.length][b.length];
}

function checkSpelling() {
    let word = document.getElementById("word")
        .value.trim().toLowerCase();

    let result = document.getElementById("result");

    if (!word) {
        result.textContent = "Please enter a word!";
        return;
    }

    if (dictionary.includes(word)) {
        result.innerHTML =
            "✅ Correct spelling! Great job.";
        return;
    }

    let suggestions = dictionary
        .map(w => ({ word: w, distance: editDistance(word, w) }))
        .filter(item => item.distance <= 2)
        .sort((a, b) => a.distance - b.distance)
        .slice(0, 5);

    if (suggestions.length === 0) {
        result.textContent = "❌ No suggestions found.";
    } else {
        result.innerHTML =
            "❌ Incorrect spelling!<br><br>" +
            "<strong>Suggested corrections:</strong><br>" +
            suggestions.map(item =>
                "✨ " + item.word
            ).join("<br>");
    }
}
