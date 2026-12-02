import { api } from "./client";
import type { LoginResponse, User } from "../types";

export function login(username: string, password: string): Promise<LoginResponse> {
  return api<LoginResponse>("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });
}

export function fetchMe(): Promise<User> {
  return api<User>("/api/me");
}
