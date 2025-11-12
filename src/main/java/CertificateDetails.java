import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * Container class for holding a private key and its associated X.509 certificate.
 * <p>
 * This class is used to store certificate details loaded from keystores or
 * other certificate sources. It pairs a private key with its corresponding
 * X.509 certificate for use in signing and verification operations.
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * CertificateDetails details = new CertificateDetails();
 * details.setPrivateKey(privateKey);
 * details.setX509Certificate(certificate);
 * 
 * // Access certificate information
 * String subject = details.getX509Certificate().getSubjectDN().toString();
 * Date validUntil = details.getX509Certificate().getNotAfter();
 * }</pre>
 *
 * @author Volunteer Verification System
 * @version 1.0
 * @see CertificateUtil
 */
public class CertificateDetails {

  /**
   * The private key associated with the certificate.
   * <p>
   * Used for signing operations. Must be kept secure.
   * </p>
   */
  private PrivateKey privateKey;

  /**
   * The X.509 certificate containing public key and metadata.
   * <p>
   * Contains information such as subject, issuer, validity period, and public key.
   * </p>
   */
  private X509Certificate x509Certificate;


  /**
   * Gets the private key.
   *
   * @return the private key
   */
  public PrivateKey getPrivateKey() {
    return privateKey;
  }

  /**
   * Sets the private key.
   *
   * @param privateKey the private key to set
   */
  public void setPrivateKey(PrivateKey privateKey) {
    this.privateKey = privateKey;
  }

  /**
   * Gets the X.509 certificate.
   *
   * @return the X.509 certificate
   */
  public X509Certificate getX509Certificate() {
    return x509Certificate;
  }

  /**
   * Sets the X.509 certificate.
   *
   * @param x509Certificate the X.509 certificate to set
   */
  public void setX509Certificate(X509Certificate x509Certificate) {
    this.x509Certificate = x509Certificate;
  }
}