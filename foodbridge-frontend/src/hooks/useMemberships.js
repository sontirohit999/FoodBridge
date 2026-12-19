import { useMemo } from "react";
import { memberApi } from "../services/api";
import { useAuth } from "../context/AuthContext";
import useAsync from "./useAsync";

export default function useMemberships() {
  const { user } = useAuth();
  const query = useAsync(() => memberApi.getAll(), []);

  const mine = useMemo(() => {
    const list = Array.isArray(query.data) ? query.data : [];
    return list.filter((m) => String(m.userId) === String(user?.userId));
  }, [query.data, user?.userId]);

  const byRole = useMemo(
    () => mine.filter((m) => (m.memberRole || "").toUpperCase() === user?.role),
    [mine, user?.role]
  );

  return { ...query, mine, byRole };
}
