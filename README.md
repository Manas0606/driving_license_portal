# DriveNext — Java / Vaadin Flow
Independent Java-only application source migration from the original React/Express portal. This is a demonstration, not an official licensing authority.

## Run locally (Windows CMD)
Install JDK 17 and Maven 3.9+, connect the authorized MOSIP WireGuard VPN, then:
```cmd
copy .env.example .env
mkdir secrets
```
Place the registered RSA private JWK at secrets/client.jwk and configure .env (reuse existing credentials from your local checkout, never commit them). Register or retain http://localhost:8080/api/auth/callback.
```cmd
mvn clean test
mvn spring-boot:run
```
Open http://localhost:8080. Diagnostics: http://localhost:8080/api/health?probe=1.
Production: mvn -Pproduction clean package, then java -jar target/drivenext-1.0.0-SNAPSHOT.jar. Docker: docker compose up --build.
Vaadin generates its browser bundle; it may install Node/npm for frontend compilation. No custom JavaScript, React, JSX or TypeScript is maintained. CSS and SVG are declarative visual assets. Use a Java server rather than the previous static Vercel deployment.

## Architecture
- ui: Java Vaadin components, six existing languages, profile, forms and application tracker.
- auth: server-side eSignet OIDC authorization, PKCE, state, nonce, private_key_jwt, PAR, signed ID token verification, UserInfo JSON/JWT/JWE, subject check.
- profile: configurable allowlisted claims with verified-claims support and address/photo rendering.
- domain: validated demo application requests, max five per login.
- Session: server-side identity and requests, 30-minute absolute profile expiry, local logout; provider logout is not performed.
- Theme: original Design 07 car artwork converted to standalone SVG with CSS motion and responsive gold/black Vaadin theme. Not a pixel-identical React reproduction.
- Login: native Java Vaadin button uses the existing logo and OIDC parameters rather than the JavaScript SDK; provider consent remains on eSignet.
- Configure claims in config/profile-config.json. Existing locales are in src/main/resources/locales.
- The original JS APIs were replaced by server-side Java methods; callback and health remain HTTP endpoints. Browser sessionStorage is no longer used.

The provider must permit the existing client, claims, scopes, PKCE and exact callback. Signed UserInfo JWTs are verified against the configured issuer and audience; encrypted UserInfo requires the separate RSA decryption key. Live interoperability requires testing in the authorized demo environment. Use HTTPS and SESSION_COOKIE_SECURE=true when deploying outside localhost.
