# Homedroid Repair & Upstream Compatibility Audit

## Mission

Repair the current Homedroid Android fork because two core services are repeatedly failing:

- **SSH & SFTP** — dashboard status shows `Retrying`, with 4 restarts.
- **Web hosting** — dashboard status shows `Retrying`, with 5 restarts.

The dashboard itself loads and displays system vitals. Do not mistake a working dashboard for a healthy server.

You must diagnose the real causes, implement robust fixes, verify that existing functionality still works, compare the fork with the latest official upstream release, and commit all completed work.

## Project context and constraints

- This is a fork of `https://github.com/sudiptacmd/homedroid`.
- Work in the user's existing fork and existing feature branch for the OpenCode integration. The intended branch is `feature/opencode-module`; verify the actual repository and branch before making changes.
- The intended fork is `opencodehomedroid`. Do not assume the remote names; inspect them.
- This work must preserve the OpenCode integration and all existing fork-specific work.
- Never push to the original upstream repository.
- Do not expose private Tailscale hostnames, IP addresses, ports, credentials, tokens, repository secrets, or other private connection details in code, logs, commits, documentation, screenshots, or reports. Use generic placeholders in examples.
- Do not remove features, weaken security, disable authentication, or hide error states merely to make the dashboard look healthy.
- Do not make destructive changes to user data, installed modules, configuration, SSH keys, hosted websites, or service data.
- Do not overwrite the user's existing prompt or unrelated work.
- Keep changes focused, maintainable, and consistent with the project's architecture and coding conventions.

## Inputs supplied for this task

1. A screenshot of the running Android app. It shows:
   - Battery 28%, charging.
   - CPU 2%, 8 cores.
   - Memory 3.8 GB free of 11 GB.
   - Storage 33.7 GB free of 218 GB.
   - Dashboard is accessible.
   - SSH & SFTP: `Retrying`, 4 restarts.
   - Web hosting: `Retrying`, 5 restarts.
2. A test APK named `Homedroid-opencode-test.apk` (approximately 3.3 MB).

Inspect the APK as a diagnostic artifact where useful. Extract its package metadata, version/build information, assets, and relevant implementation clues using appropriate Android tooling. Do not treat the APK as the source of truth when the repository source is available. Do not assume the APK is signed with the official release certificate or is compatible with official release upgrades; verify before making any installation or upgrade claims.

## Phase 1 — Establish a safe baseline

1. Inspect the repository status, current branch, remotes, recent commits, and uncommitted changes.
2. Preserve all user changes. Do not reset, clean, force-checkout, or overwrite work.
3. Confirm the repository is the intended Homedroid fork.
4. Record the current HEAD commit and branch.
5. Identify the Android application version, version code, build variant, package ID, signing configuration, and relevant Gradle/AGP versions.
6. Inspect the supplied APK and compare its package/version/build metadata with the source tree.
7. Check whether the project builds before changes. Record exact commands and results.
8. Identify the device architecture and Android minimum/target SDK requirements from the project and APK where possible. Do not infer the physical phone's runtime state from the screenshot.

If the working tree contains unrelated user changes, leave them untouched and work around them.

## Phase 2 — Compare with the latest official upstream release

The latest official upstream release identified for this task is:

- Repository: `https://github.com/sudiptacmd/homedroid`
- Release: **v1.2.3**
- Release commit: **e8671c2**
- Release date: **13 December 2026**
- Official release page: `https://github.com/sudiptacmd/homedroid/releases/tag/v1.2.3`

Verify that this is still the latest published release when you perform the work. If a newer official release exists, use that newer release as the comparison baseline and document the version and commit.

Fetch upstream safely and inspect:
- Release tags and commit history.
- The complete diff between the fork's common ancestor and the upstream release.
- Changes to Android service lifecycle management, process supervision, service startup, restart/backoff logic, SSH/SFTP, Caddy/web hosting, native binaries, permissions, storage paths, environment setup, and dashboard status/log reporting.
- Relevant fixes introduced in v1.2.0, v1.2.1, v1.2.2 and v1.2.3.
- Changes made in the fork after diverging from upstream, especially the OpenCode feature.

Create a concise compatibility report identifying:
- Upstream changes already present in the fork.
- Upstream fixes missing from the fork.
- Fork-specific changes that must be preserved.
- Conflicts or incompatible changes.
- Any upstream changes likely to explain or prevent the observed failures.

Do not blindly merge or replace the fork with upstream. Integrate only changes that are relevant and compatible. Preserve the OpenCode implementation and all intended fork-specific functionality. Do not copy official release signing keys, secrets, or APK artifacts into the fork.

## Phase 3 — Diagnose SSH & SFTP

Trace the complete lifecycle from the Android UI/service manager through the process launcher and into the SSH/SFTP daemon.

Investigate, using actual source code and available logs:
- Why the service exits or is considered unhealthy.
- Executable existence, architecture, permissions, and binary compatibility.
- Runtime/library dependencies and linker errors.
- Configuration generation and parsing.
- Host-key generation and persistence.
- User/account setup, authentication configuration, and authorized keys.
- Correct bind/listen address and port configuration.
- Android restrictions, filesystem access, storage paths, and process environment.
- Foreground service lifecycle, Android process termination, and restart handling.
- Readiness checks, health checks, and false-positive failure detection.
- Whether a recent fork/OpenCode change affects shared service management, ports, process ownership, or environment variables.

Do not change SSH authentication or expose the service publicly as a workaround. Never print private keys, passwords, tokens, or generated credentials in logs.

## Phase 4 — Diagnose Web hosting

