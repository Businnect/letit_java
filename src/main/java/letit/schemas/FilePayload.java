package letit.schemas;

public class FilePayload {
    public String filename;
    public byte[] bytes;
    public String mimeType;

    public FilePayload(String filename, byte[] bytes, String mimeType) {
        this.filename = filename;
        this.bytes = bytes;
        this.mimeType = mimeType;
    }
}
