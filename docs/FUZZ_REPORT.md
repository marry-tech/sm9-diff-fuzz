# Fuzz report

## Environment
- Repository: sm9-diff-fuzz, commit `4939dc2`
- JDK 17 (GitHub Actions), JPBC 2.0.0, JUnit 4.13.2
- Seed: `20261223L` (fixed; re-running reproduces the same inputs)

## What was run
| Test | Cases | Property |
|---|---|---|
| `validSignaturesAlwaysVerify` | 3 sign+verify | P1: a valid signature always verifies |
| `singleBitFlipNeverVerifies` | 10 bit flips in S | P2: tampered S is never accepted |
| `randomGarbageIsRejectedInAControlledWay` | 500 random byte strings, length 0–299 | P3: no false acceptance, no exception other than `IllegalArgumentException` |

## Results
- Total tests: 53 (50 original + 3 fuzz), failures 0, errors 0.
- Random-byte inputs: 500; false acceptances: 0; unexpected exceptions: 0.
- Local run time of the 3 fuzz tests: about 58 s.
- Mutation analysis (code unchanged from sm9-signature-java v1.1.0): 34 mutants, 33 killed (97%), 1 NO_COVERAGE, test strength 100%, line coverage 95% (112/118).
- CI: GitHub Actions run #7 on `main`, success.

## Observations
- No false acceptance or uncontrolled failure appeared in the 500 random inputs.
- Flipping bits in the S part (64 bytes) always decoded to a point that `isValid()` accepted; rejection happened later in the pairing check.

## Limitations
- Only one implementation (JPBC) is tested.
- Oracle A (published vectors) only; Oracle B (Bouncy Castle) is not connected yet.
- No coverage-guided fuzzing, no timing or side-channel analysis.
