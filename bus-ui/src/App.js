import React, { useState } from "react";

function App() {
  const [data, setData] = useState([]);         
  const [valid, setValid] = useState([]);       
  const [invalid, setInvalid] = useState([]);   
  const [error, setError] = useState(null);

  const handleFileUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    const text = await file.text();

    const rows = text
      .split("\n")
      .map((r) => r.trim())
      .filter(Boolean);

    const bookings = rows.map((row) => {
      const parts = row.split(/\s+/);
      const bookingId = parts[0] ?? "";
      const seatsStr = parts.slice(1).join(" ") ?? "";
      const seats = seatsStr
        .split(",")
        .map((s) => s.trim())
        .filter(Boolean);
      return { bookingId, seats };
    });

    setData(bookings);
  };

  const generateSequence = async () => {
    setError(null);
    setValid([]);
    setInvalid([]);

    try {
      const response = await fetch("http://localhost:8080/boarding/sequence", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });

      if (!response.ok) {
        const text = await response.text();
        throw new Error(`Server error ${response.status}: ${text}`);
      }

      const result = await response.json();
      console.log("API result:", result);

      if (result && typeof result === "object" && !Array.isArray(result)) {
        setValid(Array.isArray(result.valid) ? result.valid : []);
        setInvalid(Array.isArray(result.invalid) ? result.invalid : []);
      } else if (Array.isArray(result)) {
        setValid(result);
      } else {
        setError("Unexpected response format from server.");
        console.error("Unexpected response:", result);
      }
    } catch (err) {
      console.error(err);
      setError(err.message || "Network error");
    }
  };

  return (
    <div style={{ padding: 20 }}>
      <h2>Bus Boarding Sequence Generator</h2>

      <input type="file" accept=".txt,.csv" onChange={handleFileUpload} />

      <button onClick={generateSequence} style={{ marginLeft: 8 }}>
        Generate Sequence
      </button>

      {error && (
        <div style={{ color: "red", marginTop: 12 }}>
          Error: {error}
        </div>
      )}

      <h3 style={{ marginTop: 20 }}>Valid Boarding Order</h3>
      {valid.length === 0 ? (
        <div>No valid results yet.</div>
      ) : (
        <table border="1" cellPadding="8">
          <thead>
            <tr>
              <th>Seq</th>
              <th>Booking ID</th>
            </tr>
          </thead>
          <tbody>
            {valid.map((r, idx) => (
              <tr key={r.bookingId ?? idx}>
                <td>{r.sequence ?? idx + 1}</td>
                <td>{r.bookingId}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <h3 style={{ marginTop: 20 }}>Invalid Bookings</h3>
      {invalid.length === 0 ? (
        <div>No invalid bookings.</div>
      ) : (
        <table border="1" cellPadding="8">
          <thead>
            <tr>
              <th>Booking ID</th>
              <th>Status</th>
              <th>Invalid Seat</th>
            </tr>
          </thead>
          <tbody>
            {invalid.map((rec, idx) => (
              <tr key={rec.bookingId ?? idx}>
                <td>{rec.bookingId}</td>
                <td>{rec.status}</td>
                <td>{rec.invalidSeat}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default App;
