package org.help.wallet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Represents a cryptographic wallet containing an RSA key pair.
 * <p>
 * The wallet stores both public and private keys in Base64-encoded format.
 * The private key is annotated with {@code @JsonIgnore} to prevent accidental
 * exposure during JSON serialization.
 * </p>
 *
 * <h3>Security Considerations</h3>
 * <ul>
 *   <li>Private keys should never be transmitted or shared</li>
 *   <li>Store private keys securely in encrypted storage</li>
 *   <li>Public keys can be freely distributed for verification</li>
 * </ul>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see RsaWalletGenerator
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Wallet {
  /**
   * Base64-encoded RSA public key.
   * <p>
   * This key can be safely shared and is used by others to verify signatures.
   * It is included in JSON serialization.
   * </p>
   */
  private String publicKey;

  /**
   * Base64-encoded RSA private key.
   * <p>
   * This key must be kept secret and is used to create digital signatures.
   * It is excluded from JSON serialization via {@code @JsonIgnore}.
   * </p>
   */
  @JsonIgnore
  private String privateKey;

}
