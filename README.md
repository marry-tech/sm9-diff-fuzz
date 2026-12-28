# SM9 Differential & Fuzz Testing

Companion to [sm9-signature-java](https://github.com/marry-tech/sm9-signature-java): a harness that tests SM9 signature verification (GM/T 0044.2) against malformed, mutated and randomly generated inputs.

## Why this exists

The unit and mutation testing work in the companion repository killed 33 of 34 mutants. The remaining `NO_COVERAGE` mutant is the `S ∈ G1` guard in `SM9.verify()`, which could not be reached through the public API in unit tests. Fuzzing and differential testing are the next step: generate inputs at scale and check properties instead of hand-written examples.

## Failure classes

1. **False acceptance** — a mutated or malformed signature is accepted as valid.
2. **Uncontrolled failure** — malformed input causes an exception other than the documented `IllegalArgumentException`.
3. **Disagreement with an oracle** — the implementation diverges from GM/T 0044.5 Annex A vectors or from a second independent implementation.

## Status

Design phase: Dec 2026 – Mar 2027, alongside IELTS preparation.

- [x] Repository scaffold and README
- [x] Properties P1–P5 (`docs/PROPERTIES.md`)
- [x] Oracle plan (`docs/ORACLE.md`)
- [x] Harness design (`docs/DESIGN.md`)
- [x] Seeded fuzz tests (`src/test/java/com/sm9/fuzz/`)
- [x] Fuzz report (`docs/FUZZ_REPORT.md`)
- [x] Oracle B differential test (Bouncy Castle 1.86)

## Relationship to sm9-signature-java

`src/main`, `lib/`, `pom.xml`, `.github/workflows/build.yml` and the original 50 unit tests were copied from `sm9-signature-java` v1.1.0 using GitHub's template mechanism. This repository adds randomized property-based tests on top; the original repository stays the reference implementation case study.

## License

MIT — see `LICENSE`.
