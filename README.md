# DriveNext — Java / Vaadin Flow migration

This separate branch migrates the portal from React and Express to Java 21, Spring Boot 3.5 and Vaadin Flow 24. The original cinematic branch is untouched. The Java production build and 24 automated tests pass. Browser visual checks and live eSignet end-to-end verification remain separate manual checks.

## Local startup (Windows / IntelliJ)

1. Install Java 21 and Maven 3.9 or newer, and ensure both are on PATH.
2. Copy .env.example to .env. Set the registered client ID, existing RP signing JWK path, expected issuer, callback origin and optional UserInfo encryption key. Keep all keys in secrets/ (gitignored). The existing signing key is reused; do not generate a different key unless registering its public key in eSignet.
3. For the custom sign-in cinematic artwork, install the previously supplied approved racing media files at src/main/resources/META-INF/resources/media/racing-signin-poster.webp and racing-signin-loop.mp4. They were not committed in the original branch either.
4. Run mvn clean spring-boot:run. Open http://localhost:8080.
5. For a production bundle run mvn clean package -Pproduction and java -jar target/drivenext-1.0.0-SNAPSHOT.jar.

Vaadin manages npm/Vite internally to bundle its web components and the official eSignet SDK, fonts and a small browser adapter. There is no React/Angular application or Node.js server. The build needs Maven Central and npm registry access. Vaadin may provision Node automatically.

## Configuration and migration structure

- config/EsignetConfig.java: environment and .env overrides, trusted HTTPS endpoints, signing and encryption keys.
- config/SecurityConfig.java: Spring Security and Vaadin request protections.
- controller/AuthController.java: health, configured/profile status and registered callback.
- service/EsignetService.java: signed client assertion, token exchange, PKCE, nonce, signature/issuer/audience/subject validation and UserInfo JWE/JWT.
- service/ProfileService.java: dynamic claims, aliases and filtering from profile-config.json; edit the root JSON before a new sign-in. Optional PROFILE_CONFIG_FILE environment override. Maven packages this same root file as a classpath fallback; there is no second source copy.
- security/OidcTransaction.java and PortalSession.java: server-side one-use authentication transaction and 30-minute demo session.
- service/LicenceService.java: server-side application validation, temporary applications, maximum five requests.
- service/LanguageService.java: original JSON translations.
- ui/PortalView.java, DriverProfileView.java, Node.java and IconArt.java: server-managed Vaadin UI, original racing styles, imagery, forms and dashboard. frontend/browser-bridge.js provides the official SDK adapter and browser-only visual effects.
- src/main/resources/META-INF/resources: existing local images, video, translations and CSS.

Callback remains http://localhost:8080/api/auth/callback. The code is validated against the session and removed from the browser URL before exchange; tokens and keys remain server-side. The Java UI calls services directly through Vaadin server events, so the old Express /fetchUserInfo, /api/auth/start and /api/auth/par browser REST calls are replaced with Java methods, rather than independently exposed. PAR is supported via the official SDK callback. The application uses HTTP session authorization checks, not a database or a production licensing backend. For HTTPS deployments set SESSION_COOKIE_SECURE=true and APP_ORIGIN to the registered HTTPS origin.

## Verification and known differences

Run mvn test and mvn clean package -Pproduction. Start the old and new branches separately to compare desktop and mobile screens; test login, consent, all languages and forms against the real registered client. Forms now use Vaadin field/dialog components styled to fit the original design. Exact visual parity and live eSignet interoperability have not been established. JWE JSON serialization support is limited to protected algorithm headers (optional matching recipient kid); unsupported header/AAD variants fail closed. In strict mode, signed UserInfo must verify against the configured trusted key. For local HTTP loopback demonstrations, the default Health Portal compatibility mode decodes (or decrypts and decodes) the UserInfo payload obtained directly from the configured HTTPS endpoint, without independently verifying the UserInfo JWT signature. It retains verified ID tokens and subject matching. This is a deliberate demo-only compatibility choice, not a production security equivalent. Legacy eSignet KYC payloads may omit issuer and audience when ESIGNET_ALLOW_LEGACY_USERINFO_CLAIMS=true (default for this eSignet demo); present claims must match expected values. Set false for strict OIDC compliance. ID token checks and UserInfo subject matching remain mandatory. For an independently trusted identity-system KYC signer, optionally provision ESIGNET_USERINFO_JWKS_FILE and expected ESIGNET_USERINFO_ISSUER / ESIGNET_USERINFO_AUDIENCE; never use key material or key URLs from an untrusted token. Authentication failures are reported by stage with safe reason codes, without logging tokens, private keys, provider response bodies or PII. The original profile assets are kept locally; optional approved sign-in clip requires installation. No real licence/appointment is issued, and no real application records are persisted.

