const form = document.getElementById("wellnessForm");
const resultsCard = document.getElementById("resultsCard");
const adviceText = document.getElementById("adviceText");
const quoteText = document.getElementById("quoteText");
const scoreValue = document.getElementById("scoreValue");
const predictionText = document.getElementById("predictionText");
const streakValue = document.getElementById("streakValue");
const scoreHistory = document.getElementById("scoreHistory");
const energyRange = document.getElementById("energyRange");
const stressRange = document.getElementById("stressRange");
const energyValue = document.getElementById("energyValue");
const stressValue = document.getElementById("stressValue");

const STREAK_KEY = "mindful-streak";
const LAST_DATE_KEY = "mindful-last-date";
const SCORES_KEY = "mindful-scores";

energyRange.addEventListener("input", () => {
    energyValue.textContent = energyRange.value;
});

stressRange.addEventListener("input", () => {
    stressValue.textContent = stressRange.value;
});

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = new FormData(form);
    const payload = {
        mood: data.get("mood"),
        energy: Number(data.get("energy")),
        stress: Number(data.get("stress")),
        sleepHours: Number(data.get("sleep")),
        completedYesterday: data.get("completed") === "yes"
    };

    try {
        const response = await fetch("/analyze", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!response.ok) {
            throw new Error("Server error");
        }
        const result = await response.json();
        handleResult(result);
    } catch (error) {
        alert("Unable to reach the server. Please ensure the servlet is running.");
        console.error(error);
    }
});

function handleResult(result) {
    adviceText.textContent = result.advice;
    quoteText.textContent = result.quote;
    scoreValue.textContent = `${result.score}`;
    predictionText.textContent = result.prediction;

    const streak = updateStreak(result.score);
    const lastScores = updateScoreHistory(result.score);

    streakValue.textContent = `${streak} day${streak === 1 ? "" : "s"}`;
    renderScoreBoxes(lastScores);

    resultsCard.hidden = false;
    resultsCard.scrollIntoView({ behavior: "smooth" });
}

function updateStreak(score) {
    const today = new Date();
    const todayKey = today.toDateString();
    const lastDateString = localStorage.getItem(LAST_DATE_KEY);
    let streak = Number(localStorage.getItem(STREAK_KEY)) || 0;

    if (lastDateString === todayKey) {
        return streak; // already counted today
    }

    if (lastDateString) {
        const lastDate = new Date(lastDateString);
        const diffDays = Math.floor((today - lastDate) / (1000 * 60 * 60 * 24));
        if (diffDays === 1) {
            streak += 1;
        } else {
            streak = 1;
        }
    } else {
        streak = 1;
    }

    localStorage.setItem(STREAK_KEY, String(streak));
    localStorage.setItem(LAST_DATE_KEY, todayKey);
    return streak;
}

function updateScoreHistory(score) {
    const history = JSON.parse(localStorage.getItem(SCORES_KEY) || "[]");
    history.push(score);
    if (history.length > 7) {
        history.shift();
    }
    localStorage.setItem(SCORES_KEY, JSON.stringify(history));
    return history;
}

function renderScoreBoxes(scores) {
    scoreHistory.innerHTML = "";
    scores.forEach((value) => {
        const span = document.createElement("span");
        span.className = "score-box";
        span.textContent = value;
        span.style.background = scoreColor(value);
        scoreHistory.appendChild(span);
    });
}

function scoreColor(value) {
    if (value >= 80) return "rgba(74, 222, 128, 0.6)";
    if (value >= 60) return "rgba(250, 204, 21, 0.6)";
    return "rgba(248, 113, 113, 0.6)";
}

(function hydrateFromStorage() {
    const streak = Number(localStorage.getItem(STREAK_KEY)) || 0;
    const scores = JSON.parse(localStorage.getItem(SCORES_KEY) || "[]");
    streakValue.textContent = `${streak} day${streak === 1 ? "" : "s"}`;
    renderScoreBoxes(scores);
    if (scores.length) {
        resultsCard.hidden = false;
    }
})();
