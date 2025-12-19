# Project01 — JavaFX Login & MFA

A simple desktop JavaFX application demonstrating sign-up / login flow with password hashing and a minimal authenticator-style MFA integration (link-based).

## Start

Prerequisites:
- **Java 21** (JDK)
- **Maven**

Build:
```bash
./mvnw -DskipTests package
```

Run (desktop GUI):
```bash
./mvnw -DskipTests javafx:run
```

## What the app does
- Sign up: stores an **encrypted email** and a **bcrypt password hash** in `users.txt`.
- Login: verifies email (encrypted) + bcrypt password, then runs an **authenticator-style MFA** flow (link-based for non-web) per your assignment instructions.

MFA behavior (high-level):
- On successful password validation the app calls GET /mfa/setup/link/[EMAIL] to obtain an otpauth:// link.
- The link is shown in the MFA modal (user copies it into their authenticator or into a browser).
- The user reads the 6-digit code from the authenticator and enters it in the modal.
- The modal POSTs {"id":"[EMAIL]","code":"[CODE]"} to /mfa/verify/auth and proceeds only if the service returns TRUE.


## Files & Data
- `users.example.txt` — example line showing file format:

- `users.txt` — the runtime user store (one user per line; format: `encryptedEmail,bcryptHash,firstName,lastName`). This file is empty by default. 

Use the app's **Sign Up** screen to create users (this ensures encryption + hashing are done correctly).
