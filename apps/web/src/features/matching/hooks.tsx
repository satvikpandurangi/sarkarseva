"use client";
import {
  createContext,
  useContext,
  useState,
  useCallback,
  useRef,
  type ReactNode,
} from "react";
import { api } from "@/lib/api";
import { useI18n } from "@/i18n/client";
import type { MatchesResponse, ProfileFacts } from "@/lib/api/contracts";
function useMatchingState() {
  const { locale } = useI18n();
  const revision = useRef(0);
  const [key, setKey] = useState("");
  const [matches, setMatches] = useState<MatchesResponse | null>(null);
  const rematch = useCallback(
    async (sessionId: string, facts: ProfileFacts) => {
      const currentRevision = revision.current;
      const response = await api.matches(sessionId, facts, locale);
      if (currentRevision === revision.current) {
        setMatches(response);
        setKey(JSON.stringify({ sessionId, facts }));
      }
      return response;
    },
    [locale],
  );
  function reset() {
    revision.current++;
    setMatches(null);
    setKey("");
  }
  return { key, matches, rematch, reset };
}
const Context = createContext<ReturnType<typeof useMatchingState> | null>(null);
export function MatchingProvider({ children }: { children: ReactNode }) {
  const value = useMatchingState();
  return <Context.Provider value={value}>{children}</Context.Provider>;
}
export function useMatching() {
  const value = useContext(Context);
  if (!value) throw new Error("Matching provider is missing");
  return value;
}
