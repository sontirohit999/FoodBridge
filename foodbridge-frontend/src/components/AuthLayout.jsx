import { LeafLogo } from "./Icons";

export default function AuthLayout({ heading, subheading, children, footer }) {
  return (
    <div className="auth-page">
      <section className="auth-hero">
        <div className="auth-hero-brand">
          <span className="auth-hero-logo-box">
            <LeafLogo size={22} />
          </span>
          FoodBridge
        </div>
        <div className="auth-hero-body">
          <h1 className="auth-hero-title">Rescue surplus food before it is wasted.</h1>
          <p className="auth-hero-copy">
            Connect donor kitchens with community organizations and volunteer couriers in one
            coordinated workspace.
          </p>
          <div className="auth-feature-list">
            <div className="auth-feature-item">
              <strong>Donors</strong>
              <span>Publish leftover meals with expiry, allergens, and pickup details.</span>
            </div>
            <div className="auth-feature-item">
              <strong>Recipients</strong>
              <span>Reserve what your community can use and track every pickup.</span>
            </div>
            <div className="auth-feature-item">
              <strong>Volunteers</strong>
              <span>Collect confirmed donations and close the loop with verification.</span>
            </div>
          </div>
        </div>
        <div className="auth-hero-footer">
          <span>Secure JWT access</span>
          <span>Role-based workspaces</span>
          <span>Live pickup tracking</span>
        </div>
      </section>
      <section className="auth-panel">
        <div className="auth-card">
          <div className="auth-mobile-brand">
            <LeafLogo size={22} />
            FoodBridge
          </div>
          <div>
            <h2 className="auth-heading">{heading}</h2>
            <p className="auth-subheading">{subheading}</p>
          </div>
          {children}
          {footer}
        </div>
      </section>
    </div>
  );
}
