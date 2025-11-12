# API Documentation - Volunteer Verification Wallet System

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Core Components](#core-components)
  - [Person](#person)
  - [Volunteer](#volunteer)
  - [Wallet](#wallet)
  - [SignatureAuthority](#signatureauthority)
  - [SignedData](#signeddata)
- [Utility Classes](#utility-classes)
  - [PersonUtils](#personutils)
  - [WalletGenerator Interface](#walletgenerator-interface)
  - [RsaWalletGenerator](#rsawalletgenerator)
  - [RSASignature](#rsasignature)
  - [CertificateUtil](#certificateutil)
  - [CertificateDetails](#certificatedetails)
- [Quick Start Guide](#quick-start-guide)
- [Usage Examples](#usage-examples)
- [Security Considerations](#security-considerations)

---

## Overview

The Volunteer Verification Wallet System is a decentralized identity verification framework designed to authenticate volunteers without relying on a central authority. The system uses RSA public-key cryptography to create a chain of trust where verified volunteers can certify other volunteers.

### Key Features
- **Decentralized Verification**: No central authority needed for validation
- **Cryptographic Signatures**: RSA SHA256 signatures for data integrity
- **Chain of Trust**: Hierarchical certification system
- **Role-based Certification**: Volunteers can be certified for specific roles
- **Geographic Information**: City-based volunteer tracking

---

## Architecture

The system is built around three main concepts:

1. **Wallet**: A pair of RSA keys (public/private) that uniquely identifies a volunteer
2. **Signature**: Digital signature created by a certifying authority to validate volunteer information
3. **Trust Chain**: A list of signature authorities forming a verification hierarchy

```
┌─────────────────┐
│ Root Authority  │ (e.g., IMA Certified Member)
└────────┬────────┘
         │ certifies
         ▼
┌─────────────────┐
│   NGO Founder   │
└────────┬────────┘
         │ certifies
         ▼
┌─────────────────┐
│   Volunteer     │
└─────────────────┘
```

---

## Core Components

### Person

**Package**: `org.help.wallet`

A base class representing a person with basic identification information.

#### Class Definition
```java
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Person {
  private String name;
  private String identifier;
}
```

#### Properties

| Property | Type | Description |
|----------|------|-------------|
| `name` | String | Full name of the person |
| `identifier` | String | Unique identifier or description (e.g., "Member of XYZ Organization") |

#### Methods

##### Getters and Setters
- `String getName()` - Returns the person's name
- `void setName(String name)` - Sets the person's name
- `String getIdentifier()` - Returns the person's identifier
- `void setIdentifier(String identifier)` - Sets the person's identifier

#### Example Usage

```java
Person person = new Person();
person.setName("John Doe");
person.setIdentifier("Community Volunteer, Delhi");

// Or using constructor
Person person = new Person("John Doe", "Community Volunteer, Delhi");
```

---

### Volunteer

**Package**: `org.help.wallet`

**Extends**: `Person`

Represents a volunteer with cryptographic wallet and certification capabilities.

#### Class Definition
```java
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Volunteer extends Person {
  private Wallet wallet;
  private String validationUrl;
  private String signature;
  private String signatureKey;
  private List<String> certifiedForRoles;
  private List<SignatureAuthority> trustAuthorities;
  private String city;
}
```

#### Properties

| Property | Type | Description |
|----------|------|-------------|
| `wallet` | Wallet | Cryptographic wallet containing public/private keys |
| `validationUrl` | String | URL where the volunteer's public key can be verified |
| `signature` | String | Base64-encoded RSA signature from certifying authority |
| `signatureKey` | String | Public key of the authority who certified this volunteer |
| `certifiedForRoles` | List&lt;String&gt; | Roles the volunteer is certified for (e.g., "Oxygen", "Medicine") |
| `trustAuthorities` | List&lt;SignatureAuthority&gt; | Chain of authorities who provide trust |
| `city` | String | Geographic location of the volunteer |

#### Methods

##### `void addAuthority(List<SignatureAuthority> authorities)`

Adds a list of signature authorities to the volunteer's trust chain.

**Parameters:**
- `authorities` - List of SignatureAuthority objects to add

**Example:**
```java
Volunteer volunteer = new Volunteer();
List<SignatureAuthority> authorities = new ArrayList<>();
authorities.add(new SignatureAuthority("IMA_Delhi", "https://ima.gov.in/key", "publicKey123"));
volunteer.addAuthority(authorities);
```

##### `String validatedInfo()`

Returns a formatted string of the volunteer's validated information.

**Returns:** String containing name, identifier, validation URL, city, and certified roles

**Format:** `"{name}-{identifier}-{validationUrl}- CITY [{city}] Roles [{roles}]"`

**Example:**
```java
Volunteer volunteer = PersonUtils.volunteer("Alice", "NGO Member", "https://ngo.org/alice/key");
String info = volunteer.validatedInfo();
// Returns: "Alice-NGO Member-https://ngo.org/alice/key- CITY [Delhi] Roles [[Oxygen, Medicine]]"
```

#### Complete Example

```java
// Create a volunteer
Volunteer volunteer = new Volunteer();
volunteer.setName("Dr. Sarah Johnson");
volunteer.setIdentifier("Medical Officer, Red Cross");
volunteer.setValidationUrl("https://redcross.org/volunteer/sarah/key");
volunteer.setCity("Mumbai");
volunteer.setCertifiedForRoles(Arrays.asList("Medicine", "Medical Equipments"));

// Generate wallet
RsaWalletGenerator walletGen = new RsaWalletGenerator();
volunteer.setWallet(walletGen.generate());

// Get validated info
String info = volunteer.validatedInfo();
System.out.println(info);
```

---

### Wallet

**Package**: `org.help.wallet`

Represents a cryptographic wallet containing RSA key pair for signing and verification.

#### Class Definition
```java
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Wallet {
  private String publicKey;
  
  @JsonIgnore
  private String privateKey;
}
```

#### Properties

| Property | Type | Description | Serialization |
|----------|------|-------------|---------------|
| `publicKey` | String | Base64-encoded RSA public key | Included in JSON |
| `privateKey` | String | Base64-encoded RSA private key | Excluded from JSON (@JsonIgnore) |

#### Security Notes

- The `privateKey` is annotated with `@JsonIgnore` to prevent accidental exposure in JSON serialization
- Private keys should be stored securely and never shared
- Public keys can be freely distributed for verification purposes

#### Example Usage

```java
// Create wallet using generator
RsaWalletGenerator generator = new RsaWalletGenerator();
Wallet wallet = generator.generate();

// Access public key (safe to share)
String publicKey = wallet.getPublicKey();
System.out.println("Public Key: " + publicKey);

// Private key (keep secure, won't be serialized to JSON)
String privateKey = wallet.getPrivateKey();

// Convert to JSON (privateKey will be excluded)
ObjectMapper mapper = new ObjectMapper();
String json = mapper.writeValueAsString(wallet);
```

---

### SignatureAuthority

**Package**: `org.help.wallet`

Represents an authority in the certification chain who can validate volunteers.

#### Class Definition
```java
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SignatureAuthority {
  private String identity;
  private String validationUrl;
  private String publicKey;
}
```

#### Properties

| Property | Type | Description |
|----------|------|-------------|
| `identity` | String | Unique identifier of the authority (e.g., "IMA_NewDelhi_DrSmith") |
| `validationUrl` | String | URL where the authority's public key can be verified |
| `publicKey` | String | Base64-encoded RSA public key of the authority |

#### Example Usage

```java
SignatureAuthority authority = new SignatureAuthority();
authority.setIdentity("IMA_Delhi_ChiefMedicalOfficer");
authority.setValidationUrl("https://ima.gov.in/officers/cmo/publickey");
authority.setPublicKey("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE...");

// Or using constructor
SignatureAuthority authority = new SignatureAuthority(
    "IMA_Delhi_ChiefMedicalOfficer",
    "https://ima.gov.in/officers/cmo/publickey",
    "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQE..."
);
```

---

### SignedData

**Package**: `org.help.wallet`

A data structure that pairs data with its digital signature.

#### Class Definition
```java
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SignedData {
  private String data;
  private String signature;
}
```

#### Properties

| Property | Type | Description |
|----------|------|-------------|
| `data` | String | The original data that was signed |
| `signature` | String | Base64-encoded RSA signature of the data |

#### Example Usage

```java
RSASignature rsaSig = new RSASignature();
Wallet wallet = new RsaWalletGenerator().generate();

String data = "Important message to sign";
String signature = rsaSig.generate(data.getBytes(), wallet);

SignedData signedData = new SignedData(data, signature);

// Later verify the signature
boolean isValid = rsaSig.validate(
    signedData.getSignature(),
    wallet.getPublicKey(),
    signedData.getData().getBytes()
);
```

---

## Utility Classes

### PersonUtils

**Package**: `org.help.wallet`

Central utility class for creating, certifying, and validating volunteers.

#### Static Methods

##### `Volunteer volunteer(String name, String identifier, String validationUrl)`

Creates a new volunteer with a generated wallet and random certifications.

**Parameters:**
- `name` - Full name of the volunteer
- `identifier` - Unique identifier or description
- `validationUrl` - URL where public key can be validated

**Returns:** Fully initialized Volunteer object with:
- Generated RSA wallet
- Random city assignment
- 2 random certified roles

**Example:**
```java
Volunteer volunteer = PersonUtils.volunteer(
    "Dr. Amanda Chen",
    "Emergency Medical Technician, City Hospital",
    "https://cityhospital.org/volunteers/amanda/key"
);

System.out.println("City: " + volunteer.getCity());
System.out.println("Roles: " + volunteer.getCertifiedForRoles());
// Output might be:
// City: Banglore
// Roles: [Oxygen, Ventilators]
```

##### `void certify(Volunteer personToCertify, Volunteer certifiedBy)`

Creates a digital signature certifying one volunteer by another, establishing a trust relationship.

**Parameters:**
- `personToCertify` - The volunteer being certified
- `certifiedBy` - The volunteer providing certification (must already have a wallet)

**Effects:**
- Generates RSA signature using certifier's private key
- Sets signature and public key on the certified volunteer
- Adds certifier to the trust authority chain
- Propagates entire trust chain from certifier to certified

**Example:**
```java
// Create root authority
Volunteer imaOfficer = PersonUtils.volunteer(
    "Dr. Smith",
    "IMA Certified Medical Officer",
    "https://ima.gov.in/officers/smith/key"
);

// Create volunteer to be certified
Volunteer volunteer = PersonUtils.volunteer(
    "John Doe",
    "Community Volunteer",
    "https://community.org/john/key"
);

// Certify the volunteer
PersonUtils.certify(volunteer, imaOfficer);

// Now volunteer has:
// - Signature from imaOfficer
// - imaOfficer's public key
// - imaOfficer in trust authorities list
```

##### `boolean validateVolunteerClaim(Volunteer volunteerToValidated)`

Validates a volunteer's certification by verifying the digital signature.

**Parameters:**
- `volunteerToValidated` - The volunteer whose certification needs validation

**Returns:** 
- `true` if signature is valid and volunteer information hasn't been tampered with
- `false` if signature is invalid or data has been modified

**Example:**
```java
Volunteer certifier = PersonUtils.volunteer("Authority", "ID1", "url1");
Volunteer volunteer = PersonUtils.volunteer("John", "ID2", "url2");

// Certify volunteer
PersonUtils.certify(volunteer, certifier);

// Validate certification
boolean isValid = PersonUtils.validateVolunteerClaim(volunteer);
System.out.println("Valid: " + isValid); // Output: Valid: true

// Tamper with data
volunteer.setName("Fake Name");

// Validation will fail
isValid = PersonUtils.validateVolunteerClaim(volunteer);
System.out.println("Valid: " + isValid); // Output: Valid: false
```

#### Internal Configuration

The class uses predefined lists for random assignment:

**Roles:** 
- Oxygen
- Medicine
- Medical Equipments
- Ventilators
- Ambulance
- Concentrators

**Cities:**
- Delhi
- Noida
- Banglore
- Faridabad
- Ghaziyabad
- Mumbai

---

### WalletGenerator Interface

**Package**: `org.help.wallet`

Interface defining the contract for wallet generation implementations.

#### Interface Definition
```java
public interface WalletGenerator {
  Wallet generate() throws NoSuchAlgorithmException;
}
```

#### Methods

##### `Wallet generate() throws NoSuchAlgorithmException`

Generates a new cryptographic wallet with public/private key pair.

**Returns:** A new Wallet instance

**Throws:** `NoSuchAlgorithmException` if the cryptographic algorithm is not available

**Implementations:**
- `RsaWalletGenerator` - Uses RSA 2048-bit keys

**Example Implementation:**
```java
public class CustomWalletGenerator implements WalletGenerator {
    @Override
    public Wallet generate() throws NoSuchAlgorithmException {
        // Custom wallet generation logic
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(4096); // Higher security
        KeyPair pair = generator.generateKeyPair();
        
        // Encode and create wallet
        return new Wallet(
            Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()),
            Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded())
        );
    }
}
```

---

### RsaWalletGenerator

**Package**: `org.help.wallet`

**Implements**: `WalletGenerator`

Concrete implementation of wallet generation using RSA 2048-bit encryption.

#### Class Definition
```java
public class RsaWalletGenerator implements WalletGenerator {
  private Base64.Encoder encoder = Base64.getEncoder();
  
  public Wallet generate() { ... }
  private String encodeKey(Key key) { ... }
}
```

#### Methods

##### `Wallet generate()`

Generates a new wallet with 2048-bit RSA key pair.

**Returns:** Wallet object containing Base64-encoded public and private keys

**Throws:** `RuntimeException` wrapping `NoSuchAlgorithmException` if RSA is not available

**Algorithm Details:**
- **Algorithm:** RSA
- **Key Size:** 2048 bits
- **Encoding:** Base64

**Example:**
```java
RsaWalletGenerator generator = new RsaWalletGenerator();

// Generate wallet
Wallet wallet = generator.generate();

// Use the wallet
System.out.println("Public Key: " + wallet.getPublicKey());
System.out.println("Private Key Length: " + wallet.getPrivateKey().length());

// Generate multiple wallets
List<Wallet> wallets = new ArrayList<>();
for (int i = 0; i < 10; i++) {
    wallets.add(generator.generate());
}
```

##### `private String encodeKey(Key key)`

Encodes a cryptographic key to Base64 string format.

**Parameters:**
- `key` - Java Key object (PublicKey or PrivateKey)

**Returns:** Base64-encoded string representation of the key

---

### RSASignature

**Package**: `org.help.wallet`

Utility class for creating and validating RSA digital signatures using SHA256withRSA algorithm.

#### Class Definition
```java
public class RSASignature {
  private Base64.Encoder encoder = Base64.getEncoder();
  private Base64.Decoder decoder = Base64.getDecoder();
  
  public String generate(byte[] data, Wallet wallet) { ... }
  public boolean validate(String signature, String publicKey, byte[] data) { ... }
}
```

#### Methods

##### `String generate(byte[] data, Wallet wallet)`

Generates a digital signature for the provided data using the wallet's private key.

**Parameters:**
- `data` - Byte array of data to be signed
- `wallet` - Wallet containing the private key for signing

**Returns:** Base64-encoded RSA signature string

**Throws:** `RuntimeException` wrapping any signature generation exceptions

**Algorithm:** SHA256withRSA

**Example:**
```java
RSASignature rsaSig = new RSASignature();
RsaWalletGenerator walletGen = new RsaWalletGenerator();
Wallet wallet = walletGen.generate();

// Sign some data
String message = "This is an important document";
String signature = rsaSig.generate(message.getBytes(), wallet);

System.out.println("Signature: " + signature);

// Signature can now be shared along with the data
// Others can verify using the public key
```

##### `boolean validate(String signature, String publicKey, byte[] data)`

Validates a digital signature against the data and public key.

**Parameters:**
- `signature` - Base64-encoded signature string
- `publicKey` - Base64-encoded public key string
- `data` - Original byte array that was signed

**Returns:** 
- `true` if signature is valid
- `false` if signature is invalid or data was tampered with

**Throws:** `RuntimeException` wrapping any validation exceptions

**Example:**
```java
RSASignature rsaSig = new RSASignature();
Wallet wallet = new RsaWalletGenerator().generate();

String data = "Important contract terms";
String signature = rsaSig.generate(data.getBytes(), wallet);

// Validate with correct data and public key
boolean isValid = rsaSig.validate(
    signature,
    wallet.getPublicKey(),
    data.getBytes()
);
System.out.println("Valid: " + isValid); // Output: Valid: true

// Validate with tampered data
String tamperedData = "Modified contract terms";
isValid = rsaSig.validate(
    signature,
    wallet.getPublicKey(),
    tamperedData.getBytes()
);
System.out.println("Valid: " + isValid); // Output: Valid: false
```

##### `private PrivateKey privateKey(byte[] data)`

Converts byte array to PrivateKey object using PKCS8 encoding.

**Parameters:**
- `data` - Byte array of the private key

**Returns:** PrivateKey object

**Throws:** 
- `InvalidKeySpecException`
- `NoSuchAlgorithmException`

##### `private PublicKey publicKey(byte[] data)`

Converts byte array to PublicKey object using X509 encoding.

**Parameters:**
- `data` - Byte array of the public key

**Returns:** PublicKey object

**Throws:**
- `NoSuchAlgorithmException`
- `InvalidKeySpecException`

---

### CertificateUtil

**Package**: (default package)

Utility class for loading X.509 certificates and private keys from Java Keystore (JKS) files.

#### Methods

##### `static CertificateDetails getCertificateDetails(String jksPath, String jksPassword)`

Loads certificate and private key from a JKS file.

**Parameters:**
- `jksPath` - File path to the Java Keystore (.jks) file
- `jksPassword` - Password to access the keystore

**Returns:** 
- `CertificateDetails` object containing private key and X509 certificate
- `null` if no private key entry is found or an error occurs

**Process:**
1. Loads keystore from specified path
2. Iterates through all aliases
3. Finds first alias containing a private key
4. Extracts private key and certificate chain
5. Returns first certificate in chain with its private key

**Example:**
```java
// Load certificate from keystore
CertificateDetails certDetails = CertificateUtil.getCertificateDetails(
    "/path/to/keystore.jks",
    "keystorePassword123"
);

if (certDetails != null) {
    PrivateKey privateKey = certDetails.getPrivateKey();
    X509Certificate certificate = certDetails.getX509Certificate();
    
    System.out.println("Subject: " + certificate.getSubjectDN());
    System.out.println("Issuer: " + certificate.getIssuerDN());
    System.out.println("Valid from: " + certificate.getNotBefore());
    System.out.println("Valid until: " + certificate.getNotAfter());
    
    // Use private key for signing operations
    // Use certificate for verification
}
```

**Supported Keystore Type:** JKS (Java KeyStore)

**Error Handling:** 
- Prints stack trace for various exceptions
- Returns null on any error
- Handles: KeyStoreException, NoSuchAlgorithmException, CertificateException, FileNotFoundException, IOException, UnrecoverableEntryException

---

### CertificateDetails

**Package**: (default package)

Container class for holding a private key and its associated X.509 certificate.

#### Class Definition
```java
public class CertificateDetails {
  private PrivateKey privateKey;
  private X509Certificate x509Certificate;
}
```

#### Properties

| Property | Type | Description |
|----------|------|-------------|
| `privateKey` | PrivateKey | Java PrivateKey object for signing operations |
| `x509Certificate` | X509Certificate | X.509 certificate containing public key and metadata |

#### Methods

- `PrivateKey getPrivateKey()` - Returns the private key
- `void setPrivateKey(PrivateKey privateKey)` - Sets the private key
- `X509Certificate getX509Certificate()` - Returns the X.509 certificate
- `void setX509Certificate(X509Certificate x509Certificate)` - Sets the certificate

#### Example Usage

```java
CertificateDetails details = new CertificateDetails();

// Set values
details.setPrivateKey(privateKey);
details.setX509Certificate(certificate);

// Access values
PrivateKey pk = details.getPrivateKey();
X509Certificate cert = details.getX509Certificate();

// Get certificate information
String subject = cert.getSubjectDN().toString();
String issuer = cert.getIssuerDN().toString();
Date validFrom = cert.getNotBefore();
Date validUntil = cert.getNotAfter();
PublicKey publicKey = cert.getPublicKey();
```

---

## Quick Start Guide

### Basic Workflow

#### 1. Create a Root Authority

```java
import org.help.wallet.*;

// Create root authority (e.g., government official or trusted organization)
Volunteer rootAuthority = PersonUtils.volunteer(
    "Dr. Rajesh Kumar",
    "Chief Medical Officer, Indian Medical Association, Delhi",
    "https://ima.gov.in/officers/rajesh-kumar/publickey"
);
```

#### 2. Create and Certify a Secondary Authority

```java
// Create NGO founder
Volunteer ngoFounder = PersonUtils.volunteer(
    "Priya Sharma",
    "Founder, HelpIndia NGO, Delhi",
    "https://helpindia.org/founder/publickey"
);

// Root authority certifies NGO founder
PersonUtils.certify(ngoFounder, rootAuthority);
```

#### 3. Create and Certify Volunteers

```java
// Create volunteers
Volunteer volunteer1 = PersonUtils.volunteer(
    "Amit Singh",
    "Volunteer, HelpIndia NGO",
    "https://helpindia.org/volunteers/amit/publickey"
);

Volunteer volunteer2 = PersonUtils.volunteer(
    "Neha Gupta",
    "Volunteer, HelpIndia NGO",
    "https://helpindia.org/volunteers/neha/publickey"
);

// NGO founder certifies volunteers
PersonUtils.certify(volunteer1, ngoFounder);
PersonUtils.certify(volunteer2, ngoFounder);
```

#### 4. Validate Volunteers

```java
// Anyone can validate volunteer credentials
boolean isVolunteer1Valid = PersonUtils.validateVolunteerClaim(volunteer1);
boolean isVolunteer2Valid = PersonUtils.validateVolunteerClaim(volunteer2);

System.out.println("Volunteer 1 Valid: " + isVolunteer1Valid);
System.out.println("Volunteer 2 Valid: " + isVolunteer2Valid);

// Check trust chain
System.out.println("Trust Authorities: " + volunteer1.getTrustAuthorities());
```

#### 5. Serialize to JSON

```java
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

// Serialize volunteer (private key automatically excluded)
String json = mapper.writeValueAsString(volunteer1);
System.out.println(json);

// Share JSON with anyone who needs to verify
```

---

## Usage Examples

### Example 1: Complete Certification Chain

```java
public class CertificationChainExample {
    public static void main(String[] args) throws Exception {
        // Level 1: Root Authority
        Volunteer imaOfficer = PersonUtils.volunteer(
            "Dr. Sanjay Mehta",
            "IMA Certified Medical Officer, All India Institute",
            "https://aiims.edu/officers/sanjay-mehta/key"
        );
        
        // Level 2: Organization Leader
        Volunteer ngoDirector = PersonUtils.volunteer(
            "Kavita Reddy",
            "Director, HealthCare NGO Mumbai",
            "https://healthcarengo.org/director/key"
        );
        PersonUtils.certify(ngoDirector, imaOfficer);
        
        // Level 3: Team Leader
        Volunteer teamLead = PersonUtils.volunteer(
            "Rahul Verma",
            "Team Lead, HealthCare NGO Mumbai",
            "https://healthcarengo.org/team/rahul/key"
        );
        PersonUtils.certify(teamLead, ngoDirector);
        
        // Level 4: Field Volunteers
        Volunteer fieldVolunteer = PersonUtils.volunteer(
            "Anjali Patel",
            "Field Volunteer, HealthCare NGO Mumbai",
            "https://healthcarengo.org/volunteers/anjali/key"
        );
        PersonUtils.certify(fieldVolunteer, teamLead);
        
        // Display trust chain
        System.out.println("Field Volunteer: " + fieldVolunteer.getName());
        System.out.println("Trust Chain Length: " + fieldVolunteer.getTrustAuthorities().size());
        System.out.println("\nTrust Chain:");
        for (SignatureAuthority auth : fieldVolunteer.getTrustAuthorities()) {
            System.out.println("  - " + auth.getIdentity());
            System.out.println("    Validation URL: " + auth.getValidationUrl());
        }
        
        // Validate
        boolean isValid = PersonUtils.validateVolunteerClaim(fieldVolunteer);
        System.out.println("\nValidation Result: " + isValid);
    }
}
```

### Example 2: Detecting Tampered Data

```java
public class TamperDetectionExample {
    public static void main(String[] args) {
        // Create and certify volunteer
        Volunteer certifier = PersonUtils.volunteer(
            "Authority",
            "Trusted Certifier",
            "https://trusted.org/key"
        );
        
        Volunteer volunteer = PersonUtils.volunteer(
            "John Doe",
            "Volunteer",
            "https://volunteer.org/john/key"
        );
        
        PersonUtils.certify(volunteer, certifier);
        
        // Initial validation
        System.out.println("Initial validation: " + 
            PersonUtils.validateVolunteerClaim(volunteer));
        
        // Tamper with name
        String originalName = volunteer.getName();
        volunteer.setName("Jane Doe");
        System.out.println("After name change: " + 
            PersonUtils.validateVolunteerClaim(volunteer));
        
        // Restore and tamper with roles
        volunteer.setName(originalName);
        volunteer.getCertifiedForRoles().add("FakeRole");
        System.out.println("After role modification: " + 
            PersonUtils.validateVolunteerClaim(volunteer));
        
        // Restore roles and tamper with city
        volunteer.getCertifiedForRoles().remove("FakeRole");
        volunteer.setCity("FakeCity");
        System.out.println("After city change: " + 
            PersonUtils.validateVolunteerClaim(volunteer));
    }
}
```

### Example 3: Creating Custom Signed Data

```java
public class CustomSignatureExample {
    public static void main(String[] args) {
        RSASignature rsaSig = new RSASignature();
        RsaWalletGenerator walletGen = new RsaWalletGenerator();
        
        // Create signer wallet
        Wallet signerWallet = walletGen.generate();
        
        // Data to sign
        String[] documents = {
            "Medical certification for oxygen supply",
            "Authorization for ambulance service",
            "Verified volunteer for medicine distribution"
        };
        
        // Sign all documents
        List<SignedData> signedDocuments = new ArrayList<>();
        for (String doc : documents) {
            String signature = rsaSig.generate(doc.getBytes(), signerWallet);
            signedDocuments.add(new SignedData(doc, signature));
        }
        
        // Later: Verify all documents
        System.out.println("Verification Results:");
        for (SignedData signedDoc : signedDocuments) {
            boolean isValid = rsaSig.validate(
                signedDoc.getSignature(),
                signerWallet.getPublicKey(),
                signedDoc.getData().getBytes()
            );
            System.out.println(signedDoc.getData() + ": " + 
                (isValid ? "VALID" : "INVALID"));
        }
    }
}
```

### Example 4: Batch Volunteer Creation

```java
public class BatchVolunteerCreation {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
        
        // Create certifying authority
        Volunteer authority = PersonUtils.volunteer(
            "Head Coordinator",
            "State Emergency Response Team",
            "https://emergency.gov.in/coordinator/key"
        );
        
        // Volunteer data
        String[][] volunteerData = {
            {"Alice Johnson", "Medical Team", "https://org.com/alice"},
            {"Bob Smith", "Logistics Team", "https://org.com/bob"},
            {"Charlie Brown", "Communication Team", "https://org.com/charlie"},
            {"Diana Prince", "Field Operations", "https://org.com/diana"}
        };
        
        // Create and certify all volunteers
        List<Volunteer> volunteers = new ArrayList<>();
        for (String[] data : volunteerData) {
            Volunteer vol = PersonUtils.volunteer(data[0], data[1], data[2]);
            PersonUtils.certify(vol, authority);
            volunteers.add(vol);
        }
        
        // Export to JSON
        String json = mapper.writeValueAsString(volunteers);
        System.out.println("Certified Volunteers:");
        System.out.println(json);
        
        // Validate all
        System.out.println("\nValidation Results:");
        for (Volunteer vol : volunteers) {
            boolean valid = PersonUtils.validateVolunteerClaim(vol);
            System.out.println(vol.getName() + ": " + 
                (valid ? "✓ VERIFIED" : "✗ FAILED"));
        }
    }
}
```

### Example 5: Loading Certificates from Keystore

```java
public class KeystoreExample {
    public static void main(String[] args) {
        // Load certificate from JKS file
        CertificateDetails certDetails = CertificateUtil.getCertificateDetails(
            "/path/to/your/keystore.jks",
            "yourKeystorePassword"
        );
        
        if (certDetails != null) {
            X509Certificate cert = certDetails.getX509Certificate();
            PrivateKey privateKey = certDetails.getPrivateKey();
            
            // Display certificate information
            System.out.println("Certificate Details:");
            System.out.println("Subject: " + cert.getSubjectDN());
            System.out.println("Issuer: " + cert.getIssuerDN());
            System.out.println("Serial Number: " + cert.getSerialNumber());
            System.out.println("Valid From: " + cert.getNotBefore());
            System.out.println("Valid Until: " + cert.getNotAfter());
            
            // Use with RSA signature
            RSASignature rsaSig = new RSASignature();
            
            // Note: You'd need to create a wallet adapter for this
            // This is just to show the concept
            String dataToSign = "Important document";
            
            // The certificate's public key can be used for verification
            PublicKey publicKey = cert.getPublicKey();
            System.out.println("\nPublic Key Algorithm: " + 
                publicKey.getAlgorithm());
        } else {
            System.out.println("Failed to load certificate");
        }
    }
}
```

### Example 6: Real-world COVID Relief Scenario

```java
public class CovidReliefScenario {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
        
        // 1. Create IMA certified official
        Volunteer imaOfficial = PersonUtils.volunteer(
            "Dr. Rajesh Kumar",
            "IMA Certified Medical Officer, Delhi",
            "https://ima.gov.in/officers/rajesh/key"
        );
        System.out.println("✓ Created IMA Official: " + imaOfficial.getName());
        
        // 2. NGO founder gets certified by IMA
        Volunteer ngoFounder = PersonUtils.volunteer(
            "Priya Sharma",
            "Founder, COVID Relief NGO Delhi",
            "https://covidrelief.org/founder/key"
        );
        PersonUtils.certify(ngoFounder, imaOfficial);
        System.out.println("✓ NGO Founder certified by IMA");
        
        // 3. Create volunteers for different roles
        Volunteer oxygenSupplier = PersonUtils.volunteer(
            "Amit Singh",
            "Oxygen Supplier Volunteer",
            "https://covidrelief.org/volunteers/amit/key"
        );
        
        Volunteer medicineDistributor = PersonUtils.volunteer(
            "Neha Gupta",
            "Medicine Distribution Volunteer",
            "https://covidrelief.org/volunteers/neha/key"
        );
        
        Volunteer ambulanceDriver = PersonUtils.volunteer(
            "Suresh Patel",
            "Ambulance Service Volunteer",
            "https://covidrelief.org/volunteers/suresh/key"
        );
        
        // 4. NGO founder certifies all volunteers
        PersonUtils.certify(oxygenSupplier, ngoFounder);
        PersonUtils.certify(medicineDistributor, ngoFounder);
        PersonUtils.certify(ambulanceDriver, ngoFounder);
        System.out.println("✓ All volunteers certified");
        
        // 5. Display volunteer information
        System.out.println("\n=== VERIFIED VOLUNTEERS ===\n");
        
        List<Volunteer> allVolunteers = Arrays.asList(
            oxygenSupplier, medicineDistributor, ambulanceDriver
        );
        
        for (Volunteer vol : allVolunteers) {
            System.out.println("Name: " + vol.getName());
            System.out.println("Identifier: " + vol.getIdentifier());
            System.out.println("City: " + vol.getCity());
            System.out.println("Certified For: " + vol.getCertifiedForRoles());
            System.out.println("Validation URL: " + vol.getValidationUrl());
            System.out.println("Trust Chain Length: " + 
                vol.getTrustAuthorities().size());
            
            // Validate
            boolean valid = PersonUtils.validateVolunteerClaim(vol);
            System.out.println("Status: " + 
                (valid ? "✓ VERIFIED" : "✗ NOT VERIFIED"));
            System.out.println("---");
        }
        
        // 6. Simulate a person verifying volunteer
        System.out.println("\n=== PERSON SEEKING HELP ===");
        Person personInNeed = new Person(
            "Rohan Malhotra",
            "Looking for oxygen cylinder"
        );
        System.out.println(personInNeed.getName() + 
            " wants to verify volunteer: " + oxygenSupplier.getName());
        
        boolean canTrust = PersonUtils.validateVolunteerClaim(oxygenSupplier);
        System.out.println("Verification Result: " + 
            (canTrust ? "✓ TRUSTED - Safe to proceed" : 
                       "✗ UNTRUSTED - Do not proceed"));
        
        // 7. Show what happens with fake volunteer
        System.out.println("\n=== FAKE VOLUNTEER DETECTION ===");
        Volunteer fakeVolunteer = PersonUtils.volunteer(
            "Fake Helper",
            "Unauthorized Person",
            "https://suspicious-site.com/key"
        );
        // Note: Not certified by anyone
        
        boolean isFakeValid = PersonUtils.validateVolunteerClaim(fakeVolunteer);
        System.out.println("Fake Volunteer Validation: " + 
            (isFakeValid ? "VALID" : "✗ INVALID - No valid signature"));
        
        // 8. Export verified volunteer data
        System.out.println("\n=== EXPORTABLE VOLUNTEER DATA ===");
        String exportJson = mapper.writeValueAsString(oxygenSupplier);
        System.out.println(exportJson);
    }
}
```

---

## Security Considerations

### Best Practices

1. **Private Key Protection**
   - Never expose or transmit private keys
   - The `@JsonIgnore` annotation on `Wallet.privateKey` helps prevent accidental exposure
   - Store private keys securely in encrypted storage or hardware security modules

2. **Key Size**
   - System uses 2048-bit RSA keys
   - For higher security requirements, consider extending `WalletGenerator` to support 4096-bit keys

3. **Signature Validation**
   - Always validate volunteer signatures before trusting credentials
   - Check the entire trust chain when available
   - Verify validation URLs point to legitimate domains

4. **Data Integrity**
   - Any modification to volunteer data after signing will cause validation to fail
   - This includes name, identifier, roles, city, and validation URL
   - The `validatedInfo()` method defines what data is covered by the signature

5. **Trust Chain**
   - Longer trust chains provide more verification layers
   - Root authorities should be well-known, trusted entities
   - Consider implementing maximum chain length limits

6. **URL Verification**
   - Validation URLs should use HTTPS
   - Verify domain ownership before trusting a volunteer
   - Implement URL allowlists for known trusted domains

### Common Security Pitfalls

❌ **Don't:**
- Share private keys via email, messaging, or public channels
- Skip signature validation to save processing time
- Trust volunteers without checking their trust chain
- Serialize private keys to logs or databases
- Use validation URLs from unknown or unverified domains

✅ **Do:**
- Always call `PersonUtils.validateVolunteerClaim()` before trusting credentials
- Verify the trust chain contains known authorities
- Use HTTPS for all validation URLs
- Implement proper key storage mechanisms
- Regularly rotate keys for high-security applications
- Log validation attempts for audit trails

### Cryptographic Details

**Algorithm:** RSA with SHA-256

**Key Specifications:**
- **Algorithm:** RSA
- **Key Size:** 2048 bits
- **Public Key Format:** X.509 (X509EncodedKeySpec)
- **Private Key Format:** PKCS#8 (PKCS8EncodedKeySpec)
- **Signature Algorithm:** SHA256withRSA
- **Encoding:** Base64

**Buffer Size:** 2048 bytes for streaming signature operations

---

## Testing

### Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests RsaWalletGeneratorTest

# Run with verbose output
./gradlew test --info
```

### Test Coverage

The project includes tests for:
- Wallet generation
- Signature validation
- Certificate loading

See `src/test/java/org/help/wallet/` for test implementations.

---

## Dependencies

### Required Libraries

```gradle
dependencies {
    // Lombok for reducing boilerplate code
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    
    // Jackson for JSON serialization
    implementation 'com.fasterxml.jackson.core:jackson-databind'
    
    // Java Faker for generating test data
    implementation 'com.github.javafaker:javafaker'
    
    // JUnit for testing
    testImplementation 'junit:junit'
}
```

### Java Version

- **Minimum:** Java 8
- **Recommended:** Java 11 or higher

---

## Troubleshooting

### Common Issues

#### Issue: NoSuchAlgorithmException

**Cause:** RSA algorithm not available in Java runtime

**Solution:** Ensure you're using a standard JDK/JRE with full cryptographic support

#### Issue: Signature validation always returns false

**Causes:**
1. Data was modified after signing
2. Wrong public key used for validation
3. Signature encoding issues

**Solution:**
```java
// Ensure data hasn't been modified
String originalInfo = volunteer.validatedInfo();

// Verify correct public key is used
System.out.println("Signature Key: " + volunteer.getSignatureKey());
System.out.println("Certifier Public Key: " + certifier.getWallet().getPublicKey());

// These should match
```

#### Issue: Private key exposed in JSON

**Cause:** Using a JSON library that doesn't respect `@JsonIgnore`

**Solution:** Ensure Jackson is properly configured:
```java
ObjectMapper mapper = new ObjectMapper();
// Jackson automatically respects @JsonIgnore
String json = mapper.writeValueAsString(wallet);
```

#### Issue: Certificate loading fails

**Causes:**
1. Incorrect keystore path
2. Wrong password
3. No private key entries in keystore

**Solution:**
```java
// Verify file exists
File jksFile = new File("/path/to/keystore.jks");
System.out.println("Exists: " + jksFile.exists());

// Try with correct password
CertificateDetails details = CertificateUtil.getCertificateDetails(
    jksFile.getAbsolutePath(),
    "correctPassword"
);
```

---

## API Reference Summary

### Core Classes

| Class | Purpose | Key Methods |
|-------|---------|-------------|
| `Person` | Basic identity | getters/setters for name, identifier |
| `Volunteer` | Certified volunteer | `addAuthority()`, `validatedInfo()` |
| `Wallet` | Cryptographic keys | getters/setters for public/private keys |
| `SignatureAuthority` | Trust chain entry | getters/setters for identity, URL, key |
| `SignedData` | Data + signature | getters/setters for data, signature |

### Utility Classes

| Class | Purpose | Key Methods |
|-------|---------|-------------|
| `PersonUtils` | Volunteer operations | `volunteer()`, `certify()`, `validateVolunteerClaim()` |
| `RsaWalletGenerator` | Wallet creation | `generate()` |
| `RSASignature` | Signing/verification | `generate()`, `validate()` |
| `CertificateUtil` | JKS loading | `getCertificateDetails()` |

---

## License and Support

For questions, issues, or contributions, please refer to the project repository.

**Note:** This system is a proof-of-concept for decentralized volunteer verification. In production environments, additional security measures, key management systems, and infrastructure would be required.
