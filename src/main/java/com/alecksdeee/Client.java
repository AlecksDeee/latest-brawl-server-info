package com.alecksdeee;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Client {

    private Path assets_path;
    private File fingerprint_filepath;
    private Socket socket = null;
    public int major = 0;
    public int build = 0;
    public int revision = 0;
    private boolean dump = false;
    private String assetsUrl = "";
    private String assetsUrl2 = "";
    private String contentUrl = "";
    private Map<String, Object> fingerprint = new HashMap<>();

    public Client(String assets_path){
        this.assets_path = Path.of(assets_path);
        this.fingerprint_filepath = new File(this.assets_path.resolve("fingerprint.json").toUri());

        if (!fingerprint_filepath.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(fingerprint_filepath)) {
            Gson gson = new Gson();
            this.fingerprint = gson.fromJson(reader, new TypeToken<Map<String, Object>>(){}.getType());

            int[] version = {major,build,revision};

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String[] content_version() {
        if (!this.fingerprint.isEmpty()) {
            return fingerprint.get("version").toString().split("\\.");
        }
        return new String[]{"0","0","0"};
    }

    public String content_hash() {
        if (!this.fingerprint.isEmpty()) {
            return fingerprint.get("sha").toString();
        }
        return "";
    }

    public byte[] handle_packet() throws IOException {
        InputStream in = this.socket.getInputStream();

        byte[] header = new byte[7];
        int read = 0;
        while (read < 7) {
            int r = in.read(header, read, 7 - read);
            if (r == -1) throw new EOFException();
            read += r;
        }

        int packetLength = ((header[2] & 0xFF) << 16) | ((header[3] & 0xFF) << 8) | (header[4] & 0xFF);

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        while (packetLength > 0) {
            byte[] chunk = new byte[packetLength];
            int r = in.read(chunk);
            if (r == -1) throw new EOFException();
            buffer.write(chunk, 0, r);
            packetLength -= r;
        }

        return buffer.toByteArray();
    }

    public byte[] send_packet(int id, byte[] data) throws IOException {
        Writer packet = new Writer();
        packet.writeUShort(id);

        ByteBuffer lenBuf = ByteBuffer.allocate(4).putInt(data.length);
        byte[] lenBytes = lenBuf.array();
        packet.buffer.write(lenBytes, 1, 3);

        packet.writeUShort(0);
        packet.buffer.write(data);

        socket.getOutputStream().write(packet.toByteArray());

        return handle_packet();
    }

    public void disconnect() throws IOException {
        socket.close();
    }

    public HelloServerResponse connect(String address) throws IOException {
        this.socket = new Socket(address, 9339);

        Writer stream = new Writer();
        stream.writeUInt32(0);      // Protocol Version
        stream.writeUInt32(11);     // Key Version
        stream.writeUInt32(major);  // major
        stream.writeUInt32(revision); // revision
        stream.writeUInt32(build);  // build (minor)
        stream.writeString("");     // ContentHash
        stream.writeUInt32(2);      // DeviceType
        stream.writeUInt32(2);      // App Store

        byte[] serverDataBuffer = send_packet(10100, stream.toByteArray());
        Reader serverDataStream = new Reader(serverDataBuffer);

        if (dump) {
            File dumpsDir = new File("dumps");
            dumpsDir.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(
                    String.format("dumps/%s.%d.%d.10100.bin", address, major, build))) {
                fos.write(serverDataBuffer);
            }
        }

        long statusCode = serverDataStream.readUInt32();

        if (statusCode == 7) {
            serverDataStream.readUInt32();
            serverDataStream.readUInt32();

            this.contentUrl = serverDataStream.readString();

            serverDataStream.readUInt32();

            String serializedFingerprint = serverDataStream.readString();

            if (serializedFingerprint.isEmpty()) {

                serverDataStream.skip(5);

                long compressedDataLength = serverDataStream.readUInt32();
                byte[] leDecompressedSize = serverDataStream.readBytes(4);
                int decompressedDataLength = ByteBuffer.wrap(leDecompressedSize).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt();

                byte[] compressedData = serverDataStream.readBytes((int) compressedDataLength);

                java.util.zip.Inflater inflater = new java.util.zip.Inflater();
                inflater.setInput(compressedData);
                byte[] decompressedData = new byte[decompressedDataLength];
                try {
                    int resultLength = inflater.inflate(decompressedData);
                    inflater.end();
                    if (resultLength != decompressedDataLength) {
                        System.out.println("Data may be corrupted but we try to deserialize it anyway");
                    }
                    serializedFingerprint = new String(decompressedData, 0, resultLength, java.nio.charset.StandardCharsets.UTF_8);
                } catch (java.util.zip.DataFormatException e) {
                    throw new IOException("Failed to decompress fingerprint", e);
                }
            }

            this.fingerprint = new Gson().fromJson(serializedFingerprint, new com.google.gson.reflect.TypeToken<Map<String, Object>>(){}.getType());

            this.assetsUrl = serverDataStream.readString();
            this.assetsUrl2 = serverDataStream.readString();
        }

        return HelloServerResponse.fromCode((int) statusCode);
    }
}