package com.alecksdeee;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Writer {
    public final ByteArrayOutputStream buffer;

    public Writer() {
        this.buffer = new ByteArrayOutputStream();
    }

    public void writeUInt64(long value) throws IOException {
        for (int i = 7; i >= 0; i--) {
            buffer.write((int) (value >> (8 * i)) & 0xFF);
        }
    }

    public void writeInt64(long value) throws IOException {
        for (int i = 7; i >= 0; i--) {
            buffer.write((int) (value >> (8 * i)) & 0xFF);
        }
    }

    public void writeUInt32(long value) throws IOException {
        for (int i = 3; i >= 0; i--) {
            buffer.write((int) (value >> (8 * i)) & 0xFF);
        }
    }

    public void writeInt32(int value) throws IOException {
        for (int i = 3; i >= 0; i--) {
            buffer.write((value >> (8 * i)) & 0xFF);
        }
    }

    public void writeUInt16(int value) throws IOException {
        for (int i = 1; i >= 0; i--) {
            buffer.write((value >> (8 * i)) & 0xFF);
        }
    }

    public void writeInt16(short value) throws IOException {
        for (int i = 1; i >= 0; i--) {
            buffer.write((value >> (8 * i)) & 0xFF);
        }
    }

    public void writeUInt8(int value) throws IOException {
        buffer.write(value & 0xFF);
    }

    public void writeInt8(byte value) throws IOException {
        buffer.write(value);
    }

    public void writeULong(long value) throws IOException { writeUInt64(value); }
    public void writeLong(long value) throws IOException { writeInt64(value); }
    public void writeUShort(int value) throws IOException { writeUInt16(value); }
    public void writeShort(short value) throws IOException { writeInt16(value); }
    public void writeUByte(int value) throws IOException { writeUInt8(value); }
    public void writeByte(byte value) throws IOException { writeInt8(value); }

    public void writeString(String string) throws IOException {
        byte[] encoded = string.getBytes(StandardCharsets.UTF_8);
        writeUInt32(encoded.length);
        buffer.write(encoded);
    }

    public byte[] toByteArray() {
        return buffer.toByteArray();
    }
}