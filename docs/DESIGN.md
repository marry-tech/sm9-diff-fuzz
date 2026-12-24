# Fuzz harness design

## Input generation

- Fixed seed (`SEED = 20261224L`) so every failure is reproducible.
- ID generator: lowercase ASCII + `@fuzz.test`, length 1–24.
- Message generator: random bytes, length 1–64.
- Signature mutations: single bit flip, truncation, appended bytes, all-zero/all-FF, random byte strings of length 0–300.

## Harness

- JUnit 4 test class `com.sm9.fuzz.FuzzPropertiesTest`, run by the existing Maven `test` phase and therefore by GitHub Actions.
- On failure the assertion message includes the case index and position; re-running with the same seed reproduces it.
- A failing input is then minimized by hand and fixed as a deterministic unit test.

## Out of scope for now

- Coverage-guided fuzzing (libFuzzer / JQF) — later
- Timing side channels — separate experiment
