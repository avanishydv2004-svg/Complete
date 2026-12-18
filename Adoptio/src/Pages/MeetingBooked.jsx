import { useLocation, useNavigate } from "react-router-dom";

const formatMeetingDate = (date) =>
  new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
    weekday: "long",
    day: "2-digit",
    month: "short",
    year: "numeric",
  });

const MeetingBooked = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const requests = location.state?.requests || [];

  if (requests.length === 0) {
    return (
      <div className="not-found">
        <p>No meeting data found.</p>
        <button className="btn-primary" onClick={() => navigate("/order-history")}>
          Go to My Orders
        </button>
      </div>
    );
  }

  const first = requests[0];

  const handleDownload = () => {
    const content = `
PETADOPT - SHELTER MEETING SLIP
--------------------------------
Request ID(s): ${requests.map((r) => r.id).join(", ")}
Name: ${first.fullName}
Mobile: ${first.mobile}

Pets to meet: ${requests.map((r) => `${r.petName} (Pet ID: ${r.petId})`).join("; ")}

Meeting Date: ${formatMeetingDate(first.meetingDate)}
Meeting Time: ${first.meetingTime}

Shelter Address: PetAdopt Main Center, Plot No. 42, Green Park Road, Near City Mall, Mumbai - 400001
Shelter Contact: +91 98765 43210
Visiting Hours: 10:00 AM to 06:00 PM (Mon - Sat)

Please carry a Govt Photo ID. After the meeting, you can adopt the pet from My Orders.
    `;
    const blob = new Blob([content], { type: "text/plain" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "meeting-slip.txt";
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="confirmation-page">
      <h2 className="confirmation-title">📅 Meeting Booked</h2>

      <div className="confirmation-section">
        <h3 className="section-title">🐾 Pets You Will Meet</h3>
        {requests.map((r) => (
          <div className="pet-info-item" key={r.id}>
            <img src={r.petImage} alt={r.petName} />
            <div className="pet-info-details">
              <strong>{r.petName}</strong>
              <p>Request ID: {r.id} | Pet ID: {r.petId}</p>
            </div>
            <span className="pet-info-fee">₹{r.unitPrice}</span>
          </div>
        ))}
      </div>

      <div className="payment-status-box">
        <h3 className="section-title">📅 Your Meeting</h3>
        <p><strong>Date:</strong> {formatMeetingDate(first.meetingDate)}</p>
        <p><strong>Time:</strong> {first.meetingTime}</p>
        <p>
          <strong>Status:</strong>{" "}
          <span className="status-badge status-reserved">MEETING SCHEDULED</span>
        </p>
      </div>

      <div className="pickup-box">
        <h3 className="section-title">📍 Shelter Address</h3>
        <p><strong>Address:</strong> PetAdopt Main Center, Plot No. 42, Green Park Road, Near City Mall, Mumbai - 400001</p>
        <p><strong>Shelter Mobile No:</strong> +91 98765 43210</p>
        <p><strong>Visiting Hours:</strong> 10:00 AM to 06:00 PM (Mon - Sat)</p>
        <hr />
        <p><strong>Please carry:</strong> A Govt Photo ID.</p>
      </div>

      <div className="pickup-box">
        <h3 className="section-title">➡️ What Happens Next</h3>
        <p>1. Visit the shelter on your meeting date and time, and meet the pet.</p>
        <p>2. The shelter will mark your meeting as done.</p>
        <p>3. Open <strong>My Orders</strong> and click <strong>Proceed to Adopt</strong>. You can then pay online or adopt at the shelter.</p>
        <p>4. If you do not like the pet, you can simply cancel from My Orders. No payment is taken before the meeting.</p>
      </div>

      <div className="confirmation-btn-group">
        <button className="btn-download" onClick={handleDownload}>⬇️ Download Meeting Slip</button>
        <button className="btn-print" onClick={() => navigate("/order-history")}>Go to My Orders</button>
      </div>

      <button className="btn-home-full" onClick={() => navigate("/")}>Back to Home</button>
    </div>
  );
};

export default MeetingBooked;