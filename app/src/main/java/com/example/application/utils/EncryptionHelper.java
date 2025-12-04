package com.example.application.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import com.google.crypto.tink.Aead;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.aead.AeadConfig;
import com.google.crypto.tink.aead.AeadKeyTemplates;
import com.google.crypto.tink.integration.android.AndroidKeysetManager;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

/**
 * Helper class para cifrado end-to-end de mensajes usando Google Tink
 * Tink es la librería oficial de Google para criptografía en Android
 */
public class EncryptionHelper {
    
    private static final String TAG = "EncryptionHelper";
    private static final String PREF_FILE_NAME = "tink_keyset_prefs";
    private static final String MASTER_KEY_URI = "android-keystore://tink_master_key";
    private static EncryptionHelper instance;
    
    private Aead aead;
    private boolean isInitialized = false;

    private EncryptionHelper() {
        // Constructor privado para Singleton
    }

    public static synchronized EncryptionHelper getInstance() {
        if (instance == null) {
            instance = new EncryptionHelper();
        }
        return instance;
    }

    /**
     * Inicializa Tink con una clave maestra almacenada en Android Keystore
     * Debe llamarse una vez al iniciar la aplicación
     */
    public void initialize(Context context) {
        if (isInitialized) {
            return;
        }

        try {
            // Registrar configuración AEAD de Tink
            AeadConfig.register();

            // Crear o cargar keyset desde SharedPreferences con protección de Android Keystore
            KeysetHandle keysetHandle = new AndroidKeysetManager.Builder()
                    .withSharedPref(context, "chat_keyset", PREF_FILE_NAME)
                    .withKeyTemplate(AeadKeyTemplates.AES256_GCM)
                    .withMasterKeyUri(MASTER_KEY_URI)
                    .build()
                    .getKeysetHandle();

            // Obtener primitiva AEAD (Authenticated Encryption with Associated Data)
            aead = keysetHandle.getPrimitive(Aead.class);
            isInitialized = true;
            
            Log.d(TAG, "EncryptionHelper inicializado correctamente");
            
        } catch (GeneralSecurityException | java.io.IOException e) {
            Log.e(TAG, "Error al inicializar cifrado", e);
            isInitialized = false;
        }
    }

    /**
     * Cifra un mensaje de texto usando AES-256-GCM
     * @param plainText Texto plano a cifrar
     * @param associatedData Datos asociados (como chatId) para autenticación
     * @return Texto cifrado en Base64, o null si falla
     */
    public String encrypt(String plainText, String associatedData) {
        if (!isInitialized || aead == null) {
            Log.e(TAG, "EncryptionHelper no está inicializado");
            return null;
        }

        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }

        try {
            byte[] plainTextBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] associatedDataBytes = associatedData != null ? 
                    associatedData.getBytes(StandardCharsets.UTF_8) : new byte[0];
            
            // Cifrar usando AEAD (incluye autenticación)
            byte[] cipherText = aead.encrypt(plainTextBytes, associatedDataBytes);
            
            // Convertir a Base64 para almacenar en Firestore
            return Base64.encodeToString(cipherText, Base64.NO_WRAP);
            
        } catch (GeneralSecurityException e) {
            Log.e(TAG, "Error al cifrar mensaje", e);
            return null;
        }
    }

    /**
     * Descifra un mensaje cifrado
     * @param cipherTextBase64 Texto cifrado en Base64
     * @param associatedData Datos asociados usados al cifrar
     * @return Texto plano descifrado, o null si falla
     */
    public String decrypt(String cipherTextBase64, String associatedData) {
        if (!isInitialized || aead == null) {
            Log.e(TAG, "EncryptionHelper no está inicializado");
            return null;
        }

        if (cipherTextBase64 == null || cipherTextBase64.isEmpty()) {
            return cipherTextBase64;
        }

        try {
            // Decodificar desde Base64
            byte[] cipherText = Base64.decode(cipherTextBase64, Base64.NO_WRAP);
            byte[] associatedDataBytes = associatedData != null ? 
                    associatedData.getBytes(StandardCharsets.UTF_8) : new byte[0];
            
            // Descifrar y verificar autenticación
            byte[] plainTextBytes = aead.decrypt(cipherText, associatedDataBytes);
            
            return new String(plainTextBytes, StandardCharsets.UTF_8);
            
        } catch (GeneralSecurityException e) {
            Log.e(TAG, "Error al descifrar mensaje", e);
            return "[Mensaje cifrado - error al descifrar]";
        }
    }

    /**
     * Verifica si el helper está correctamente inicializado
     */
    public boolean isInitialized() {
        return isInitialized;
    }
}
