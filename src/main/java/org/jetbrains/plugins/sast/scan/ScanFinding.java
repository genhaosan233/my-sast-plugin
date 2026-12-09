package org.jetbrains.plugins.sast.scan;

public record ScanFinding(String filePath, int line, String message) {
    @Override
    public String toString() {
        return filePath + ":" + line + "  " + message;
    }

}
