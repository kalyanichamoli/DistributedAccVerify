package org.help.wallet;

import java.security.NoSuchAlgorithmException;

/**
 * Interface defining the contract for wallet generation implementations.
 * <p>
 * Implementations of this interface are responsible for generating cryptographic
 * wallets containing public/private key pairs. Different implementations may use
 * different cryptographic algorithms or key sizes.
 * </p>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see RsaWalletGenerator
 * @see Wallet
 */
public interface WalletGenerator {

  /**
   * Generates a new cryptographic wallet with public/private key pair.
   *
   * @return a new Wallet instance containing generated keys
   * @throws NoSuchAlgorithmException if the cryptographic algorithm is not available
   */
  Wallet generate() throws NoSuchAlgorithmException;

}
