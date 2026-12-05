function AccountPage({ authMode, setAuthMode, submitAuth, busy }) {
  return (
    <section className="account-layout">
      <div className="account-intro">
        <span className="eyebrow">Your everyday, elevated</span>
        <h1>{authMode === "login" ? "Welcome back." : "A good choice."}</h1>
        <p>Sign in to manage your bag and keep track of your orders.</p>
        <div className="account-note"><span>✳</span> One account, a smoother shopping experience.</div>
      </div>
      <form className="form-card auth-card" onSubmit={submitAuth}>
        <div className="form-card-heading">
          <span className="eyebrow">{authMode === "login" ? "Your account" : "Join the community"}</span>
          <h2>{authMode === "login" ? "Sign in" : "Create account"}</h2>
        </div>
        {authMode === "register" && (
          <>
            <label>Full name<input name="fullName" autoComplete="name" /></label>
            <label>Email<input name="email" type="email" autoComplete="email" required /></label>
          </>
        )}
        <label>Username<input name="username" autoComplete="username" required /></label>
        <label>Password<input name="password" type="password" autoComplete={authMode === "login" ? "current-password" : "new-password"} required /></label>
        {authMode === "register" && <label>Address<input name="address" autoComplete="street-address" /></label>}
        <button className="button button-dark button-full" type="submit" disabled={busy}>
          {busy ? "Please wait..." : authMode === "login" ? "Sign in" : "Create account"}
        </button>
        <p className="form-switch">
          {authMode === "login" ? "New here?" : "Already have an account?"}{" "}
          <button type="button" onClick={() => setAuthMode(authMode === "login" ? "register" : "login")}>
            {authMode === "login" ? "Create an account" : "Sign in"}
          </button>
        </p>
      </form>
    </section>
  );
}

export default AccountPage;
