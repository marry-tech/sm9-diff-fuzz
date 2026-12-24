# Oracle strategy

A differential test needs an independent source of truth. Two oracles are planned:

## Oracle A — published test vectors

GM/T 0044.5 Annex A signature test vectors (the same ones already used in `sm9-signature-java` conformance tests). Cheap, authoritative, but limited to a handful of fixed inputs.

## Oracle B — second independent implementation

Candidates, to be evaluated after March 2027:

- GmSSL (C) — SM9 implementation
- A minimal independent Python/Java verifier written from the standard text

Differential check: feed the same (ID, message, signature) to both implementations and compare the boolean result. Any disagreement is recorded with the exact input.

Status: not started.
