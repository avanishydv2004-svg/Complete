import { useState } from "react";
import { useNavigate, useLocation, Link } from "react-router-dom";
import { payForAdoptions } from "../services/adoptionService";
import { getAllPets } from "../services/petService";
import { createAdoptionPaymentOrder, openRazorpayCheckout } from "../services/paymentService";
import { getApiError } from "../services/apiHelper";

const Payment = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const user = JSON.parse(localStorage.getItem("currentUser"));

  // My Orders ke "Proceed to Adopt" se aayi hui requests (meeting ho chuki)
  const requests = location.state?.requests || [];

  const [paymentMethod, setPaymentMethod] = useState("online");
  const [payError, setPayError] = useState("");
  const [paying, setPaying] = useState(false);

  if (requests.length === 0) {
    return (
      <div className="not-found">
        <p>No order data found.</p>
        <Link to="/order-history" className="btn-primary">Go to My Orders</Link>
      </div>
    );
  }

  const totalFee = requests.reduce((sum, r) => sum + r.unitPrice * r.quantity, 0);

  const handlePayment = async () => {
    setPayError("");
    setPaying(true);

    try {
      const requestIds = requests.map((r) => r.id);
      let razorpayDetails = {};

      if (paymentMethod === "online") {
        // 1. Backend se Razorpay order banwao
        const order = await createAdoptionPaymentOrder({ userId: user.id, requestIds });

        // 2. Razorpay popup kholo (card / UPI / net banking)
        const response = await openRazorpayCheckout({
          order,
          user,
          description: "Pet adoption fee",
        });

        razorpayDetails = {
          razorpayOrderId: response.razorpay_order_id,
          razorpayPaymentId: response.razorpay_payment_id,
          razorpaySignature: response.razorpay_signature,
        };
      }

      // 3. Backend payment verify karke adoption pakka karta hai
      const paid = await payForAdoptions({
        userId: user.id,
        requestIds,
        paymentMode: paymentMethod,
        ...razorpayDetails,
      });

      // Pet ki jaankari (breed, age, vaccination) confirmation page ke liye
      let items = [];

      try {
        const pets = await getAllPets();
        items = pets.filter((pet) => paid.some((r) => r.petId === pet.id));
      } catch {
        items = [];
      }

      navigate("/confirmation", { state: { requests: paid, items } });
    } catch (error) {
      if (error.isPaymentError) {
        setPayError(error.message);
      } else {
        const { fieldErrors, message } = getApiError(error);
        const otherMessages = Object.values(fieldErrors);

        setPayError([message, ...otherMessages].filter(Boolean).join(" "));
      }
    } finally {
      setPaying(false);
    }
  };

  return (
    <div className="form-container">
      <div className="payment-page">
        <h2>Select Payment Option</h2>
        <p className="hint-text">
          Your meeting with the shelter is complete. Choose how you want to adopt your pet.
        </p>

        <div className="order-summary-box">
          <h3>Order Summary:</h3>
          {requests.map((r) => (
            <div className="order-item" key={r.id}>
              <span>{r.petName}</span>
              <span>₹{r.unitPrice * r.quantity}</span>
            </div>
          ))}
          <div className="order-total">
            <span>Total Payable Amount:</span>
            <span>₹{totalFee}</span>
          </div>
        </div>

        <h3 className="payment-heading">Choose Payment Method:</h3>

        <label className={`payment-option ${paymentMethod === "online" ? "payment-option-active" : ""}`}>
          <div className="payment-option-header">
            <input
              type="radio"
              name="paymentMethod"
              value="online"
              checked={paymentMethod === "online"}
              onChange={() => setPaymentMethod("online")}
            />
            <span>💳 <strong>Online Payment (Razorpay)</strong></span>
          </div>
          <p className="payment-option-desc">
            Pay securely now using UPI, Debit/Credit Card or Net Banking. A Razorpay payment window will open.
          </p>
        </label>

        <label className={`payment-option ${paymentMethod === "reserve" ? "payment-option-active" : ""}`}>
          <div className="payment-option-header">
            <input
              type="radio"
              name="paymentMethod"
              value="reserve"
              checked={paymentMethod === "reserve"}
              onChange={() => setPaymentMethod("reserve")}
            />
            <span>🏠 <strong>Adopt at Shelter (Pay at the Shelter)</strong></span>
          </div>
          <p className="payment-option-desc">
            The pet will be adopted in your name. Pay the adoption fee directly at the shelter and take your pet home.
          </p>
        </label>

        {payError && <p className="error-text">{payError}</p>}

        <div className="payment-btn-group">
          <button onClick={handlePayment} className="btn-pay" disabled={paying}>
            {paying ? "Processing..." : "Confirm Adoption"}
          </button>
          <button onClick={() => navigate("/order-history")} className="btn-back-form" disabled={paying}>
            Back to My Orders
          </button>
        </div>
      </div>
    </div>
  );
};

export default Payment;