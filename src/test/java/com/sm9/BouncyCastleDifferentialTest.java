package com.sm9;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;

import org.bouncycastle.crypto.params.ParametersWithID;
import org.bouncycastle.crypto.params.SM9SigMasterPrivateKeyParameters;
import org.bouncycastle.crypto.params.SM9SigMasterPublicKeyParameters;
import org.bouncycastle.crypto.params.SM9SigPrivateKeyParameters;
import org.bouncycastle.crypto.signers.SM9Signer;
import org.junit.Test;

import it.unisa.dia.gas.plaf.jpbc.field.curve.CurveElement;

/**
 * Differential test: JPBC-based implementation vs Bouncy Castle 1.86 SM9.
 *
 * Encoding facts verified against both libraries:
 *  - BC master public key: 0x04 || x || y, each Fq2 coordinate 64 bytes, with
 *    the two 32-byte halves in the opposite order from JPBC.
 *  - BC signature: 32-byte h || 0x04 || 64-byte S.
 *  - JPBC signature: 32-byte h || 64-byte S, 32-byte big-endian h.
 */
public class BouncyCastleDifferentialTest {

    private static final BigInteger N =
            new BigInteger("B640000002A3A6F1D603AB4FF58EC74449F2934B18EA8BEEE56EE19CD69ECF25", 16);
    private static final int ROUNDS = 10;

    private static byte[] swapFq2Halves(byte[] in) {
        byte[] out = new byte[in.length];
        for (int off = 0; off < in.length; off += 64) {
            System.arraycopy(in, off + 32, out, off, 32);
            System.arraycopy(in, off, out, off + 32, 32);
        }
        return out;
    }

    @Test
    public void bothImplementationsAgreeOnRandomInputs() throws Exception {
        SM9Curve curve = new SM9Curve();
        SM9 sm9 = new SM9(curve);
        KGC kgc = new KGC(curve);
        Random rand = new Random(20261226L);

        for (int i = 0; i < ROUNDS; i++) {
            BigInteger ks = new BigInteger(255, rand).mod(N.subtract(BigInteger.ONE)).add(BigInteger.ONE);
            SM9SigMasterPrivateKeyParameters msk = new SM9SigMasterPrivateKeyParameters(ks);
            SM9SigMasterPublicKeyParameters bmpk = msk.getPublicKeyParameters();
            String id = "user" + i + "@fuzz.test";
            byte[] msg = ("differential message " + i).getBytes("UTF-8");
            SM9SigPrivateKeyParameters bsk = msk.generateUserKey(id.getBytes("UTF-8"));

            // 1) BC signs, JPBC verifies
            SM9Signer bcSigner = new SM9Signer();
            bcSigner.init(true, bsk);
            bcSigner.update(msg, 0, msg.length);
            byte[] bcSig = bcSigner.generateSignature();

            CurveElement q = curve.G2.newElement();
            byte[] encoded = bmpk.getEncoded();
            q.setFromBytes(swapFq2Halves(Arrays.copyOfRange(encoded, 1, encoded.length)));
            MasterPublicKey jmpk = new MasterPublicKey(q, true);

            BigInteger h = new BigInteger(1, Arrays.copyOfRange(bcSig, 0, 32));
            CurveElement s = curve.G1.newElement();
            s.setFromBytes(Arrays.copyOfRange(bcSig, 33, bcSig.length));
            assertTrue("BC-signed signature rejected by JPBC at round " + i,
                    sm9.verify(jmpk, id, msg, new ResultSignature(h, s)));

            // 2) A tampered BC signature is rejected by both
            byte[] tampered = bcSig.clone();
            tampered[tampered.length - 1] ^= 0x01;
            SM9Signer bcVerifier = new SM9Signer();
            bcVerifier.init(false, new ParametersWithID(bmpk, id.getBytes("UTF-8")));
            bcVerifier.update(msg, 0, msg.length);
            assertFalse("BC accepted tampered signature at round " + i, bcVerifier.verifySignature(tampered));

            byte[] tamperedJpbc = new byte[96];
            System.arraycopy(tampered, 0, tamperedJpbc, 0, 32);
            System.arraycopy(tampered, 33, tamperedJpbc, 32, 64);
            assertFalse("JPBC accepted tampered signature at round " + i,
                    sm9.verify(jmpk, id, msg, ResultSignature.fromByteArray(curve, tamperedJpbc)));

            // 3) JPBC signs, BC verifies
            PrivateKey jsk = kgc.genPrivateKey(new MasterPrivateKey(ks), id, PrivateKeyType.KEY_SIGN);
            ResultSignature jsig = sm9.sign(jmpk, jsk, msg);
            byte[] jbytes = jsig.toByteArray();
            byte[] forBc = new byte[97];
            System.arraycopy(jbytes, 0, forBc, 0, 32);
            forBc[32] = 0x04;
            System.arraycopy(jbytes, 32, forBc, 33, 64);

            SM9Signer bcVerifier2 = new SM9Signer();
            bcVerifier2.init(false, new ParametersWithID(bmpk, id.getBytes("UTF-8")));
            bcVerifier2.update(msg, 0, msg.length);
            assertTrue("JPBC-signed signature rejected by BC at round " + i, bcVerifier2.verifySignature(forBc));
        }
    }
}
