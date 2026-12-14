HOMEDROID — OPENCODE MODULE

Full production implementation, browser UI, Android integration and GitHub contribution

You are an autonomous senior software engineer working on the Homedroid open-source project.

Your task is to implement a complete, secure and production-ready OpenCode integration into Homedroid.

This project must be suitable for the official Homedroid repository and reusable by the wider community.

Do not create a standalone replacement application. Integrate OpenCode into the existing project architecture.

1. PROJECT SOURCES

Original Homedroid repository:
https://github.com/sudiptacmd/homedroid

OpenCode repository:
https://github.com/anomalyco/opencode

Official OpenCode documentation:
https://opencode.ai/docs/cli/web/

Homedroid feature request:
https://github.com/sudiptacmd/homedroid/discussions/218

Use the repository currently opened in your working environment if it is already the correct fork.

Otherwise, ask me for my fork URL or guide me through cloning the official repository and creating a fork.

Never assume a GitHub username, hostname or personal device address.

Never push directly to the original repository.

Development branch:
feature/opencode-module

2. FIRST: INSPECT THE COMPLETE PROJECT

Before modifying files, read:

- AGENTS.md
- CONTRIBUTING.md
- README.md
- docs/i18n.md
- apps.json
- resources.json
- dashboard.html

Inspect all relevant existing architecture:

- Module installation and updates.
- Module supervisor.
- Persistent storage.
- Service management.
- Reverse proxy.
- Dashboard routing.
- Authentication.
- Tailscale integration.
- Existing port allocations.
- Dashboard module cards.
- Module status reporting.
- Tests.
- Android build configuration.

Follow the current repository instructions.

Do not invent APIs or architecture that already exists.

Prepare a concise implementation plan before editing.

3. MAIN OBJECTIVE

Integrate the REAL OpenCode application into Homedroid.

OpenCode must run as a persistent background service and expose its actual built-in browser interface.

The intended experience:

1. Install OpenCode from Homedroid Modules.
2. Start OpenCode.
3. Open its browser interface from the Homedroid dashboard.
4. Access it remotely through the existing Tailscale connection.
5. Configure an AI provider.
6. Create and manage projects.
7. Read, create and modify project files.
8. Preserve sessions, configuration and projects across restarts.

Do not implement only the OpenCode terminal.

Do not create a fake OpenCode dashboard.

Do not replace the original OpenCode web interface with a simplified imitation.

4. OPENCode INSTALLATION AND SERVER

Use the official OpenCode release.

Research the latest suitable stable release and verify:

- ARM64 compatibility.
- AMD64 compatibility.
- Alpine/proot compatibility.
- Runtime dependencies.
- libc requirements.
- Official release assets.
- Checksums.
- License.
- Configuration paths.
- Database paths.
- Web interface availability.

Pin an exact version.

Verify SHA-256 checksums.

Do not use unverified downloads or latest tags.

Use the actual OpenCode server command:

opencode serve

Use the appropriate supported hostname and port options for the selected version.

The server must:

- Run in the foreground under Homedroid's existing supervisor.
- Restart automatically when appropriate.
- Stop cleanly.
- Support readiness checks.
- Serve the actual OpenCode browser interface.
- Support API requests and WebSockets.
- Preserve sessions.
- Persist configuration.
- Avoid root privileges.

5. PORT ALLOCATION

Select a dedicated OpenCode internal port.

Before selecting it:

1. Inspect all ports already used by Homedroid.
2. Inspect existing module catalog entries.
3. Inspect internal services and reverse proxies.
4. Check for conflicts.
5. Select an available, suitable port.
6. Document the selected port centrally.

Do not assume a previously suggested port is available.

Do not hardcode a user's personal network configuration.

Prefer binding to 127.0.0.1 when the existing proxy architecture permits it.

If Android/proot networking requires a different binding, document and secure it.

The internal port must never be directly exposed to the public internet.

6. AUTHENTICATION AND USER CONFIGURATION

Implement an optional, user-configurable authentication setup.

In the Homedroid OpenCode module settings, provide:

- Enable/disable OpenCode password protection.
- Username field if supported by the selected OpenCode release.
- Password field.
- Password visibility toggle.
- Save configuration.
- Change password.
- Reset credentials.
- Authentication status.

IMPORTANT: OpenCode's documented native HTTP Basic authentication currently uses the fixed username "opencode" and a configurable password through OPENCODE_PASSWORD.

Do not pretend OpenCode natively supports arbitrary usernames.

If arbitrary usernames are requested, investigate whether a secure Homedroid authentication proxy can support them without breaking OpenCode pairing, cookies, API requests or WebSockets.

Otherwise, clearly expose the native OpenCode username and allow the user to configure the password.

Authentication behavior:

