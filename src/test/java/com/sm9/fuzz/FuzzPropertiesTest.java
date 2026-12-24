package com.sm9.fuzz;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Random;

import org.junit.Before;
import org.junit.Test;

import com.sm9.KGC;
import com.sm9.MasterKeyPair;
import com.sm9.PrivateKey;
import com.sm9.PrivateKeyType;
import com.sm9.ResultSignature;
import com.sm9.SM9;
import com.sm9.SM9Curve;

public class FuzzPropertiesTest {

    private static final long SEED = 20261223L;
    private static final int RANDOM_BYTE_CASES = 500;

    private SM9Curve curve;
    private KGC kgc;
    private SM9 sm9;
    private MasterKeyPair masterKeyPair;

    @Before
    public void setUp() {
        curve = new SM9Curve();
        kgc = new KGC(curve);
        sm9 = new SM9(curve);
        masterKeyPair = kgc.genSignMasterKeyPair();
    }

    private static String randomId(Random r) {
        int len = 1 + r.nextInt(24);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            sb.append((char) ('a' + r.nextInt(26)));
        }
        return sb.toString() + "@fuzz.test";
    }

    private static byte[] randomBytes(Random r, int len) {
        byte[] b = new byte[len];
        r.nextBytes(b);
        return b;
    }

    @Test
    public void validSignaturesAlwaysVerify() throws Exception {
        Random r = new Random(SEED);
        for (int i = 0; i < 3; i++) {
            String id = randomId(r);
            byte[] data = randomBytes(r, 1 + r.nextInt(64));
            PrivateKey sk = kgc.genPrivateKey(masterKeyPair.getPrivateKey(), id, PrivateKeyType.KEY_SIGN);
            ResultSignature sig = sm9.sign(masterKeyPair.getPublicKey(), sk, data);
            assertTrue("valid signature rejected at iteration " + i, sm9.verify(masterKeyPair.getPublicKey(), id, data, sig));
        }
    }

    @Test
    public void singleBitFlipNeverVerifies() throws Exception {
        Random rand = new Random(SEED + 1);
        String id = "alice@fuzz.test";
        byte[] data = "fuzz message".getBytes();
        PrivateKey sk = kgc.genPrivateKey(masterKeyPair.getPrivateKey(), id, PrivateKeyType.KEY_SIGN);
        ResultSignature sig = sm9.sign(masterKeyPair.getPublicKey(), sk, data);
        byte[] bytes = sig.toByteArray();
        for (int i = 0; i < 10; i++) {
            int pos = 32 + rand.nextInt(bytes.length - 32);
            byte[] tampered = bytes.clone();
            tampered[pos] ^= (byte) (1 << rand.nextInt(8));
            try {
                ResultSignature ts = ResultSignature.fromByteArray(curve, tampered);
                assertFalse("tampered signature accepted at pos " + pos + ", iteration " + i,
                        sm9.verify(masterKeyPair.getPublicKey(), id, data, ts));
            } catch (IllegalArgumentException expected) {
                // documented rejection
            }
        }
    }

    @Test
    public void randomGarbageIsRejectedInAControlledWay() throws Exception {
        Random rand = new Random(SEED + 2);
        String id = "bob@fuzz.test";
        byte[] data = "fuzz message".getBytes();
        PrivateKey sk = kgc.genPrivateKey(masterKeyPair.getPrivateKey(), id, PrivateKeyType.KEY_SIGN);
        ResultSignature valid = sm9.sign(masterKeyPair.getPublicKey(), sk, data);

        for (int i = 0; i < RANDOM_BYTE_CASES; i++) {
            byte[] garbage = randomBytes(rand, rand.nextInt(300));
            ResultSignature parsed;
            try {
                parsed = ResultSignature.fromByteArray(curve, garbage);
            } catch (IllegalArgumentException expected) {
                continue;
            } catch (RuntimeException e) {
                fail("Unexpected exception from fromByteArray at case " + i + ": " + e.getClass().getName());
                return;
            }
            try {
                boolean ok = sm9.verify(masterKeyPair.getPublicKey(), id, data, parsed);
                assertFalse("garbage signature accepted at case " + i, ok);
            } catch (IllegalArgumentException expected) {
                // documented rejection
            } catch (RuntimeException e) {
                fail("Unexpected exception from verify at case " + i + ": " + e.getClass().getName());
            }
        }
        assertTrue(sm9.verify(masterKeyPair.getPublicKey(), id, data, valid));
    }
}
