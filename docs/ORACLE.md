# Oracle strategy

A differential test needs an independent source of truth. Two oracles are planned:

## Oracle A — published test vectors

GM/T 0044.5 Annex A signature test vectors (the same ones already used in `sm9-signature-java` conformance tests). Cheap, authoritative, but limited to a handful of fixed inputs.

## Oracle B — second independent implementation

Candidates, to be evaluated after March 2027:

- GmSSL (C) — SM9 implementation
- A minimal independent Python/Java verifier written from the standard text

Differential check: feed the same (ID, message, signature) to both implementations and compare the boolean result. Any disagreement is recorded with the exact input.

## Status: implemented (Bouncy Castle 1.86)

`BouncyCastleDifferentialTest` compares the JPBC-based implementation with Bouncy Castle 1.86
(`SM9Signer`, `SM9SigMasterPrivateKeyParameters`) over 10 seeded rounds:

- BC signs → JPBC verifies: 10/10 accepted
- JPBC signs → BC verifies: 10/10 accepted
- One-bit tampered BC signature → rejected by both

Encoding differences found and handled:

- BC master public key is `0x04 || x || y` (129 bytes); each Fq2 coordinate's two 32-byte halves are in the
  opposite order from JPBC, so they are swapped before loading into JPBC.
- BC signature is 32-byte `h || 0x04 || 64-byte S`; JPBC signature is 32-byte `h || 64-byte S`.

