package com.pharmacy.network;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Length-prefixed framing: {@code [4-byte big-endian int N][N bytes UTF-8 payload]}.
 * Reads are bounded before allocating {@code N} bytes, mitigating OOM from huge lines without newlines.
 */
public final class SocketFrameProtocol {

    public static final int LENGTH_PREFIX_BYTES = 4;

    private SocketFrameProtocol() {
    }

    public static byte[] readFrame(InputStream in, int maxFrameBytes) throws IOException {
        byte[] lenBuf = new byte[LENGTH_PREFIX_BYTES];
        readFully(in, lenBuf);
        int length = ByteBuffer.wrap(lenBuf).getInt();
        if (length < 0) {
            throw new IOException("Invalid frame length (negative): " + length);
        }
        if (length > maxFrameBytes) {
            throw new IOException("Frame too large: " + length + " (max=" + maxFrameBytes + ")");
        }
        if (length == 0) {
            return new byte[0];
        }
        byte[] payload = new byte[length];
        readFully(in, payload);
        return payload;
    }

    public static void writeFrame(OutputStream out, byte[] utf8Payload) throws IOException {
        ByteBuffer header = ByteBuffer.allocate(LENGTH_PREFIX_BYTES);
        header.putInt(utf8Payload.length);
        out.write(header.array());
        out.write(utf8Payload);
        out.flush();
    }

    public static void writeFrameUtf8(OutputStream out, String json) throws IOException {
        writeFrame(out, json.getBytes(StandardCharsets.UTF_8));
    }

    private static void readFully(InputStream in, byte[] buffer) throws IOException {
        int offset = 0;
        int remaining = buffer.length;
        while (remaining > 0) {
            int n = in.read(buffer, offset, remaining);
            if (n < 0) {
                throw new EOFException("Unexpected end of stream while reading frame");
            }
            offset += n;
            remaining -= n;
        }
    }
}
