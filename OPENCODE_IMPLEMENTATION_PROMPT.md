# OpenCode module implementation for Homedroid

You are working in the Homedroid repository. Your task is to implement a complete, production-quality OpenCode module that integrates with Homedroid, provides OpenCode's real browser-based UI, runs as a persistent managed service, supports secure remote access over the user's existing private Tailscale network, and is ready to build, test, and contribute.

This file is the complete project specification. Follow it from beginning to end. Do not stop after writing a plan or giving instructions: inspect the repository, implement the feature, test it, build the Android APK, and prepare the Git changes.

## 1. General rules

- First inspect the repository, its current branch, working tree, project structure, and all relevant contributor/agent instructions.
- Read and follow `AGENTS.md`, `CONTRIBUTING.md`, README files, module/catalog documentation, and relevant architecture notes before editing.
- Treat the existing Homedroid architecture and conventions as authoritative. Do not introduce a parallel architecture when the project already provides a supported mechanism.
- Keep the implementation maintainable, modular, documented, and consistent with existing code style.
- Prefer minimal dependencies and reuse existing Homedroid infrastructure.
- Do not make unrelated refactors or change unrelated behavior.
- Do not invent APIs, configuration formats, commands, or project conventions. Verify them in the repository or upstream documentation.
- If a requirement cannot be implemented exactly, investigate alternatives, choose the safest compatible approach, and clearly document the limitation.
- Do not ask the user to perform routine investigation that you can do yourself.
- Never claim that a test, build, installation, or runtime check succeeded unless you actually ran it and observed success.

## 2. Repository and Git workflow

- Work in the user's fork, not the original upstream repository.
- If this directory is not already the correct repository, inspect the available remotes and local files. Do not overwrite or delete existing work.
- Use a dedicated feature branch named `feature/opencode-module` unless that branch already exists; if it does, inspect it and continue safely or choose a clearly named alternative.
- Inspect `git status` before making changes. Preserve all pre-existing user changes.
- Do not reset, clean, force-push, amend unrelated commits, or discard user work.
- Keep changes focused on the OpenCode module and the supporting tests/docs/assets required for it.
- Do not push to the original upstream repository.
- Do not push to GitHub without explicit user approval. Prepare local commits and report that the branch is ready to push.
- When implementation and validation are complete, commit the finished changes to Git with a clear descriptive commit message.
- Do not include secrets, generated credentials, local hostnames, personal URLs, device identifiers, or machine-specific configuration in commits.
- Keep this specification file unchanged. Do not silently rewrite or delete it.

## 3. Understand Homedroid before implementation

Inspect the complete relevant Homedroid architecture, including:

- How modules/apps are catalogued and installed.
- How module metadata is represented, including `apps.json` and any related resource/catalog files.
- How modules are launched, supervised, stopped, restarted, updated, and removed.
- How ports are allocated and how conflicts are detected.
- How module configuration and environment variables are passed.
- How persistent application data and user project/storage directories are mapped.
- How the dashboard discovers modules and displays their state.
- How logs, health checks, and errors are exposed.
- How network access and Tailscale integration are currently implemented.
- How tests, mocks, localization, icons, and documentation are organized.

Follow the current module/catalog architecture. If the repository's agent instructions say that catalog modules are isolated and automatically handled by the supervisor, use that mechanism rather than adding unnecessary special-case wiring to core service or supervisor files.

Check every catalog entry for the fields and update metadata required by the current schema. Use the highest-priority compatible update driver already supported by Homedroid. Validate the final metadata against the actual schema and existing examples.

## 4. Main feature: a real OpenCode web interface

Integrate the official OpenCode application from:

- Repository: https://github.com/anomalyco/opencode
- Documentation: https://opencode.ai/docs/

The result must provide OpenCode's actual built-in browser UI and backend service.

Requirements:

