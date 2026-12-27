package com.sm9;

import static org.junit.Assert.assertFalse;

import org.junit.Test;

import it.unisa.dia.gas.plaf.jpbc.field.curve.CurveElement;

public class InvalidPointGuardTest {

    @Test
    public void offCurvePointIsRejectedBeforePairing() throws Exception {
        SM9Curve curve = new SM9Curve();
        KGC kgc = new KGC(curve);
        SM9 sm9 = new SM9(curve);
        MasterKeyPair mkp = kgc.genSignMasterKeyPair();

        String id = "alice@fuzz.test";
        byte[] data = "fuzz message".getBytes();
        PrivateKey sk = kgc.genPrivateKey(mkp.getPrivateKey(), id, PrivateKeyType.KEY_SIGN);
        ResultSignature good = sm9.sign(mkp.getPublicKey(), sk, data);

        CurveElement off = curve.G1.newElement();
        off.setToRandom();
        off.getX().set(12345);
        off.getY().set(67890);
        assertFalse(off.isValid());

        ResultSignature bad = new ResultSignature(good.h, off);
        assertFalse(sm9.verify(mkp.getPublicKey(), id, data, bad));
    }
}
