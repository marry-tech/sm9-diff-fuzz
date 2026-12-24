# Properties under test

Status: defined, not yet all automated. P4 is partially covered by the original unit tests.

| ID | Property | Violation means |
|----|----------|-----------------|
| P1 | A signature produced by `SM9.sign` over a random ID and message always verifies as `true`. | False rejection |
| P2 | Flipping any single bit in the `S` part of a valid signature never verifies as `true`. | False acceptance |
| P3 | Arbitrary random bytes passed to `ResultSignature.fromByteArray` either throw `IllegalArgumentException` or return a value; if a value is returned, `verify` must return `false` (never `true`) and must not throw anything other than `IllegalArgumentException`. | False acceptance / uncontrolled failure |
| P4 | Truncated signatures (length <= 32 bytes) and null inputs throw `IllegalArgumentException`. | Uncontrolled failure |
| P5 | Serialization roundtrip: `sig.toByteArray()` → `fromByteArray` → `verify` returns `true`. | Serialization defect |

## Open questions

- Can `ResultSignature.fromByteArray` throw a non-`IllegalArgumentException` runtime exception on arbitrary bytes (e.g. from JPBC point decoding)?
- Can `SM9.verify` reach the `S ∈ G1` guard through deserialized bytes? This is the gap left by mutation testing.
- Are Unicode or very long identities handled without exceptions?
