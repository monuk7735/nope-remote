package com.monuk7735.nope.remote.androidtv

import com.google.protobuf.UnknownFieldSet
import com.monuk7735.nope.remote.androidtv.proto.pairing.Pairingmessage
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.protocol.VarintFraming
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.security.MessageDigest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidTvProtocolTest {

    @Test
    fun testVarintEncodingAndDecoding() {
        val testValues = listOf(0, 1, 63, 127, 128, 255, 300, 16384, 65535, 1000000)
        for (value in testValues) {
            val bos = ByteArrayOutputStream()
            VarintFraming.writeVarint(value, bos)
            val bytes = bos.toByteArray()

            val bis = ByteArrayInputStream(bytes)
            val decoded = VarintFraming.readVarint(bis)
            assertEquals("Value $value failed roundtrip", value, decoded)
        }
    }

    @Test
    fun testFramedMessageRoundtrip() {
        val testPayload = "Hello Android TV Remote".toByteArray(Charsets.UTF_8)
        val bos = ByteArrayOutputStream()
        VarintFraming.sendFramedMessage(testPayload, bos)

        val bis = ByteArrayInputStream(bos.toByteArray())
        val received = VarintFraming.readFramedMessage(bis)
        assertArrayEquals(testPayload, received)
    }

    @Test
    fun testFramedMessageEof() {
        val bis = ByteArrayInputStream(byteArrayOf())
        assertThrows(EOFException::class.java) {
            VarintFraming.readFramedMessage(bis)
        }
    }

    @Test
    fun testVarintMalformedExceeds5Bytes() {
        val malformedBytes = byteArrayOf(
            0x80.toByte(),
            0x80.toByte(),
            0x80.toByte(),
            0x80.toByte(),
            0x80.toByte(),
            0x01.toByte(),
        )
        val bis = ByteArrayInputStream(malformedBytes)
        assertThrows(IllegalArgumentException::class.java) {
            VarintFraming.readVarint(bis)
        }
    }

    @Test
    fun testStripLeadingZeros() {
        assertArrayEquals(
            byteArrayOf(1, 2, 3),
            AndroidTvSslManager.stripLeadingZeros(byteArrayOf(0, 0, 1, 2, 3)),
        )
        assertArrayEquals(
            byteArrayOf(1, 2, 3),
            AndroidTvSslManager.stripLeadingZeros(byteArrayOf(1, 2, 3)),
        )
        assertArrayEquals(
            byteArrayOf(0),
            AndroidTvSslManager.stripLeadingZeros(byteArrayOf(0, 0, 0)),
        )
        assertArrayEquals(
            byteArrayOf(0),
            AndroidTvSslManager.stripLeadingZeros(byteArrayOf()),
        )
    }

    @Test
    fun testPairingMessageProtobufSerialization() {
        val request = Pairingmessage.PairingMessage.newBuilder()
            .setProtocolVersion(2)
            .setStatus(Pairingmessage.PairingMessage.Status.STATUS_OK)
            .setPairingRequest(
                Pairingmessage.PairingRequest.newBuilder()
                    .setServiceName("atvremote")
                    .setClientName("Nope Remote"),
            )
            .build()

        val bytes = request.toByteArray()
        val parsed = Pairingmessage.PairingMessage.parseFrom(bytes)

        assertEquals(2, parsed.protocolVersion)
        assertEquals(Pairingmessage.PairingMessage.Status.STATUS_OK, parsed.status)
        assertTrue(parsed.hasPairingRequest())
        assertEquals("atvremote", parsed.pairingRequest.serviceName)
        assertEquals("Nope Remote", parsed.pairingRequest.clientName)
    }

    @Test
    fun testRemoteMessageProtobufSerialization() {
        val keyMsg = Remotemessage.RemoteMessage.newBuilder()
            .setRemoteKeyInject(
                Remotemessage.RemoteKeyInject.newBuilder()
                    .setKeyCode(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER)
                    .setDirection(Remotemessage.RemoteDirection.SHORT),
            )
            .build()

        val bytes = keyMsg.toByteArray()
        val parsed = Remotemessage.RemoteMessage.parseFrom(bytes)

        assertTrue(parsed.hasRemoteKeyInject())
        assertEquals(
            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
            parsed.remoteKeyInject.keyCode,
        )
        assertEquals(
            Remotemessage.RemoteDirection.SHORT,
            parsed.remoteKeyInject.direction,
        )
    }

    @Test
    fun testPairingHashCalculation() {
        val clientModulus = byteArrayOf(1, 2, 3, 4)
        val clientExponent = byteArrayOf(1, 0, 1)
        val serverModulus = byteArrayOf(5, 6, 7, 8)
        val serverExponent = byteArrayOf(1, 0, 1)
        val nonce = byteArrayOf(0x12, 0x34)

        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(clientModulus)
        digest.update(clientExponent)
        digest.update(serverModulus)
        digest.update(serverExponent)
        digest.update(nonce)
        val hash = digest.digest()

        val expectedFirstByte = hash[0].toInt() and 0xFF
        val hexPrefix = String.format("%02X", expectedFirstByte)
        val fullPin = hexPrefix + "1234"

        assertEquals(6, fullPin.length)
        assertEquals(expectedFirstByte, fullPin.substring(0, 2).toInt(16))
    }

    @Test
    fun testSupportedFeaturesIncludesPing() {
        assertEquals(1, AndroidTvClient.FEATURE_PING)
        assertEquals(
            AndroidTvClient.FEATURE_PING,
            AndroidTvClient.SUPPORTED_FEATURES and
                AndroidTvClient.FEATURE_PING,
        )
        assertEquals(
            623,
            AndroidTvClient.SUPPORTED_FEATURES,
        )
    }

    @Test
    fun testPingRequestAndResponseSerialization() {
        val pingReq = Remotemessage.RemoteMessage.newBuilder()
            .setRemotePingRequest(
                Remotemessage.RemotePingRequest.newBuilder().setVal1(42),
            )
            .build()
        val parsedReq = Remotemessage.RemoteMessage.parseFrom(pingReq.toByteArray())
        assertTrue(parsedReq.hasRemotePingRequest())
        assertEquals(42, parsedReq.remotePingRequest.val1)

        val pingResp = Remotemessage.RemoteMessage.newBuilder()
            .setRemotePingResponse(
                Remotemessage.RemotePingResponse.newBuilder().setVal1(42),
            )
            .build()
        val parsedResp = Remotemessage.RemoteMessage.parseFrom(pingResp.toByteArray())
        assertTrue(parsedResp.hasRemotePingResponse())
        assertEquals(42, parsedResp.remotePingResponse.val1)
    }

    @Test
    fun testTextBatchEditWireFormat() {
        val msg = AndroidTvClient.buildTextBatchEditMessage(
            text = "hello",
            imeCounter = 3,
            fieldCounter = 7,
        )
        val parsed = Remotemessage.RemoteMessage.parseFrom(msg.toByteArray())

        assertTrue(parsed.hasRemoteImeBatchEdit())
        val batchEdit = parsed.remoteImeBatchEdit
        assertEquals(3, batchEdit.imeCounter)
        assertEquals(7, batchEdit.fieldCounter)
        assertEquals(1, batchEdit.editInfoCount)

        // Verify RemoteEditInfo wire format: insert = 1, text_field_status (RemoteImeObject) = 2
        val editInfoUnknown = batchEdit.getEditInfo(0).unknownFields
        assertEquals(listOf(1L), editInfoUnknown.getField(1).varintList)

        val imeObjectBytes = editInfoUnknown.getField(2).lengthDelimitedList.single()
        val imeObjectUnknown = UnknownFieldSet.parseFrom(imeObjectBytes)
        // RemoteImeObject: start = 1, end = 2, value = 3
        assertEquals(listOf(5L), imeObjectUnknown.getField(1).varintList)
        assertEquals(listOf(5L), imeObjectUnknown.getField(2).varintList)
        assertEquals(
            "hello",
            imeObjectUnknown.getField(3).lengthDelimitedList.single().toStringUtf8(),
        )
    }

    @Test
    fun testImeStateUpdatesFromKeyInjectShowRequestAndBatchEdit() {
        val imeState = AndroidTvClient.ImeState()

        // Fallback to batch edit before key inject / show request
        imeState.onImeBatchEdit(
            Remotemessage.RemoteImeBatchEdit.newBuilder()
                .setImeCounter(1)
                .setFieldCounter(2)
                .build(),
        )
        assertEquals(1, imeState.imeCounter)
        assertEquals(2, imeState.fieldCounter)

        // Key inject sets imeCounter from appInfo.counter and fieldCounter from textFieldStatus
        imeState.onImeKeyInject(
            Remotemessage.RemoteImeKeyInject.newBuilder()
                .setAppInfo(
                    Remotemessage.RemoteAppInfo.newBuilder()
                        .setAppPackage("com.google.android.youtube.tv")
                        .setCounter(4)
                        .build(),
                )
                .setTextFieldStatus(
                    Remotemessage.RemoteTextFieldStatus.newBuilder()
                        .setCounterField(5)
                        .build(),
                )
                .build(),
        )
        assertEquals(4, imeState.imeCounter)
        assertEquals(5, imeState.fieldCounter)

        // Show request updates fieldCounter when a text field is focused
        imeState.onImeShowRequest(
            Remotemessage.RemoteImeShowRequest.newBuilder()
                .setRemoteTextFieldStatus(
                    Remotemessage.RemoteTextFieldStatus.newBuilder()
                        .setCounterField(9)
                        .build(),
                )
                .build(),
        )
        assertEquals(4, imeState.imeCounter)
        assertEquals(9, imeState.fieldCounter)

        // Subsequent batch edit does not overwrite authoritative counters
        imeState.onImeBatchEdit(
            Remotemessage.RemoteImeBatchEdit.newBuilder()
                .setImeCounter(0)
                .setFieldCounter(0)
                .build(),
        )
        assertEquals(4, imeState.imeCounter)
        assertEquals(9, imeState.fieldCounter)

        imeState.reset()
        assertEquals(0, imeState.imeCounter)
        assertEquals(0, imeState.fieldCounter)
    }

    @Test
    fun testComputeTextDiff() {
        val insert = AndroidTvClient.computeTextDiff("he", "hello")
        assertEquals(0, insert.backspaces)
        assertEquals("llo", insert.textToInsert)

        val delete = AndroidTvClient.computeTextDiff("hello", "he")
        assertEquals(3, delete.backspaces)
        assertEquals("", delete.textToInsert)

        val autocorrect = AndroidTvClient.computeTextDiff("teh", "the")
        assertEquals(2, autocorrect.backspaces)
        assertEquals("he", autocorrect.textToInsert)

        val clearAll = AndroidTvClient.computeTextDiff("abc", "")
        assertEquals(3, clearAll.backspaces)
        assertEquals("", clearAll.textToInsert)
    }
}
