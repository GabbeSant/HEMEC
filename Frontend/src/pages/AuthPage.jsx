import React, { useState } from "react";
import { demoMode, signIn } from "../services/api";
import hospitalImage from "../assets/imgs/vitalworks-hospital-ward-1338585_1920.jpg";
import "./AuthPage.css";

export default function AuthPage({ onLogin, notice }) {
  const [showPassword, setShowPassword] = useState(false);

  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = new FormData(form);
    if (busy) return;
    const username = String(values.get("username")).trim();
    setBusy(true);
    setError("");
    try {
      const user = demoMode
        ? { name: "Usuário de demonstração", email: username }
        : await signIn(username, String(values.get("password")));
      onLogin(user);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="auth-page" aria-labelledby="auth-title">
      <div className="auth-image">
        <img
          src={hospitalImage}
          alt="Leitos e equipamentos em uma sala hospitalar"
        />
        <div className="auth-welcome">
          <h2>Boas-vindas ao HEMEC.</h2>
          <p>
            Equipamentos, chamados e atendimentos reunidos para apoiar a rotina
            de quem cuida.
          </p>
        </div>
      </div>
      <div className="auth-panel">
        <div className="auth-content">
          <a href="#inicio" className="auth-back">
            Voltar ao início
          </a>
          <h1 id="auth-title">Entrar no HEMEC</h1>
          <p className="auth-description">
            Acesse o HEMEC para acompanhar a manutenção dos equipamentos.
          </p>
          {notice && <p role="status">{notice}</p>}
          <form onSubmit={submit}>
            <div className="auth-field">
              <label htmlFor="auth-email">{demoMode ? "E-mail" : "Usuário"}</label>
              <input
                id="auth-email"
                name="username"
                type={demoMode ? "email" : "text"}
                autoComplete="username"
                required
                maxLength={254}
                placeholder={demoMode ? "nome@exemplo.com" : undefined}
              />
            </div>
            <div className="auth-field">
              <label htmlFor="auth-password">Senha</label>
              <input
                id="auth-password"
                name="password"
                type={showPassword ? "text" : "password"}
                autoComplete="current-password"
                required
                minLength={demoMode ? 6 : undefined}
                aria-describedby="auth-password-hint"
              />
              <span id="auth-password-hint" className="auth-hint">
                {demoMode ? "Demonstração local. Use pelo menos 6 caracteres." : "Use a senha da sua conta."}
              </span>
            </div>
            <label className="auth-show-password">
              <input
                type="checkbox"
                checked={showPassword}
                onChange={(event) => setShowPassword(event.target.checked)}
              />
              Mostrar senha
            </label>
            {error && <p className="request-error" role="alert">{error}</p>}
            <button className="auth-submit" type="submit" disabled={busy}>
              {busy ? "Entrando…" : "Entrar"}
            </button>
          </form>
        </div>
      </div>
    </section>
  );
}
