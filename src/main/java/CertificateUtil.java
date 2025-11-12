import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

/**
 * Utility class for loading X.509 certificates and private keys from Java Keystore (JKS) files.
 * <p>
 * This class provides functionality to extract certificate details from JKS keystores,
 * which can then be used for signing and verification operations in the wallet system.
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * CertificateDetails details = CertificateUtil.getCertificateDetails(
 *     "/path/to/keystore.jks",
 *     "keystorePassword"
 * );
 * 
 * if (details != null) {
 *     PrivateKey privateKey = details.getPrivateKey();
 *     X509Certificate cert = details.getX509Certificate();
 *     // Use for signing operations
 * }
 * }</pre>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see CertificateDetails
 */
public class CertificateUtil {

  public static void main(String[] args) {
    CertificateUtil.getCertificateDetails("", "");
  }

  /**
   * Loads certificate and private key from a Java Keystore (JKS) file.
   * <p>
   * This method:
   * <ol>
   *   <li>Loads the keystore from the specified path</li>
   *   <li>Iterates through all aliases to find the first private key entry</li>
   *   <li>Extracts the private key and certificate chain</li>
   *   <li>Returns the first certificate in the chain with its private key</li>
   * </ol>
   * </p>
   *
   * @param jksPath file path to the Java Keystore (.jks) file
   * @param jksPassword password to access the keystore
   * @return CertificateDetails object containing private key and X509 certificate,
   *         or null if no private key entry is found or an error occurs
   */
  public static CertificateDetails getCertificateDetails(String jksPath, String jksPassword) {

    CertificateDetails certDetails = null;

    try {

      boolean isAliasWithPrivateKey = false;
      KeyStore keyStore = KeyStore.getInstance("JKS");

      // Provide location of Java Keystore and password for access
      keyStore.load(new FileInputStream(jksPath), jksPassword.toCharArray());

      // iterate over all aliases
      Enumeration<String> es = keyStore.aliases();
      String alias = "";
      while (es.hasMoreElements()) {
        alias = (String) es.nextElement();
        // if alias refers to a private key break at that point
        // as we want to use that certificate
        if (isAliasWithPrivateKey = keyStore.isKeyEntry(alias)) {
          break;
        }
      }

      if (isAliasWithPrivateKey) {

        KeyStore.PrivateKeyEntry pkEntry = (KeyStore.PrivateKeyEntry) keyStore.getEntry(alias,
            new KeyStore.PasswordProtection(jksPassword.toCharArray()));

        PrivateKey myPrivateKey = pkEntry.getPrivateKey();

        // Load certificate chain
        Certificate[] chain = keyStore.getCertificateChain(alias);

        certDetails = new CertificateDetails();
        certDetails.setPrivateKey(myPrivateKey);
        certDetails.setX509Certificate((X509Certificate) chain[0]);

      }

    } catch (KeyStoreException e) {
      e.printStackTrace();
    } catch (NoSuchAlgorithmException e) {
      e.printStackTrace();
    } catch (CertificateException e) {
      e.printStackTrace();
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    } catch (UnrecoverableEntryException e) {
      e.printStackTrace();
    }

    return certDetails;
  }
}