- Prefer authentication enabled by default.
- Allow users to disable OpenCode's own password only when the service remains restricted to trusted local/private access.
- Never expose an unauthenticated service publicly.
- If credentials are disabled, enforce network restrictions independently.
- Never generate a weak default password.
- Never expose passwords in logs.
- Never expose passwords in URLs.
- Never store credentials in plain-text dashboard responses.
- Persist generated credentials securely.
- Preserve credentials across restarts.
- Do not regenerate credentials on every restart.

Use official OpenCode authentication mechanisms.

Investigate the exact behavior of OPENCODE_PASSWORD and server pairing.

Do not invent unsupported authentication environment variables.

7. REAL BROWSER INTERFACE

The actual OpenCode web UI is essential.

Implement a dashboard action:

Open OpenCode

It must open the running OpenCode browser interface.

Test:

- Initial page.
- Static assets.
- JavaScript.
- CSS.
- API requests.
- Authentication.
- Login/session persistence.
- Browser navigation.
- WebSockets.
- File operations.
- Project selection.
- AI provider configuration.
- Error handling.

Do not declare success simply because the homepage loads.

8. TAILSCALE INTEGRATION

Integrate with the existing Homedroid Tailscale implementation.

The goal is to make OpenCode accessible through the user's existing Tailscale HTTPS connection.

Preferred route:

/opencode

The exact hostname must be determined dynamically from the user's existing configuration.

Never hardcode a hostname.

Requirements:

- Reuse the existing Tailscale installation.
- Reuse existing Serve configuration management.
- Do not create a second conflicting Tailscale manager.
- Do not overwrite existing routes.
- Do not reset the user's Tailscale configuration.
- Do not use Tailscale Funnel.
- Do not expose OpenCode to the public internet.

Investigate whether the selected Tailscale routing mechanism supports the OpenCode web application correctly under a path prefix.

IMPORTANT:

Many web applications assume they are hosted at /.

Simply forwarding /opencode to the OpenCode server might break root-relative asset URLs, API calls, redirects, cookies and WebSockets.

Test this carefully.

If path-based routing is supported, implement the complete prefix handling.

If it is not supported reliably:

- Investigate an appropriate reverse proxy.
- Implement correct path rewriting where necessary.
- Or offer a secure alternative route through the existing Homedroid architecture.

Do not silently claim /opencode works if only the initial HTML loads.

The existing Homedroid dashboard must continue working normally.

9. PERSISTENT STORAGE

Use Homedroid's existing storage architecture.

Persist:

- OpenCode sessions.
- Database.
- Global configuration.
- Project metadata.
- Server settings.
- Credentials.
- Relevant runtime state.

Use @data for persistent application configuration and databases.

Use @storage for user project libraries where appropriate.

Ensure:

- Restart does not delete data.
- Update does not delete data.
- Reinstallation can preserve existing data.
- Uninstall does not silently destroy user projects.
- No important information is stored only in temporary directories.

Allow users to work with multiple projects.

Do not expose the entire Android filesystem.

10. DASHBOARD INTEGRATION

Integrate OpenCode into all relevant project surfaces:

- apps.json
- resources.json
- Dashboard mock data.
- Module icon.
- MODULE_LOGOS.
- THIRD_PARTY.md.
- module-icons/LICENSES.txt.
- README.md.
- site/index.html.
- Tests.
- Required translations.

Follow AGENTS.md and docs/i18n.md.

The module card must include:

- OpenCode name.
- Description.
- Version.
- Installation status.
- Running status.
- Start/stop.
- Update.
- Settings.
- Authentication configuration.
- Open OpenCode button.

Display accurate server status.

Do not make the Open button available when the service is not ready.

Create an icon matching Homedroid's visual style.

Keep the existing dashboard design consistent.

11. FIRST-RUN EXPERIENCE

After installation:

1. Prepare persistent directories.
2. Generate secure credentials if needed.
3. Apply selected authentication settings.
4. Start OpenCode.
5. Wait for readiness.
6. Register the route.
7. Display the Open OpenCode button.
8. Show the user any required first-time configuration.

The user must be able to configure their own AI providers.

Do not assume any provider or API key is configured.

Never include API keys in the repository.

12. ANDROID AND LINUX COMPATIBILITY

Target unrooted Android devices first.

Prioritize ARM64.

Support AMD64 where upstream compatibility permits.

Investigate:

- Alpine.
- proot.
- Android filesystem permissions.
- Shared libraries.
- Runtime requirements.
- Process supervision.
- Network access.
- Storage bindings.

Do not require root.

Do not request unnecessary Android permissions.

If the upstream binary cannot work correctly, investigate alternatives before implementing a workaround.

13. TESTING

Add appropriate automated tests.

Test:

- Catalog validity.
- Version pinning.
- Checksum verification.
- Architecture detection.
- Installation.
- Failed installation cleanup.
- Start and stop.
- Restart.
- Persistent data.
- Credentials.
- Authentication.
- Reverse proxy.
- Path prefix.
- WebSockets.
- API.
- Browser assets.
- Tailscale integration.
- Dashboard integration.
- Updating.
- Uninstalling.

