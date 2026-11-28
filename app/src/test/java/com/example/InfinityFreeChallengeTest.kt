package com.example

import com.example.data.remote.InfinityFreeChallengeInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class InfinityFreeChallengeTest {

    @Test
    fun solveChallenge_decryptsInfinityFreeAesPayload() {
        val keyHex = "00112233445566778899aabbccddeeff"
        val ivHex = "ffeeddccbbaa99887766554433221100"
        val expectedPlainHex = "0123456789abcdef0123456789abcdef"

        val cipher = Cipher.getInstance("AES/CBC/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(hexToBytes(keyHex), "AES"),
            IvParameterSpec(hexToBytes(ivHex))
        )
        val cipherHex = cipher.doFinal(hexToBytes(expectedPlainHex))
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }

        val sampleHtml = """
            <html><body><script type="text/javascript" src="/aes.js"></script>
            <script>var a=toNumbers("$keyHex"),b=toNumbers("$ivHex"),c=toNumbers("$cipherHex");
            document.cookie="__test="+toHex(slowAES.decrypt(c,2,a,b))+"; max-age=21600; path=/";</script></body></html>
        """.trimIndent()

        val result = InfinityFreeChallengeInterceptor.solveChallenge(sampleHtml)
        assertEquals(expectedPlainHex, result)
    }

    @Test
    fun solveChallenge_returnsNullForRegularHtml() {
        assertNull(InfinityFreeChallengeInterceptor.solveChallenge("<html><body>Hello</body></html>"))
    }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i ->
            hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
}
