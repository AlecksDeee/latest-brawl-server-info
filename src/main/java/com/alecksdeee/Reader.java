package com.alecksdeee;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Reader {
    private final DataInputStream in;

    public Reader(byte[] initialBytes) {
        this.in = new DataInputStream(new ByteArrayInputStream(initialBytes));
    }

    public long readUInt64() throws IOException {
        return in.readLong() & 0xFFFFFFFFFFFFFFFFL;
    }

    public long readInt64() throws IOException {
        return in.readLong();
    }

    public long readUInt32() throws IOException {
        return in.readInt() & 0xFFFFFFFFL;
    }

    public int readInt32() throws IOException {
        return in.readInt();
    }

    public int readUInt16() throws IOException {
        return in.readUnsignedShort();
    }

    public short readInt16() throws IOException {
        return in.readShort();
    }

    public int readUInt8() throws IOException {
        return in.readUnsignedByte();
    }

    public byte readInt8() throws IOException {
        return in.readByte();
    }

    public long readULong() throws IOException { return readUInt64(); }
    public long readLong() throws IOException { return readInt64(); }

    public int readUShort() throws IOException { return readUInt16(); }
    public short readShort() throws IOException { return readInt16(); }

    public int readUByte() throws IOException { return readUInt8(); }
    public byte readByte() throws IOException { return readInt8(); }

    public String readChar(int length) throws IOException {
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public String readString() throws IOException {
        long length = readUInt32();
        if (length == 0xFFFFFFFFL || length == 0) {
            return "";
        } else {
            return readChar((int) length);
        }
    }

    public void skip(long n) throws IOException {
        in.skipBytes((int) n);
    }

    public byte[] readBytes(int length) throws IOException {
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return bytes;
    }
}