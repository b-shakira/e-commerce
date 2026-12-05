function ProfilePage({ profile, setProfile, profileLoading, onSave, busy }) {
  if (profileLoading || !profile) {
    return <section className="content-section"><div className="empty-state">Loading your profile...</div></section>;
  }

  return (
    <section className="content-section narrow-content">
      <div className="section-heading">
        <div><span className="eyebrow">Your account</span><h1>Your profile</h1></div>
      </div>
      <form className="form-card profile-form" onSubmit={onSave}>
        <label>Username<input value={profile.username || ""} readOnly /></label>
        <label>Email<input value={profile.email || ""} readOnly /></label>
        <label>Full name
          <input
            value={profile.fullName || ""}
            onChange={(event) => setProfile({ ...profile, fullName: event.target.value })}
            maxLength="100"
            required
          />
        </label>
        <label>Address
          <textarea
            rows="3"
            value={profile.address || ""}
            onChange={(event) => setProfile({ ...profile, address: event.target.value })}
            maxLength="255"
          />
        </label>
        <button className="button button-dark button-full" type="submit" disabled={busy}>
          {busy ? "Saving..." : "Save profile"}
        </button>
      </form>
    </section>
  );
}

export default ProfilePage;