Run:

node --test tests/*.test.cjs

Run the Android checks specified by AGENTS.md.

Do not claim tests passed unless they were actually executed.

14. BUILD THE ANDROID APK

Build the actual modified Homedroid APK.

Inspect the build environment.

Follow official development setup instructions.

Use the correct JDK, Android SDK and NDK versions.

Run:

source tools/dev.sh

Then:

./gradlew testDebugUnitTest compileDebugKotlin lintDebug

Build:

./gradlew assembleDebug

Also build a release APK if supported.

Locate the real APK in:

app/build/outputs/apk/

Verify:

- Build succeeded.
- APK exists.
- APK is not empty.
- Package ID is correct.
- Changes are included.
- Existing functionality remains intact.

Do not generate fake APK files.

If the build environment cannot build Android applications, explain exactly what is missing and prepare the project for an external build.

15. REAL DEVICE TESTING

Where a device or emulator is available, install and test the generated APK.

Test:

1. Launch Homedroid.
2. Open Modules.
3. Install OpenCode.
4. Start the server.
5. Open the browser interface.
6. Configure credentials.
7. Configure an AI provider.
8. Create a test project.
9. Read a file.
10. Create a file.
11. Modify a file.
12. Test WebSockets.
13. Restart OpenCode.
14. Restart Homedroid.
15. Verify persistent sessions.
16. Test Tailscale access.
17. Test the preferred /opencode route.
18. Test authentication.
19. Test updating.
20. Test uninstalling.

Capture genuine screenshots.

Clearly distinguish emulator tests from physical-device tests.

16. PERFORMANCE

Measure actual:

- Idle RAM/PSS.
- RAM/PSS under workload.
- Idle CPU.
- CPU under workload.
- Startup time.
- Installation size.

Record device model, Android version and architecture.

Do not invent measurements.

17. DOCUMENTATION

Update the official documentation.

Explain:

- What OpenCode does.
- Installation.
- First startup.
- Browser interface.
- Authentication.
- Password management.
- AI provider configuration.
- Project directory access.
- Tailscale access.
- Internal port.
- Security.
- Updating.
- Uninstalling.
- Troubleshooting.
- Resource requirements.

Ensure all documentation is generic and reusable.

Do not include personal usernames, hostnames, tokens, private URLs or device information.

18. DEVELOPMENT AGENT COMPATIBILITY

The repository should remain usable by other AI coding agents.

Keep all source code, tests, scripts and documentation in Git.

Avoid local-only modifications.

Use standard development workflows.

Preserve compatibility with future work by other agents.

Do not commit:

- Credentials.
- API keys.
- Personal configuration.
- Temporary files.
- Build caches.
- Private network information.

19. GIT AND PULL REQUEST

Work on a dedicated branch:

feature/opencode-module

Use the user's own fork if one is configured.

Otherwise, explain how to create a fork.

Never push directly to the original Homedroid repository.

Preserve unrelated changes.

Do not push without explicit user approval.

Do not create a Pull Request without explicit user approval.

Prepare a PR description referencing:

https://github.com/sudiptacmd/homedroid/discussions/218

Include:

- Implementation overview.
- OpenCode version.
- Architecture support.
- Server architecture.
- Authentication.
- Tailscale integration.
- Security.
- Test results.
- APK build result.
- Device testing.
- Actual performance measurements.
- Remaining limitations.

20. FINAL ACCEPTANCE CRITERIA

The integration is not complete until:

1. OpenCode installs as a Homedroid module.
2. OpenCode runs as a persistent service.
3. Its real browser UI is accessible.
4. Authentication works correctly.
5. User configuration persists.
6. Projects persist.
7. The reverse proxy works.
8. Tailscale integration works without breaking existing routes.
9. WebSockets and API requests work.
10. Existing Homedroid functionality remains intact.
11. Automated tests pass.
12. APK builds successfully where the environment permits.
13. Actual testing results are documented.
14. Documentation is complete.

If any requirement cannot be satisfied, clearly report it instead of pretending it works.

21. FINAL REPORT

Provide:

- Implementation summary.
- Changed files.
- OpenCode version.
- Download source.
- SHA-256 verification.
- Architecture compatibility.
- Selected internal port and why it was chosen.
- Server startup command.
- Persistent storage locations.
- Authentication implementation.
- Reverse proxy implementation.
- Tailscale routing implementation.
- Browser access instructions.
- Test results.
- APK location.
- Actual device testing results.
- Performance measurements.
- Outstanding issues.
- Git branch and commit information.
- Exact next steps for submitting the Pull Request.

Start with repository inspection and an implementation plan.

Then implement, test, build and prepare the contribution.

Prioritize correctness, security, compatibility, maintainability and a polished user experience.

Never compromise existing Homedroid functionality to make the new module work.
