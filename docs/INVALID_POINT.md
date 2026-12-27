# The S ∈ G1 guard

`SM9.verify()` rejects a signature when `signature.s.isValid()` returns `false`. This branch was the single
NO_COVERAGE mutant left after the mutation analysis in sm9-signature-java v1.1.0.

## Not reachable through deserialized bytes

`ResultSignature.fromByteArray` builds points with `curve.G1.newElement().setFromBytes(...)`. Flipping any
single bit in the 64-byte S part (512 variants) always produced a point for which `isValid()` returned `true`.
The guard is therefore not reachable from malformed signature bytes alone.

## Reachable when a ResultSignature is built directly

`ResultSignature` has public fields and a public constructor. A test in the `com.sm9` package can create a
G1 element with `curve.G1.newElement()`, randomize it, overwrite its coordinates, and obtain a point with
`isValid() == false`. Passing it to `SM9.verify` executes the guard and returns `false`.

`InvalidPointGuardTest` does exactly this. With this test the PITest result is 34/34 mutants killed.

## Scope note

This is a white-box test that uses package-private access to the curve groups; it is not an externally
reachable attack path.
