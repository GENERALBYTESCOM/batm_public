package com.generalbytes.batm.server.extensions.extra.nano.util;

import org.bouncycastle.crypto.digests.Blake2bDigest;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Karl Oczadly
 */
public class NanoUtil {

    public static final NanoUtil NANO = new NanoUtil(30, "nano", "nano", "xrb");

    /*
     * Allows basic validation of address, omitting URI scheme and query arguments if provided.
     * Group 1: URI (optional), 2: prefix, 3: pubkey + checksum
     */
    private static final Pattern ADDR_PATTERN =
            Pattern.compile("^(?:(\\w+):)?(\\w+)_([13][13456789abcdefghijkmnopqrstuwxyz]{59})(?:\\?.*)?$");

    private static final String ADDR_ALPHABET = "13456789abcdefghijkmnopqrstuwxyz";
    private static final BigInteger CHECKSUM_MASK = BigInteger.ONE.shiftLeft(40).subtract(BigInteger.ONE);

    private final int unitExp;
    private final String uriScheme, defaultPrefix;
    private final String[] allPrefixes;
    private final BigDecimal maxUnitVal;

    /**
     * @param unitExp       1 unit = 10<sup>x</sup> raw, {@code x} being this value
     * @param addrUriScheme the uri scheme (eg: {@code nano})
     * @param addrPrefixes  a set of address prefixes, the first being the default (eg: {@code xrb})
     */
    public NanoUtil(int unitExp, String addrUriScheme, String... addrPrefixes) {
        this.unitExp = unitExp;
        this.uriScheme = addrUriScheme;
        this.defaultPrefix = addrPrefixes[0];
        this.allPrefixes = addrPrefixes;
        this.maxUnitVal = BigDecimal.valueOf(2).pow(128).subtract(BigDecimal.ONE).movePointLeft(unitExp);
    }


    public String parseAddress(String addr) {
        Matcher m = ADDR_PATTERN.matcher(addr.trim().toLowerCase());
        if (!m.matches())
            throw new IllegalArgumentException("Invalid address \"" + addr + "\" (regex doesn't match).");
        if (m.group(1) != null && !m.group(1).equalsIgnoreCase(uriScheme))
            throw new IllegalArgumentException("Invalid address \"" + addr + "\" (unsupported URI scheme).");
        String prefix = m.group(2);
        if (Arrays.stream(allPrefixes).noneMatch(prefix::equalsIgnoreCase))
            throw new IllegalArgumentException("Invalid address \"" + addr + "\" (unsupported prefix).");
        if (!isChecksumValid(m.group(3)))
            throw new IllegalArgumentException("Invalid address \"" + addr + "\" (checksum mismatch).");

        return defaultPrefix + "_" + m.group(3);
    }

    /*
     * The 60 encoded characters carry 4 zero padding bits, the 256-bit public key and a 40-bit checksum, which is the
     * 5-byte Blake2b digest of the public key in reverse byte order.
     */
    private static boolean isChecksumValid(String encoded) {
        BigInteger value = BigInteger.ZERO;
        for (int i = 0; i < encoded.length(); i++) {
            value = value.shiftLeft(5).or(BigInteger.valueOf(ADDR_ALPHABET.indexOf(encoded.charAt(i))));
        }
        byte[] publicKey = toUnsignedBytes(value.shiftRight(40), 32);
        byte[] checksum = toUnsignedBytes(value.and(CHECKSUM_MASK), 5);

        Blake2bDigest digest = new Blake2bDigest(40);
        digest.update(publicKey, 0, publicKey.length);
        byte[] expected = new byte[5];
        digest.doFinal(expected, 0);
        for (int i = 0; i < expected.length; i++) {
            if (expected[i] != checksum[expected.length - 1 - i])
                return false;
        }
        return true;
    }

    private static byte[] toUnsignedBytes(BigInteger value, int length) {
        byte[] bytes = value.toByteArray();
        byte[] out = new byte[length];
        int copy = Math.min(bytes.length, length);
        System.arraycopy(bytes, bytes.length - copy, out, length - copy, copy);
        return out;
    }

    public void validateAmount(BigDecimal amount) {
        if (amount.stripTrailingZeros().scale() > unitExp)
            throw new IllegalArgumentException("Invalid amount (too many decimal places).");
        if (amount.compareTo(maxUnitVal) > 0)
            throw new IllegalArgumentException("Invalid amount (value too large).");
        if (amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Invalid amount (value is negative).");
    }

    public BigInteger amountToRaw(BigDecimal amount) {
        validateAmount(amount);
        return amount.movePointRight(unitExp).toBigIntegerExact();
    }

    public BigDecimal amountFromRaw(BigInteger raw) {
        BigDecimal amount = new BigDecimal(raw).movePointLeft(unitExp);
        validateAmount(amount);
        return amount;
    }

}
