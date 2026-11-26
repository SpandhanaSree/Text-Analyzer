
import { useState } from "react";
import "./App.css";

function App() {
  const [text, setText] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [excludeStopWords, setExcludeStopWords] = useState(false);

  const analyzeText = async () => {
    setError("");
    setResult(null);

    if (!text.trim()) {
      setError("Text is required");
      return;
    }

    setLoading(true);

    try {
      const response = await fetch(
        "https://text-analyzer-backend-zyqt.onrender.com/api/analyze",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
  text,
  excludeStopWords,
}),
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "Something went wrong");
      }

      setResult(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const stats = result
    ? [
        { label: "Words", value: result.words },
        { label: "Sentences", value: result.sentences },
        { label: "Unique Words", value: result.uniqueWords },
        { label: "Reading Time", value: `${result.readingTimeSeconds}s` },
        { label: "Longest Word", value: result.longestWord || "—" },
      ]
    : [];

  const highestCount = result
    ? Math.max(...result.topWords.map((item) => item.count), 1)
    : 1;

  return (
    <div className="app">
      <header className="header">
        <h1>Text Analyzer</h1>
        <p>Discover insights hidden in your text.</p>
      </header>

      <main className="container">
        <section className="input-section">
          <h2>Enter Your Text</h2>

          <textarea
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="Start typing or paste your text here..."
          />
          <label className="stopword-option">
  <input
    type="checkbox"
    checked={excludeStopWords}
    onChange={(e) => setExcludeStopWords(e.target.checked)}
  />
  Exclude common stop words
</label>

          <div className="input-footer">
            <span>Characters: {text.length}</span>

            <button onClick={analyzeText} disabled={loading}>
              {loading ? "Analyzing..." : "Analyze Text"}
            </button>
          </div>

          {error && <p className="error">{error}</p>}
        </section>

        {result && (
          <>
            <section className="stats-section">
              <h2>Text Statistics</h2>

              <div className="stats-grid">
                {stats.map((stat) => (
                  <div className="stat-card" key={stat.label}>
                    <p>{stat.label}</p>
                    <h3>{stat.value}</h3>
                  </div>
                ))}
              </div>
            </section>

            <section className="words-section">
              <h2>Top 5 Most Used Words</h2>

              {result.topWords.length === 0 ? (
                <p>No words to display.</p>
              ) : (
                result.topWords.map((item) => (
                  <div className="word-row" key={item.word}>
                    <span className="word-name">{item.word}</span>

                    <div className="bar-container">
                      <div
                        className="bar"
                        style={{
                          width: `${(item.count / highestCount) * 100}%`,
                        }}
                      />
                    </div>

                    <span className="word-count">{item.count}</span>
                  </div>
                ))
              )}
            </section>
          </>
        )}
      </main>
    </div>
  );
}

export default App;