Trace the complete lifecycle from the dashboard/service manager to the Caddy process and its configuration.

Investigate:
- Caddy executable existence, architecture, permissions, and dependencies.
- Startup command, arguments, working directory, and environment.
- Caddyfile generation, imports, syntax, and compatibility.
- Admin API configuration and endpoint reachability.
- Android-specific localhost resolution and loopback behavior.
- Port conflicts and accidental collisions with other Homedroid services or the OpenCode integration.
- Binding addresses, firewall behavior, and network interface changes.
- File/directory permissions and website root paths.
- Process supervision, readiness checks, restart counters, and exit-code handling.
- Whether a failed reload is incorrectly treated as a failed server startup.
- Whether the fork diverged from upstream fixes related to Caddy startup.

Do not change user websites, delete Caddy configuration, disable the firewall, or expose the admin API to the network.

## Phase 5 — Inspect shared architecture and OpenCode regression risks

Review the recent OpenCode integration changes and their impact on the rest of Homedroid.

Check specifically:
- Port allocation and collision prevention.
- Process lifecycle and service ownership.
- Startup/shutdown sequencing.
- Shared foreground service and notification behavior.
- Environment variables and PATH changes.
- Filesystem permissions and app-private directories.
- Tailscale and reverse-proxy routing.
- Dashboard API routes and WebSocket handling.
- Resource use and memory pressure.
- Any shared configuration or dependency changes.

OpenCode must remain an independent service/module. Fixing SSH or Caddy must not break OpenCode, Syncthing, Tailscale, the dashboard, or other installed modules.

Do not blame OpenCode without evidence. Use logs, source inspection, reproducible tests, and commit-level comparisons to establish causality.

## Phase 6 — Implement proper fixes

After identifying the root causes:

1. Implement the smallest robust fixes that address the actual causes.
2. Prefer upstream-compatible fixes where appropriate.
3. Keep fork-specific functionality intact.
4. Add or update automated regression tests for each identified bug.
5. Improve service logs so startup failures include useful, sanitized diagnostics:
   - Service name.
   - Startup stage.
   - Exit code or failure category.
   - Sanitized error details.
   - Timestamp where supported.
6. Ensure secrets and credentials never enter logs or diagnostics exports.
7. Make restart behavior reliable and prevent uncontrolled rapid restart loops. Use sensible bounded backoff where appropriate, without concealing persistent failures.
8. Ensure the dashboard accurately reflects starting, running, stopped, and failed states.
9. Ensure restart counters and service logs represent real events.
10. Preserve user data and existing configurations.

Do not merely reset restart counters, suppress errors, increase timeouts without evidence, or mark failed processes as running.

## Phase 7 — Test thoroughly

Run all relevant checks available in the repository:

- Node tests.
- Android JVM unit tests.
- Kotlin compilation.
- Android lint.
- Relevant integration or service lifecycle tests.
- Build the intended Android APK.
- Verify OpenCode module behavior.
- Verify dashboard API and service status behavior.
- Verify SSH/SFTP startup and connection behavior.
- Verify Caddy/web hosting startup and local website serving.
- Verify that stopping and restarting one service does not unnecessarily restart unrelated services.
- Verify that failure states and logs remain accurate.
- Verify no secrets or private connection details are included in logs, generated files, or commits.

Use an emulator or physical device if available. If no device is available, state clearly which checks were only automated or simulated. Never claim physical-device verification without actually performing it.

If the current environment cannot run a particular test, report the exact limitation rather than claiming success.

## Phase 8 — Build and APK verification

Build a fresh APK from the repaired source using the repository's documented build process.

Verify:
- Build completes successfully.
- APK exists and is non-empty.
- APK package ID and version information are correct.
- APK architecture/build variant is appropriate.
- Manifest and permissions are valid.
- No unintended debug-only behavior or secrets are included.
- The build has not silently removed the OpenCode module or other existing functionality.

Do not claim the APK can update an existing official installation unless signing-certificate compatibility has been verified. Explain any signing limitation.

## Phase 9 — Review and commit

Before committing:
1. Review the complete diff.
2. Check for accidental deletions, unrelated formatting changes, generated secrets, private URLs, hostnames, ports, IPs, credentials, or debug code.
3. Run the relevant tests again after the final changes.
4. Confirm the OpenCode feature is still present.
5. Confirm the upstream comparison report is included in the repository, for example as `UPSTREAM_COMPATIBILITY.md`, if appropriate.
6. Confirm the working tree contains only intended changes.

Commit the completed work to the existing feature branch, preferably with a clear message such as:

`fix: repair SSH and web hosting service startup`

Do not push unless the user explicitly asks. Never push to upstream.

## Required final report

When finished, provide a concise but complete report containing:

1. **Root causes:** the actual cause of the SSH/SFTP failure and the actual cause of the Web hosting failure. If either could not be established, say so explicitly.
2. **Fixes:** files/components changed and what each fix does.
3. **Upstream comparison:** baseline release/tag/commit, important differences, and upstream fixes integrated or deliberately not integrated.
4. **OpenCode compatibility:** what was checked and whether the integration remains functional.
5. **Tests:** exact commands and pass/fail results.
6. **Device verification:** physical device, emulator, automated-only, or not tested.
7. **APK:** exact output path, version, architecture/build variant, and signing compatibility status.
8. **Git:** branch name, commit hash, and clean/dirty working-tree status.
9. **Remaining issues:** anything not fixed or not verified.

Be honest. Do not invent logs, test results, root causes, or successful device checks. Do not stop after writing a plan: implement, test, build, and commit the fixes if the environment permits.
