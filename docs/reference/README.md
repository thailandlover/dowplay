# basoma_vid: reference

This folder is the single reference for the plugin (package `basoma_vid`, was `dowplay`). Read it before any
decision. Every change to the plugin starts from the baseline below and updates these files. Host developers read
[MIGRATION.md](../MIGRATION.md) instead.

## Baseline

| Item | Value |
| --- | --- |
| Baseline commit | `941ecccbe2c3436c82086c633a770bd662fcd573` (Fix iOS scene root controller lookup) |
| Written on | 2026-12-12 |
| Plugin version | pubspec `0.0.3`, iOS podspec `0.0.4`, Android `version '0.0.3'` |

All `file:line` citations point at the code **as of the baseline commit**. After a change,
update the citations it moves and add a row to the update log at the bottom.

## The rule every change must keep

> A host app that is already in production updates the dowplay version and changes nothing
> else in its code. It keeps building, and its users keep their downloads.

That rule protects three things, all listed in [04-do-not-rename.md](04-do-not-rename.md):

1. The Dart API that host apps import and call.
2. The method channel contract (channel name, method strings, argument keys, result shape).
3. Everything already written on users' devices (files, database, UserDefaults keys).

## How claims are labelled

| Label | Meaning |
| --- | --- |
| **FACT** | Read directly in the code at the cited line. This is the default; unlabelled claims are FACT. |
| **INFERENCE** | Reasoned from the code but not visible at one line. |
| **UNKNOWN** | The code cannot settle it. Listed in [10-open-questions.md](10-open-questions.md). |

Nothing in this folder is based on a guess. If a claim cannot be proven from the code, it is
labelled, or it is left out.

## Index

Start here:

| File | What it answers |
| --- | --- |
| [PLAN.md](PLAN.md) | Where the work stands, the 0.1.0 release, and what comes next |
| [BACKLOG.md](BACKLOG.md) | Side issues found along the way, each waiting for its own decision |
| [testing.md](testing.md) | The devices, the upgrade-over-production check and its test kit, known tool problems |

How the plugin works:

| File | What it answers |
| --- | --- |
| [01-architecture.md](01-architecture.md) | The layers and how a call travels through them |
| [02-dart-public-api.md](02-dart-public-api.md) | What host apps import and call from Dart |
| [03-channel-contract.md](03-channel-contract.md) | The 13 channel methods: arguments and results, Android and iOS side by side |
| [05-android.md](05-android.md) | Android: files, classes, relationships, flows |
| [06-ios.md](06-ios.md) | iOS: files, types, relationships, flows, and every automated test (iOS, Dart, Android) |
| [07-dependencies.md](07-dependencies.md) | Every library and build setting, and the risk of upgrading it |

Rules a change must keep:

| File | What it answers |
| --- | --- |
| [04-do-not-rename.md](04-do-not-rename.md) | Every name that crosses a boundary and must never change |
| [08-naming-map.md](08-naming-map.md) | Every movie/episode/brand-specific name: safe to rename, or boundary |
| [09-quirks-to-preserve.md](09-quirks-to-preserve.md) | Odd current behaviour that a no-behaviour-change refactor must keep |
| [10-open-questions.md](10-open-questions.md) | What the code cannot settle |

Reference results and records:

| File | What it answers |
| --- | --- |
| [baseline/ios-simulator.md](baseline/ios-simulator.md) | What the example returned on iOS before any change |
| [baseline/android-emulator.md](baseline/android-emulator.md) | The same on Android |
| [history-0.1.0.md](history-0.1.0.md) | Every 0.1.0 batch, its checks, and the upgrade runs |

## Update log

| Date | Commit | Change | Files updated |
| --- | --- | --- | --- |
| 2026-12-12 | `941eccc` | First version of the reference | all |
| 2026-12-12 | `941eccc` | Add the plan; example reads local values from `example/lib/local_config.dart` | PLAN.md, BACKLOG.md |
| 2026-12-12 | `941eccc` | iOS simulator baseline (Phase 0 steps 0.2 to 0.6); new quirks 16-19, open question 8, backlog B15-B16 | baseline/ios-simulator.md, PLAN.md, 09, 10, BACKLOG.md, README.md |
| 2026-12-16 | 0.1.0 | Docs reordered: index, generic MIGRATION.md, testing.md, history-0.1.0.md; PLAN.md trimmed to status and next steps; 11-next-steps.md and the old iOS downloads notes removed, their open items moved to BACKLOG.md (B18, B21-B24) and PLAN.md | all |
