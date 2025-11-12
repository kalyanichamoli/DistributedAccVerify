package org.help.wallet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Represents an authority in the certification chain who can validate volunteers.
 * <p>
 * A signature authority is an entity that has certified a volunteer. Each authority
 * has a unique identity, a URL where their public key can be verified, and their
 * public key for signature validation.
 * </p>
 *
 * <h3>Trust Chain</h3>
 * <p>
 * When a volunteer is certified, they inherit the trust chain of their certifier,
 * creating a hierarchical verification structure.
 * </p>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see Volunteer
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SignatureAuthority {
  /**
   * Unique identifier of the authority.
   * <p>
   * Typically formatted as: "Name_Identifier" (e.g., "IMA_Delhi_DrSmith")
   * </p>
   */
  private String identity;
  
  /**
   * URL where the authority's public key can be verified.
   * <p>
   * Example: "https://ima.gov.in/officers/smith/publickey"
   * </p>
   */
  private String validationUrl;
  
  /**
   * Base64-encoded RSA public key of the authority.
   * <p>
   * Used to validate signatures created by this authority.
   * </p>
   */
  private String publicKey;
}
