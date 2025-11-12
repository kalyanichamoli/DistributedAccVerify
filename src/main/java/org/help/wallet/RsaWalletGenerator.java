package org.help.wallet;

import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * RSA-based implementation of wallet generation.
 * <p>
 * Generates cryptographic wallets using 2048-bit RSA key pairs.
 * Keys are Base64-encoded for easy storage and transmission.
 * </p>
 *
 * <h3>Algorithm Specifications</h3>
 * <ul>
 *   <li>Algorithm: RSA</li>
 *   <li>Key Size: 2048 bits</li>
 *   <li>Encoding: Base64</li>
 * </ul>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see WalletGenerator
 * @see Wallet
 */
public class RsaWalletGenerator implements WalletGenerator {

  private Base64.Encoder encoder = Base64.getEncoder();


  /**
   * Generates a new wallet with 2048-bit RSA key pair.
   * <p>
   * Creates a new public/private key pair using RSA algorithm.
   * Both keys are encoded in Base64 format for easy storage and transmission.
   * </p>
   *
   * @return new Wallet containing Base64-encoded public and private keys
   * @throws RuntimeException wrapping NoSuchAlgorithmException if RSA is not available
   */
  public Wallet generate() {
    try {
      KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
      kpg.initialize(2048);
      KeyPair pair = kpg.generateKeyPair();
      return new Wallet(encodeKey(pair.getPublic()), encodeKey(pair.getPrivate()));
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Encodes a cryptographic key to Base64 string format.
   *
   * @param key the key to encode (PublicKey or PrivateKey)
   * @return Base64-encoded string representation of the key
   */
  private String encodeKey(Key key) {
    return encoder.encodeToString(key.getEncoded());
  }
}
