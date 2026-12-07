# Mosiland Citizen Services — Design 02

A cinematic interstellar citizen-services identity verification portal using Java 17 / Spring Boot / Vaadin Flow identity portal. The `mosiland-design-02` branch has its own design, identity dashboard and local SVG artwork. The existing eSignet authorization, callback, PKCE, nonce, token exchange, consented UserInfo, claim configuration, session management and Java sign-in component are retained. The driving licence application UI is deliberately not exposed here.

## Local run
Use the existing registered client configuration and keys in .env and secrets/. Keep the callback at http://localhost:8080/api/auth/callback and connect the authorized identity-provider network. Run:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn clean spring-boot:run
```

Alternatively: `docker compose up --build -d`. Stop other portal instances on port 8080 first. Open http://localhost:8080. For simultaneous deployments, each portal needs its own configured origin and registered callback. Provider branding is configured separately in eSignet client registration.

## UI
PortalView, IdentityProfileView, WelcomeIntro and the reusable EsignetSignInButton are Java Flow components. The original 3-second per-tab welcome behavior is retained with a Mosiland design. CSS perspective, transforms, orbit animations, layered nebulae and original SVG planet and spacecraft illustrations create dimensional effects; they are not a real 3D engine or live space telemetry. Reduced-motion settings are respected. There is no React/TypeScript application or standalone custom JavaScript file; Vaadin builds its own browser runtime.

The profile displays only data returned with consent. The authenticated-session indicator reflects the completed eSignet flow, not an independent document or citizenship verification. No extra identity claims or fabricated identity data are added. The inherited local Health Services UserInfo mode and strict shared-deployment mode are unchanged. Existing login configuration is reused; do not commit credentials.

## Design archive
Design 01 is preserved on `mosiland-design-01` (commit 7ede305d9b5995cd593573e44055a2eb1d7bfc7e). Design 02 adds original shaded vector artwork, a layered planet/nebula, an alien ambassador, moving asteroid belt, starship, engine illumination and perspective depth. These are cinematic CSS/SVG simulations rather than photoreal rendered 3D or literal higher-dimensional graphics. Citizen services currently consists of authentication, consent and identity-profile review; no external services or eligibility determinations are added.
