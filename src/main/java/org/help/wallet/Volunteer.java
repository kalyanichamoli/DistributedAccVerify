package org.help.wallet;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Represents a volunteer with cryptographic wallet and certification capabilities.
 * <p>
 * A volunteer extends {@link Person} with additional fields for cryptographic verification,
 * certification tracking, and trust chain management. Each volunteer has:
 * <ul>
 *   <li>A cryptographic wallet containing RSA key pair</li>
 *   <li>Digital signature from a certifying authority</li>
 *   <li>List of roles they are certified for</li>
 *   <li>Chain of trust authorities</li>
 * </ul>
 * </p>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see Person
 * @see Wallet
 * @see SignatureAuthority
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Volunteer extends Person {
  /**
   * Cryptographic wallet containing public/private key pair for this volunteer.
   */
  private Wallet wallet;
  
  /**
   * URL where this volunteer's public key can be verified.
   * <p>
   * Example: "https://organization.org/volunteers/john/publickey"
   * </p>
   */
  private String validationUrl;
  
  /**
   * Base64-encoded RSA signature from the certifying authority.
   * <p>
   * This signature covers the volunteer's validated information and proves certification.
   * </p>
   */
  private String signature;
  
  /**
   * Public key of the authority who certified this volunteer.
   * <p>
   * Used to validate the signature.
   * </p>
   */
  private String signatureKey;
  
  /**
   * List of roles this volunteer is certified for.
   * <p>
   * Examples: "Oxygen", "Medicine", "Ambulance", "Medical Equipments"
   * </p>
   */
  private List<String> certifiedForRoles;
  
  /**
   * Chain of signature authorities that provide trust.
   * <p>
   * This list includes the direct certifier and all authorities in their trust chain,
   * forming a hierarchical verification path.
   * </p>
   */
  private List<SignatureAuthority> trustAuthorities = new ArrayList<>();
  
  /**
   * Geographic location where this volunteer operates.
   */
  private String city;

  /**
   * Adds a list of signature authorities to the volunteer's trust chain.
   * <p>
   * This method is typically called during certification to propagate the
   * certifier's trust chain to the certified volunteer.
   * </p>
   *
   * @param authorities list of signature authorities to add to the trust chain
   */
  public void addAuthority(List<SignatureAuthority> authorities) {
    trustAuthorities.addAll(authorities);
  }

  /**
   * Returns a formatted string of the volunteer's validated information.
   * <p>
   * This is the data that gets signed during certification. Any modification to
   * these fields after signing will cause signature validation to fail.
   * </p>
   *
   * @return formatted string containing name, identifier, validation URL, city, and certified roles
   */
  public String validatedInfo() {
    return getName() + "-" + getIdentifier() + "-" + getValidationUrl() + "- CITY ["+getCity()+"] Roles ["+getCertifiedForRoles()+"]";
  }

}
