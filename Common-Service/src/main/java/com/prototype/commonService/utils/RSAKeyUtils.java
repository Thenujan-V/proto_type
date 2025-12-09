package com.prototype.commonService.utils;

import com.prototype.commonService.dto.UserKeyData;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

public class RSAKeyUtils {
    private static final String KEY_ALGORITHM = "RSA";
    private static final String KEY_STORE_TYPE = "PKCS12";
    private static final int KEY_SIZE = 2048;

    /**
     * Generates a new RSA key pair for the given user alias, creates a self-signed
     * X.509 certificate, and stores the private key inside a PKCS#12 keystore.
     *
     * @param alias           the alias (username) used to store the key inside the keystore
     * @param keyStorePath    the file path where the .p12 keystore will be saved
     * @param password        the password used to protect the private key and keystore
     * @return                a UserKeyData object containing alias, Base64 public key, and keystore file path
     * @throws Exception      if key generation, certificate creation, or keystore operations fail
     */
    public static UserKeyData generateUserKeys(String alias, String keyStorePath, String password) throws Exception {
        KeyPair keyPair = generateKeypair();
        X509Certificate certificate = generateSelfSignedCert(keyPair, alias);

        //Initialize PKCS12 Keystore And Set Private Key
        KeyStore keyStore = KeyStore.getInstance(KEY_STORE_TYPE);
        keyStore.load(null, null);
        keyStore.setKeyEntry(alias, keyPair.getPrivate(), password.toCharArray(), new Certificate[]{certificate});

        // Save the keystore into files
        try (FileOutputStream fos = new FileOutputStream(keyStorePath)) {
            keyStore.store(fos, password.toCharArray());
        }
//        log.info("User key generated for user {}", alias);
        //Encode public key for store in DB
        String publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        return new UserKeyData(alias, publicKeyBase64, keyStorePath);
    }

    /**
     * Generates a new RSA key pair */
    public static KeyPair generateKeypair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        keyPairGenerator.initialize(KEY_SIZE);
        return keyPairGenerator.generateKeyPair();
    }

    /**
     * Generates a self-signed X.509 certificate for the provided RSA key pair.
     *
     *
     * @param keyPair the RSA key pair to bind public key with the certificate
     * @param userId  the subject name (CN) for the certificate (username)
     * @return a self-signed X509Certificate valid for 1 year
     * @throws Exception if the certificate generation fails
     * */
    public static X509Certificate generateSelfSignedCert(KeyPair keyPair, String userId) throws Exception {
        long now = System.currentTimeMillis();
        Date startDate = new Date(now);
        Date endDate = new Date(now + 365L * 24 * 60 * 60 * 1000); // valid 1 year

        X500Name dnName = new X500Name("CN=" + userId);
        BigInteger certSerialNumber = BigInteger.valueOf(now);

        X509v3CertificateBuilder certBuilder =new JcaX509v3CertificateBuilder(
                dnName,
                certSerialNumber,
                startDate,
                endDate,
                dnName,
                keyPair.getPublic()
        );

        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").build(keyPair.getPrivate());
        return new JcaX509CertificateConverter()
                .setProvider(new BouncyCastleProvider())
                .getCertificate(certBuilder.build(contentSigner));
    }

    public static PublicKey convertBase64ToPublicKey(String base64PublicKey) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(base64PublicKey);

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);

        return keyFactory.generatePublic(keySpec);
    }

    public static PrivateKey loadPrivateKey(String alias, String filepath, String password) throws Exception {
        KeyStore keyStore = KeyStore.getInstance(KEY_STORE_TYPE);
        try(FileInputStream fis = new FileInputStream(filepath)) {
            keyStore.load(fis, password.toCharArray());
        }catch (IOException e) {
//            log.error("Failed to load keystore file '{}': {}", filepath, e.getMessage());
            throw new RuntimeException("Unable to load keystore: " + filepath, e);
        }
        Key key = keyStore.getKey(alias, password.toCharArray());

        if(key == null){
//            log.error("No key found in keystore for alias '{}'", alias);
            throw new RuntimeException("Key not found for alias: " + alias);
        }
        if (key instanceof PrivateKey) {
            return (PrivateKey) key;
        }
        else {
//            log.error("Key {} is not a private key", alias);
            throw new RuntimeException("Private key not found for user " + alias);
        }
    }

}
