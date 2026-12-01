package com.mtrx.store.core

import android.util.Base64
import org.json.JSONObject
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

object SignatureVerifier {

    data class VerifiedEnvelope(
        val payloadJson: String,
        val issuedAt: Long,
        val expiresAt: Long
    )

    fun parsePublicKey(base64Spki: String): PublicKey {
        val keyBytes = Base64.decode(base64Spki, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(keyBytes)
        return KeyFactory.getInstance("EC").generatePublic(spec)
    }

    fun verifySignature(payload: String, signatureBase64: String, publicKeyBase64: String): Boolean {
        return try {
            if (signatureBase64.isBlank()) return false
            val sigBytes = Base64.decode(signatureBase64, Base64.DEFAULT)
            val sig = Signature.getInstance("SHA256withECDSA")
            sig.initVerify(parsePublicKey(publicKeyBase64))
            sig.update(payload.toByteArray(Charsets.UTF_8))
            sig.verify(sigBytes)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Verifies an envelope {"payload": "...", "signature": "..."}:
     * 1. ECDSA P-256 signature check
     * 2. Expiration check (nowEpochSec <= expiresAt)
     * 3. Rollback protection (issuedAt >= lastAcceptedIssuedAt)
     */
    fun verifyEnvelope(
        envelopeJson: String,
        publicKeyBase64: String,
        lastAcceptedIssuedAt: Long = 0L,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): Result<VerifiedEnvelope> {
        return try {
            val env = JSONObject(envelopeJson)
            val payload = env.optString("payload", "")
            val signature = env.optString("signature", "")
            if (payload.isEmpty() || signature.isEmpty()) {
                return Result.failure(SecurityException("Missing payload or signature"))
            }
            if (!verifySignature(payload, signature, publicKeyBase64)) {
                return Result.failure(SecurityException("Invalid ECDSA signature"))
            }
            val payloadObj = JSONObject(payload)
            val issuedAt = payloadObj.optLong("issuedAt", 0L)
            val expiresAt = payloadObj.optLong("expiresAt", Long.MAX_VALUE)
            if (nowEpochSec > expiresAt) {
                return Result.failure(SecurityException("Envelope expired"))
            }
            if (issuedAt < lastAcceptedIssuedAt) {
                return Result.failure(SecurityException("Rollback detected: issuedAt=$issuedAt < $lastAcceptedIssuedAt"))
            }
            Result.success(VerifiedEnvelope(payload, issuedAt, expiresAt))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