Original media credits: see src/main/resources/META-INF/resources/media/README.md.

### UserInfo signature troubleshooting
The ID-token JWKS can differ from the full MOSIP OAuth JWKS. In strict mode the Java portal verifies UserInfo against the configured JWKS first, then (only for UserInfo) the same-origin full OAuth JWKS at ESIGNET_SERVICE_URL + /oauth/.well-known/jwks.json, configurable through ESIGNET_USERINFO_JWKS_URL. The full endpoint includes authenticator KYC signing certificates when the deployed eSignet plugin exposes them. If key IDs differ, other trusted RSA verification keys may be tried for UserInfo; cryptographic verification remains mandatory. If neither endpoint publishes the actual signer, obtain the independently trusted KYC public JWKS from the environment administrator and set ESIGNET_USERINFO_JWKS_FILE. No token-provided key or URL is trusted. For local demonstration only, the default ESIGNET_USERINFO_MODE=health-portal follows the Health Services relying party backend's jose.decodeJwt behavior. Set ESIGNET_USERINFO_MODE=strict to require independent UserInfo signature verification locally. Non-loopback origins default to strict and reject health-portal mode. Never disable TLS certificate validation, ID-token verification or subject matching. Never upload private keys.

### Clean local development
Vaadin's developer overlay and Copilot are disabled through application.properties. The existing development build remains available. The original CSS needed by the licence animation and tracker, the official eSignet browser adapter, translations, media, tests and Docker/CI files are intentionally retained. Maven generates target/ and Vaadin generates frontend build files and node_modules as necessary; these are not application source and are ignored by Git. Do not delete .env or secrets/.

## Why a Java/Vaadin project still contains browser JavaScript

The only maintained JavaScript source is `frontend/browser-bridge.js`. Vaadin loads it through `@JsModule` in `PortalView.java`; it connects the official eSignet SDK to Java callbacks, starts the authentication loading transition, controls video visibility/reduced-motion behavior and applies pointer-based card tilt. Removing it would break sign-in and visual effects. It contains no backend, application state store, React components or business validation. The obsolete welcome/skip-intro code and its CSS have been removed.

`@NpmPackage` annotations declare the official MOSIP button and locally bundled fonts. Vaadin itself uses npm/Vite to build browser web components. CI's Node setup is build tooling required by Vaadin; the deployed application runs on Java alone. The Vaadin-generated `package.json` and `package-lock.json` are tracked build inputs. The lockfile pins exact npm dependency versions. Compiler declarations and the small Vite configuration are tracked as build configuration; they do not define a TypeScript application. `node_modules`, generated frontend code and compiled bundles remain ignored. See `BUILD-FILES.md` for the complete policy.

The old `mock-relying-party-service`, `mock-relying-party-ui`, Node tests, key-generation script, root `public`, React entry point and hand-written Vite application configuration are absent from this branch. Media, CSS, locale JSON and `profile-config.json` remain necessary resources. Use GitHub's **java-vaadin-migration** branch to review Java code; other branches intentionally preserve their original history.

React integration is explicitly disabled in both the Vaadin Maven plugin (`reactEnable=false`) and runtime (`vaadin.react.enable=false`). The portal uses Java Flow routes and Vaadin Router; generated React integration dependencies are unnecessary for this Vaadin 24 project. See [Vaadin Maven configuration](https://vaadin.com/docs/latest/flow/configuration/maven).

Cleanup validation: `mvn -B -ntp clean verify -Pproduction` passed with 24 tests and executable JAR packaging. The packaged JAR responded successfully at the homepage and health endpoint during an HTTP-only smoke check. No browser or preview was opened.

CI and Docker builds use `"-Pproduction,ci"`; the `ci` profile selects Vaadin `ciBuild=true` (npm ci), which rejects manifest/lockfile mismatches. For intentional dependency updates use `mvn clean verify -Pproduction` first, review both package files and commit them together.