- Do not build a fake terminal-only substitute or a static mock UI.
- Do not merely add a link to an external hosted service.
- Use a supported official OpenCode installation/distribution method appropriate for Homedroid's runtime and Android environment.
- Verify the official installation and launch commands against current OpenCode documentation and the actual available release artifacts.
- Run OpenCode as a persistent background service managed by Homedroid's normal lifecycle.
- The service must start, stop, restart, report status, and recover from failures using Homedroid's established service-management approach.
- The dashboard should provide a clear way to open the OpenCode web UI and show useful service state.
- Preserve the ability to use OpenCode's normal features, including its API/backend, project/workspace handling, and browser client functionality.
- Do not replace OpenCode's UI with a custom interface unless a small Homedroid integration view is required.

## 5. Runtime, CPU architectures, and Android compatibility

- Inspect the target Android environment, supported Android versions, CPU architectures, and existing Homedroid runtime constraints.
- Confirm which OpenCode distribution can actually run in the target environment.
- Support Android ARM64 where technically possible and support other architectures only where compatible artifacts and Homedroid support exist.
- Do not assume a Linux desktop binary will run on Android. Verify libc/runtime compatibility, executable permissions, required shared libraries, and process-launch behavior.
- Do not require root access.
- Do not require a PC for normal installation or operation.
- Avoid bundling oversized or incompatible binaries.
- If a supported architecture cannot run OpenCode directly, investigate a compatible supported runtime or packaging approach. Do not label an unsupported architecture as supported.
- Document any architecture limitations clearly.
- Check memory, CPU, and storage requirements. Avoid unnecessary background resource usage.

## 6. Port selection and networking

The OpenCode service needs its own dedicated port.

- Inspect all ports already used or reserved by Homedroid, its modules, its dashboard, and related services.
- Select an available port dynamically based on the repository's actual current port allocations and conventions.
- Do not assume a port number from this specification.
- Avoid collisions with existing modules and common services.
- Put the chosen port in the correct module configuration/metadata location, following Homedroid conventions.
- Ensure the service binds only as broadly as required for the selected access architecture.
- Prefer a loopback-only OpenCode listener when a local reverse proxy or supported Tailscale forwarding mechanism can provide access safely.
- Do not expose the service to the public internet.

## 7. Authentication and credentials

Provide secure authentication behavior.

- OpenCode's native HTTP Basic authentication uses the username `opencode`; its password can be configured through `OPENCODE_PASSWORD`.
- Do not claim that OpenCode natively supports arbitrary usernames if the official implementation does not.
- The user should be able to configure a password if desired, using Homedroid's normal secure configuration mechanism.
- Authentication should be enabled by default wherever supported.
- If an optional unauthenticated mode is offered, make the security implications clear and allow it only when access is restricted to a trusted local/private network. Never expose an unauthenticated instance publicly.
- If implementing arbitrary username/password credentials requires an authentication proxy, first verify that the proxy will correctly support OpenCode's UI, API requests, streaming, WebSockets if used, cookies, redirects, and pairing/session behavior. Do not introduce a proxy that breaks OpenCode.
- Never hardcode credentials.
- Never commit credentials or secrets.
- Do not put passwords in URLs, dashboard links, logs, screenshots, error messages, or diagnostic output.
- Store secrets only using the safest configuration/storage mechanism already supported by Homedroid.
- Ensure credentials survive normal service restarts when the user has configured persistent credentials.
- Explain how credentials can be changed or reset.

## 8. Tailscale and private remote access

The intended remote-access path is the user's existing private Tailscale network.

