package org.example.patriota.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordService {
    private static final String PREFIX="pbkdf2-sha256$";
    private static final int ITERATIONS=210_000, BITS=256, SALT_BYTES=16;
    private static final SecureRandom RANDOM=new SecureRandom();
    private PasswordService() { }
    public static String encode(String raw) {
        if(raw==null||raw.isEmpty()) throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        byte[] salt=new byte[SALT_BYTES]; RANDOM.nextBytes(salt);
        byte[] key=derive(raw.toCharArray(),salt,ITERATIONS); Base64.Encoder enc=Base64.getUrlEncoder().withoutPadding();
        return PREFIX+ITERATIONS+"$"+enc.encodeToString(salt)+"$"+enc.encodeToString(key);
    }
    public static boolean verify(String raw,String stored) {
        if(raw==null||stored==null||stored.isEmpty()) return false;
        if(!isEncoded(stored)) return MessageDigest.isEqual(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8),stored.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        try { String[] parts=stored.split("\\$",-1); if(parts.length!=4||!"pbkdf2-sha256".equals(parts[0])) return false;
            int iterations=Integer.parseInt(parts[1]); if(iterations<10_000||iterations>2_000_000)return false;
            byte[] salt=Base64.getUrlDecoder().decode(parts[2]), expected=Base64.getUrlDecoder().decode(parts[3]);
            return MessageDigest.isEqual(expected,derive(raw.toCharArray(),salt,iterations));
        } catch(IllegalArgumentException e){return false;}
    }
    public static boolean isEncoded(String value){return value!=null&&value.startsWith(PREFIX);}
    private static byte[] derive(char[] password,byte[] salt,int iterations){PBEKeySpec spec=new PBEKeySpec(password,salt,iterations,BITS);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}catch(GeneralSecurityException e){throw new IllegalStateException("No se pudo procesar la contraseña.",e);}finally{spec.clearPassword();java.util.Arrays.fill(password,'\0');}}
}
