package com.example.visiosafe.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class EncryptedValue(
    val cipherText: String,
    val initializationVector: String
)

class SessionCipher {

    companion object {
        private const val KEY_ALIAS =
            "visiosafe_auth_session_key"

        private const val KEYSTORE_PROVIDER =
            "AndroidKeyStore"

        private const val TRANSFORMATION =
            "AES/GCM/NoPadding"

        private const val GCM_TAG_LENGTH_BITS = 128
    }

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(
            KEYSTORE_PROVIDER
        ).apply {
            load(null)
        }
    }

    fun encrypt(
        value: String
    ): EncryptedValue {
        val cipher = Cipher.getInstance(
            TRANSFORMATION
        )

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateSecretKey()
        )

        val encryptedBytes = cipher.doFinal(
            value.toByteArray(
                Charsets.UTF_8
            )
        )

        return EncryptedValue(
            cipherText = Base64.encodeToString(
                encryptedBytes,
                Base64.NO_WRAP
            ),
            initializationVector = Base64.encodeToString(
                cipher.iv,
                Base64.NO_WRAP
            )
        )
    }

    fun decrypt(
        encryptedValue: EncryptedValue
    ): String {
        val cipher = Cipher.getInstance(
            TRANSFORMATION
        )

        val iv = Base64.decode(
            encryptedValue.initializationVector,
            Base64.NO_WRAP
        )

        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(
                GCM_TAG_LENGTH_BITS,
                iv
            )
        )

        val encryptedBytes = Base64.decode(
            encryptedValue.cipherText,
            Base64.NO_WRAP
        )

        return String(
            cipher.doFinal(encryptedBytes),
            Charsets.UTF_8
        )
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val existingKey = keyStore.getKey(
            KEY_ALIAS,
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(
                KeyProperties.BLOCK_MODE_GCM
            )
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        keyGenerator.init(keySpec)

        return keyGenerator.generateKey()
    }
}