- Integrate with Homedroid's existing Tailscale support rather than setting up a separate VPN or public tunnel.
- Provide a convenient private route to the OpenCode UI, preferably under a path such as `/opencode` on the existing Homedroid Tailscale endpoint.
- Do not hardcode any hostname, tailnet name, personal URL, IP address, account name, or user-specific value.
- Discover the existing Tailscale integration and route-management conventions from the codebase.
- Preserve all existing Homedroid routes and services.
- Do not reset, replace, or overwrite the user's existing Tailscale Serve configuration.
- Never enable Tailscale Funnel. Funnel is public exposure and is not wanted.
- Use Tailscale Serve or the project's existing equivalent only if it can be configured safely and without disrupting other routes.
- Do not assume path-prefix hosting works automatically. Test the complete OpenCode UI under the chosen path, including static assets, API calls, redirects, cookies, streaming, and WebSockets where applicable.
- If OpenCode does not support a path prefix directly, investigate a safe reverse-proxy/path-rewrite strategy. Verify it end to end.
- If path-based routing cannot be made reliable, provide a safe alternative using a private Tailscale hostname/port route, generated dynamically from the actual runtime configuration. Do not invent a hostname.
- Make the dashboard link derive its destination from runtime configuration rather than a hardcoded personal URL.
- Ensure the service is not accidentally reachable from the public internet.

## 9. Persistent data and project files

Use Homedroid's existing storage conventions.

- Store OpenCode configuration, databases, sessions, and other durable service state in the module's persistent `@data` location or the equivalent established by the repository.
- Store user projects and workspaces in the designated persistent user storage area such as `@storage`, following Homedroid conventions.
- Do not store important user data in temporary directories or inside an install directory that may be replaced during updates.
- Ensure permissions and paths work on Android without root.
- Verify that data survives app restarts, service restarts, module updates, and normal device reboots.
- Avoid exposing unrelated files or the entire Android filesystem to OpenCode by default.
- Give the user a clear, documented way to select or configure the workspace directories OpenCode can access.

## 10. Dashboard and catalog integration

Integrate the module completely with Homedroid's existing UI and catalog.

- Add or update the correct catalog entry, including every required metadata field.
- Provide a valid update configuration using the appropriate supported update driver.
- Add a suitable icon using the repository's asset conventions and licensing requirements.
- Add a dashboard entry/action to open the actual OpenCode web UI.
- Show useful status information, such as installed/running/stopped/error, where supported.
- Expose configuration controls for the password and any other necessary settings using existing UI patterns.
- Make the module's port and route configurable only if that is consistent with Homedroid's architecture; otherwise use the validated catalog/runtime configuration.
- Update dashboard mocks, fixtures, or preview data where required.
- Add translations/localization entries for every new user-visible string where the project supports localization.
- Ensure UI layout works on small mobile screens and does not rely on desktop-only interactions.
- Do not add inert buttons or controls. Every visible action must work.

## 11. Security and reliability

- Follow least-privilege principles.
- Do not require root.
- Do not expose OpenCode on all network interfaces unless required by the verified proxy architecture.
- Do not expose unauthenticated access to public networks.
- Do not enable Tailscale Funnel.
- Do not leak credentials or sensitive environment values in logs.
- Validate configuration inputs and handle missing/invalid settings gracefully.
- Handle port conflicts with a clear error and a safe recovery path.
- Handle missing binaries, unsupported architecture, failed startup, and unexpected process exit.
- Avoid infinite restart loops.
- Ensure service shutdown is clean and does not leave orphaned processes.
- Ensure updates do not erase persistent user data or credentials.
- Review dependencies and licenses. Include required license notices and attribution for bundled components/assets.
- Do not download and execute unverified binaries or scripts.

## 12. Documentation

Add clear documentation following the repository's conventions. Cover:

- What the OpenCode module does.
- Supported Android versions and CPU architectures.
- Installation and first launch.
- How to open the browser UI from the Homedroid dashboard.
- How to access it privately through the existing Tailscale setup.
- How authentication works, including the native username limitation and password configuration.
- Where configuration, databases, sessions, and user projects are stored.
- How to choose or change workspaces.
- How to start, stop, restart, update, and troubleshoot the module.
- Known limitations and resource requirements.
- Security guidance, including why Funnel/public exposure is not enabled.
- How to remove the module without accidentally deleting user project data.

Do not include personal hostnames, URLs, ports, usernames, device identifiers, or credentials in documentation. Use generic examples and explain that runtime values are discovered/configured by the installation.

## 13. Testing

