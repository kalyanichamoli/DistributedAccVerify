package org.help.wallet;

import java.io.ByteArrayInputStream;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Utility class for creating and validating RSA digital signatures.
 * <p>
 * This class provides methods to:
 * <ul>
 *   <li>Generate RSA signatures using SHA256withRSA algorithm</li>
 *   <li>Validate RSA signatures against data and public keys</li>
 * </ul>
 * </p>
 *
 * <h3>Cryptographic Details</h3>
 * <ul>
 *   <li>Algorithm: SHA256withRSA</li>
 *   <li>Key Format: PKCS#8 (private), X.509 (public)</li>
 *   <li>Encoding: Base64</li>
 *   <li>Buffer Size: 2048 bytes</li>
 * </ul>
 *
 * @author Volunteer Verification System
 * @version 1.0
 */
public class RSASignature {

  private Base64.Encoder encoder = Base64.getEncoder();
  private Base64.Decoder decoder = Base64.getDecoder();

  /**
   * Generates a digital signature for the provided data using the wallet's private key.
   * <p>
   * The signature is created using the SHA256withRSA algorithm and returned as a
   * Base64-encoded string. The data is processed in 2048-byte chunks.
   * </p>
   *
   * @param data byte array of data to be signed
   * @param wallet wallet containing the private key for signing
   * @return Base64-encoded RSA signature string
   * @throws RuntimeException wrapping any signature generation exceptions
   */
  public String generate(byte[] data, Wallet wallet) {
    try {
      final Signature sign = Signature.getInstance("SHA256withRSA");
      sign.initSign(privateKey(decoder.decode(wallet.getPrivateKey())));
      byte[] buf = new byte[2048];
      ByteArrayInputStream in = new ByteArrayInputStream(data);
      int len;
      while ((len = in.read(buf)) != -1) {
        sign.update(buf, 0, len);
      }
      byte[] signature = sign.sign();
      return encoder.encodeToString(signature);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

  }

  /**
   * Validates a digital signature against the data and public key.
   * <p>
   * Verifies that the signature was created by the private key corresponding to
   * the provided public key, and that the data has not been modified since signing.
   * </p>
   *
   * @param signature Base64-encoded signature string
   * @param publicKey Base64-encoded public key string
   * @param data original byte array that was signed
   * @return true if signature is valid, false if invalid or data was tampered with
   * @throws RuntimeException wrapping any validation exceptions
   */
  public boolean validate(String signature, String publicKey, byte[] data) {
    try {
      final Signature sign = Signature.getInstance("SHA256withRSA");
      sign.initVerify(publicKey(decoder.decode(publicKey)));
      byte[] buf = new byte[2048];
      ByteArrayInputStream in = new ByteArrayInputStream(data);
      int len;
      while ((len = in.read(buf)) != -1) {
        sign.update(buf, 0, len);
      }
      return sign.verify(decoder.decode(signature));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Converts byte array to PrivateKey object using PKCS8 encoding.
   *
   * @param data byte array of the private key
   * @return PrivateKey object
   * @throws InvalidKeySpecException if the key specification is invalid
   * @throws NoSuchAlgorithmException if RSA algorithm is not available
   */
  private PrivateKey privateKey(byte[] data) throws InvalidKeySpecException, NoSuchAlgorithmException {
    PKCS8EncodedKeySpec ks = new PKCS8EncodedKeySpec(data);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePrivate(ks);
  }

  /**
   * Converts byte array to PublicKey object using X509 encoding.
   *
   * @param data byte array of the public key
   * @return PublicKey object
   * @throws NoSuchAlgorithmException if RSA algorithm is not available
   * @throws InvalidKeySpecException if the key specification is invalid
   */
  private PublicKey publicKey(byte[] data) throws NoSuchAlgorithmException, InvalidKeySpecException {
    X509EncodedKeySpec ks = new X509EncodedKeySpec(data);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePublic(ks);
  }
}
