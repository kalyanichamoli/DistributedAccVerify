package org.help.wallet;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Utility class for creating, certifying, and validating volunteers.
 * <p>
 * This class provides the main API for the volunteer verification system:
 * <ul>
 *   <li>Creating volunteers with generated wallets</li>
 *   <li>Certifying volunteers through digital signatures</li>
 *   <li>Validating volunteer certifications</li>
 * </ul>
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * // Create root authority
 * Volunteer authority = PersonUtils.volunteer("Dr. Smith", "IMA Officer", "https://ima.gov.in/key");
 * 
 * // Create and certify volunteer
 * Volunteer volunteer = PersonUtils.volunteer("John Doe", "Volunteer", "https://org.com/john/key");
 * PersonUtils.certify(volunteer, authority);
 * 
 * // Validate certification
 * boolean isValid = PersonUtils.validateVolunteerClaim(volunteer);
 * }</pre>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see Volunteer
 * @see RSASignature
 * @see RsaWalletGenerator
 */
public class PersonUtils {


  private static final RsaWalletGenerator walletGenerator = new RsaWalletGenerator();
  private static final RSASignature rsaSignature = new RSASignature();
  private static final Random random = new Random();
  private static List<String> roles = Arrays.asList("Oxygen", "Medicine", "Medical Equipments", "Ventilators", "Ambulance", "Concentrators");
  private static List<String> cities = Arrays.asList("Delhi", "Noida", "Banglore", "Faridabad", "Ghaziyabad", "Mumbai");

  /**
   * Creates a new volunteer with a generated wallet and random certifications.
   * <p>
   * The created volunteer will have:
   * <ul>
   *   <li>A newly generated RSA wallet (2048-bit keys)</li>
   *   <li>Randomly assigned city from predefined list</li>
   *   <li>2 randomly assigned certified roles</li>
   * </ul>
   * </p>
   *
   * @param name full name of the volunteer
   * @param identifier unique identifier or description
   * @param validationUrl URL where the volunteer's public key can be verified
   * @return fully initialized Volunteer object with wallet and random attributes
   */
  public static Volunteer volunteer(String name, String identifier, String validationUrl) {
    Volunteer volunteer = new Volunteer();
    volunteer.setName(name);
    volunteer.setWallet(walletGenerator.generate());
    volunteer.setIdentifier(identifier);
    volunteer.setValidationUrl(validationUrl);
    volunteer.setCertifiedForRoles(roles(2));
    volunteer.setCity(cities.get(random.nextInt(cities.size() - 1)));
    return volunteer;
  }

  /**
   * Creates a digital signature certifying one volunteer by another.
   * <p>
   * This method establishes a trust relationship by:
   * <ol>
   *   <li>Generating an RSA signature using the certifier's private key</li>
   *   <li>Setting the signature and certifier's public key on the certified volunteer</li>
   *   <li>Adding the certifier to the certified volunteer's trust authority chain</li>
   *   <li>Propagating the entire trust chain from certifier to certified volunteer</li>
   * </ol>
   * </p>
   *
   * <h3>Security Note</h3>
   * <p>
   * The signature covers the volunteer's validated information (name, identifier, URL, city, roles).
   * Any modification to these fields after certification will cause validation to fail.
   * </p>
   *
   * @param personToCertify the volunteer being certified
   * @param certifiedBy the volunteer providing certification (must have a wallet)
   */
  public static void certify(Volunteer personToCertify, Volunteer certifiedBy) {
    //Say some document validation has been performed here.
    personToCertify.setSignature(rsaSignature.generate(personToCertify.validatedInfo().getBytes(), certifiedBy.getWallet()));
    personToCertify.setSignatureKey(certifiedBy.getWallet().getPublicKey());
    List<SignatureAuthority> signatureAuthorities = new ArrayList<>();
    signatureAuthorities.add(new SignatureAuthority(certifiedBy.getName() + "_" + certifiedBy.getIdentifier(), certifiedBy.getValidationUrl(),
        certifiedBy.getWallet().getPublicKey()));
    signatureAuthorities.addAll(certifiedBy.getTrustAuthorities());
    personToCertify.addAuthority(signatureAuthorities);
  }

  /**
   * Validates a volunteer's certification by verifying the digital signature.
   * <p>
   * This method checks that:
   * <ul>
   *   <li>The signature is valid for the volunteer's current information</li>
   *   <li>The signature was created using the private key matching the stored public key</li>
   *   <li>The volunteer's information hasn't been tampered with since certification</li>
   * </ul>
   * </p>
   *
   * @param volunteerToValidated the volunteer whose certification needs validation
   * @return true if the signature is valid and the volunteer information is authentic, false otherwise
   */
  public static boolean validateVolunteerClaim(Volunteer volunteerToValidated) {
    return rsaSignature.validate(volunteerToValidated.getSignature(), volunteerToValidated.getSignatureKey(), volunteerToValidated.validatedInfo().getBytes());
  }

  private static List<String> roles(int count) {
    return IntStream.range(0, count).mapToObj(i -> roles.get(random.nextInt(roles.size() - 1))).collect(toList());
  }
}
