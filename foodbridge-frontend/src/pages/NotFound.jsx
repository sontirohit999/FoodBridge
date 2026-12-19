import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <div className="empty-state">
      <h3>Page not found</h3>
      <p>That route does not exist in FoodBridge.</p>
      <Link className="btn btn-primary" to="/login">Back to sign in</Link>
    </div>
  );
}
