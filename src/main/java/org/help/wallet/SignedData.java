package org.help.wallet;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * A data structure that pairs data with its digital signature.
 * <p>
 * This class is useful for transmitting signed data where both the original
 * content and its cryptographic signature need to be kept together.
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * RSASignature rsaSig = new RSASignature();
 * Wallet wallet = new RsaWalletGenerator().generate();
 * 
 * String data = "Important document";
 * String signature = rsaSig.generate(data.getBytes(), wallet);
 * 
 * SignedData signedData = new SignedData(data, signature);
 * }</pre>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see RSASignature
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SignedData {
  /**
   * The original data that was signed.
   */
  private String data;
  
  /**
   * Base64-encoded RSA signature of the data.
   */
  private String signature;
}
