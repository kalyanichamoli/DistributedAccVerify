package org.help.wallet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.javafaker.Faker;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Demonstration application for the volunteer verification wallet system.
 * <p>
 * This application demonstrates:
 * <ul>
 *   <li>Creating volunteers with cryptographic wallets</li>
 *   <li>Establishing certification hierarchies</li>
 *   <li>Certifying volunteers through digital signatures</li>
 *   <li>Validating volunteer credentials</li>
 *   <li>Serializing volunteer data to JSON</li>
 * </ul>
 * </p>
 *
 * <h3>Demo Scenario</h3>
 * <p>
 * The demo creates a three-level certification hierarchy:
 * <ol>
 *   <li>IMA Certified Member (root authority)</li>
 *   <li>NGO Co-Founder (certified by IMA member)</li>
 *   <li>10 Volunteers (certified by NGO co-founder)</li>
 * </ol>
 * </p>
 *
 * @author Volunteer Verification System
 * @version 1.0
 */
public class WalletUserApp {

  private static ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
  private static Random random = new Random();

  /**
   * Main entry point for the demonstration application.
   *
   * @param args command line arguments (not used)
   * @throws Exception if any error occurs during execution
   */
  public static void main(String[] args) throws Exception {
    new WalletUserApp().demo();
  }

  /**
   * Runs the demonstration of the volunteer verification system.
   * <p>
   * This method:
   * <ol>
   *   <li>Creates a root authority (IMA certified member)</li>
   *   <li>Creates and certifies an NGO co-founder</li>
   *   <li>Creates and certifies 10 volunteers</li>
   *   <li>Validates a volunteer's credentials</li>
   *   <li>Outputs JSON representations of the certified volunteers</li>
   * </ol>
   * </p>
   *
   * @throws JsonProcessingException if JSON serialization fails
   */
  public void demo() throws JsonProcessingException {
    Volunteer imaCertifiedMember = PersonUtils
        .volunteer("Siddharth", "Certified Member of IMA, New Delhi, Demo", "https://url.to.my.public.key.gov.in/volunteer/publickey");
    Volunteer ngoCoFounder = PersonUtils.volunteer("Bhuvan", "Co-Founder, XYZ NGO, New Delhi", "https://XYZ.NGO.org/volunteer/publickey");
    PersonUtils.certify(ngoCoFounder, imaCertifiedMember);
    System.out.println(mapper.writeValueAsString(ngoCoFounder));
    Faker faker = new Faker();
    List<Volunteer> volunteerList = IntStream.range(0, 10).mapToObj(i -> PersonUtils
        .volunteer(faker.name().name(), "Member ,XYZ NGO, New Delhi", "")).collect(Collectors.toList());
    volunteerList.forEach(volunteer -> PersonUtils.certify(volunteer, ngoCoFounder));
    System.out.println(mapper.writeValueAsString(volunteerList));

    //Do some basic validation simulation
    Person person = new Person("Common Person", "Looking for help");
    boolean validationResult = PersonUtils.validateVolunteerClaim(volunteerList.get(0));
    System.out.println("Validation result "+ validationResult);

    // IF you don't believe on cryptography, try messing it above data to get validation true for fake data.

  }




}
