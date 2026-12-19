import { createContext, useContext, useMemo, useState } from "react";
import { clearSession, readSession, saveSession } from "../utils/session";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => readSession());

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user?.token),
      login: (data) => {
        saveSession(data);
        setUser(readSession());
      },
      logout: () => {
        clearSession();
        setUser(null);
      },
    }),
    [user]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
