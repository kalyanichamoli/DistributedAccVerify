package org.help.wallet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Represents a person with basic identification information.
 * <p>
 * This is the base class for more specific person types like {@link Volunteer}.
 * It contains fundamental identity information needed for any participant in the system.
 * </p>
 *
 * @author Volunteer Verification System
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Person {
  /**
   * Full name of the person.
   */
  private String name;
  
  /**
   * Unique identifier or description of the person.
   * <p>
   * Examples: "Member of XYZ Organization", "Community Volunteer, Delhi"
   * </p>
   */
  private String identifier;
}