Add appropriate automated tests using the repository's existing test framework and conventions.

At minimum, test:

- Catalog metadata/schema validity.
- Correct update-driver configuration.
- Port selection and collision handling.
- Runtime configuration generation.
- Persistent data path mapping.
- Authentication configuration and secret redaction.
- Service start/stop/restart and failure handling, where testable.
- Dashboard integration and generated OpenCode link.
- Tailscale route configuration without overwriting existing routes.
- Handling of unsupported architectures and missing binaries.
- Any reverse-proxy/path-prefix behavior introduced.

Run the relevant existing test suite, not only newly added tests. Fix failures caused by your changes. If an unrelated pre-existing failure occurs, identify it clearly and provide evidence.

## 14. Build the Android APK

- Inspect the project's documented build process and use the correct Gradle tasks.
- Build the actual Android APK after implementation and tests.
- Do not claim that the APK is ready if the build failed or was not run.
- Record the exact build command, build variant, result, and output path.
- Confirm that the APK artifact exists and is non-empty.
- If possible, verify package metadata and install/run it on an available emulator or device.
- Do not overwrite or delete unrelated build artifacts.
- If the environment cannot perform a device installation, state that clearly and provide the exact manual verification steps.

## 15. End-to-end verification

Where the available environment permits, verify the complete flow:

1. Install or update Homedroid with the new module catalog entry.
2. Install the OpenCode module.
3. Start the managed OpenCode service.
4. Confirm the process remains running and Homedroid reports the correct state.
5. Open the dashboard action and load the real OpenCode browser UI.
6. Confirm static assets load correctly.
7. Confirm API requests work.
8. Confirm authentication works with the configured password.
9. Confirm the service remains available after a restart.
10. Confirm configuration, sessions, and workspace data persist.
11. Confirm private Tailscale access works without Funnel or public exposure.
12. Confirm existing Homedroid routes and services remain intact.

Do not mark an untested step as passed. Separate automated test results from manual/device verification.

## 16. Compatibility with other coding agents

The repository may also be edited by another coding agent.

- Keep all implementation changes in normal tracked source files.
- Document architecture decisions and important commands so another agent can understand the work.
- Avoid agent-specific hidden state or machine-specific paths.
- Do not have multiple agents edit the same files or branch simultaneously.
- Before committing, inspect the diff and ensure it contains only intended changes.
- Preserve this prompt file unchanged so it remains the shared specification.

## 17. Final Git commit

When implementation, tests, and the APK build have been completed:

- Review `git status` and the full diff.
- Check for secrets, personal configuration, generated files that should not be committed, and unrelated changes.
- Ensure the prompt file remains unchanged.
- Commit all intended completed implementation, tests, documentation, and required assets on the feature branch.
- Use a clear commit message such as `feat: add OpenCode Homedroid module`.
- Do not push to the original upstream repository.
- Do not push to any remote unless the user explicitly approves it.
- Report the branch name and full commit hash.

If a critical requirement remains incomplete, do not present the work as finished. Commit only if the resulting commit is coherent and clearly describe what remains unfinished.

## 18. Final report

At the end, provide a concise but complete report containing:

- Summary of what was implemented.
- How the OpenCode service is installed and managed.
- How the browser UI is opened.
- How authentication is configured and any limitations.
- How private Tailscale access is configured.
- The dynamically selected port and how it was verified not to conflict, if it is useful and safe to disclose in the local report. Do not put personal hostnames or credentials in the report.
- Persistent data and workspace locations.
- Supported architectures and known limitations.
- Tests run and exact pass/fail results.
- Android APK build command, variant, and exact artifact path.
- Whether device/emulator end-to-end testing was completed.
- Git branch and commit hash.
- Any remaining blockers or manual steps.

The task is complete only when the implementation has been made, relevant tests have been run, the Android APK build has been attempted and its result verified, and all completed work has been committed locally to the feature branch.

Start by inspecting the repository and its instructions. Then implement the feature. Do not stop at a plan.
