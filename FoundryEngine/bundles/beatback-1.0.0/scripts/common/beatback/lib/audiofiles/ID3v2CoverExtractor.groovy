package common.beatback.lib.audiofiles

import common.beatback.levels.info.TrackInfo

import java.nio.charset.StandardCharsets
import java.util.function.Function

/*
    ! NOTE:
    Ok yeah chatgpt wrote this one
    sorry about that, if I find a better alternative
    such as a library I can install, I'll replace this slop
*/

class ID3v2CoverExtractor {
    static <V> V extractTag(byte[] mp3, String tag, Closure<V> parser) {
        // Need at least an ID3v2 header
        if (mp3.length < 10 ||
                mp3[0] != 'I' ||
                mp3[1] != 'D' ||
                mp3[2] != '3') {
            return null
        }

        int version = mp3[3]

        // We only handle ID3v2.3 and v2.4 here
        if (version != 3 && version != 4) {
            return null
        }

        int tagSize = synchsafeInt(mp3, 6)

        int tagEnd = Math.min(10 + tagSize, mp3.length)
        int pos = 10

        while (pos + 10 <= tagEnd) {
            // Padding
            if (mp3[pos] == 0) {
                break
            }

            String frameId = new String(mp3, pos, 4, StandardCharsets.ISO_8859_1)

            int frameSize
            if (version == 4) {
                frameSize = synchsafeInt(mp3, pos + 4)
            } else {
                frameSize = bigEndianInt(mp3, pos + 4)
            }

            if (frameSize <= 0 || pos + 10 + frameSize > tagEnd) {
                break
            }

            if (frameId == tag) {
                return parser(mp3, pos + 10, frameSize)
            }

            pos += 10 + frameSize
        }

        return null
    }
    static byte[] extractFrontCover(byte[] mp3) {
        return extractTag(mp3, "APIC", {byte[] data, int offset, int length -> parseApic(data, offset, length)})
    }
    static TrackInfo extractTrackInfo(byte[] mp3) {
        return new TrackInfo(
            extractTag(mp3, "TPE1", {byte[] data, int offset, int length -> parseTextFrame(data, offset, length)}),
            extractTag(mp3, "TIT2", {byte[] data, int offset, int length -> parseTextFrame(data, offset, length)})
        )
    }

    private static byte[] parseApic(byte[] data, int offset, int length) {
        int end = offset + length

        if (offset >= end) {
            return null
        }

        // APIC:
        // 1 byte  - text encoding
        // n bytes - MIME type
        // 1 byte  - picture type
        // n bytes - description
        // rest    - image data

        int encoding = data[offset++] & 0xFF

        // Find MIME type terminator
        int mimeEnd = findZero(data, offset, end)
        if (mimeEnd < 0 || mimeEnd + 1 >= end) {
            return null
        }

        offset = mimeEnd + 1

        // Picture type
        int pictureType = data[offset++] & 0xFF

        // We only want "Front Cover" (03)
        if (pictureType != 3) {
            return null
        }

        // Skip description
        if (encoding == 0 || encoding == 3) {
            // ISO-8859-1 or UTF-8
            int descriptionEnd = findZero(data, offset, end)

            if (descriptionEnd < 0) {
                return null
            }

            offset = descriptionEnd + 1

        } else if (encoding == 1 || encoding == 2) {
            // UTF-16 / UTF-16BE
            int descriptionEnd = findUtf16Terminator(data, offset, end)

            if (descriptionEnd < 0) {
                return null
            }

            offset = descriptionEnd + 2
        } else {
            return null
        }

        if (offset >= end) {
            return null
        }

        // The remaining bytes are the actual image.
        byte[] image = new byte[end - offset]
        for (int i = 0; i < image.length - 1; i++) {
            image[i] = data[offset + i]
        }

        return image
    }
    private static String parseTextFrame(byte[] data, int offset, int length) {
        if (length < 1) {
            return null;
        }

        int encoding = data[offset] & 0xFF;
        offset++;

        int remaining = length - 1;

        return switch (encoding) {

        // ISO-8859-1
            case 0 -> new String(
                    data,
                    offset,
                    remaining,
                    StandardCharsets.ISO_8859_1
            ).trim();

                // UTF-16 with BOM
            case 1 -> new String(
                    data,
                    offset,
                    remaining,
                    StandardCharsets.UTF_16
            ).trim();

                // UTF-16BE without BOM
            case 2 -> new String(
                    data,
                    offset,
                    remaining,
                    StandardCharsets.UTF_16BE
            ).trim();

                // UTF-8
            case 3 -> new String(
                    data,
                    offset,
                    remaining,
                    StandardCharsets.UTF_8
            ).trim();

            default -> null;
        };
    }

    private static int findZero(byte[] data, int start, int end) {
        for (int i = start; i < end; i++) {
            if (data[i] == 0) {
                return i
            }
        }
        return -1
    }

    private static int findUtf16Terminator(byte[] data, int start, int end) {
        for (int i = start; i + 1 < end; i += 2) {
            if (data[i] == 0 && data[i + 1] == 0) {
                return i
            }
        }
        return -1
    }

    private static int synchsafeInt(byte[] data, int offset) {
        return ((data[offset] & 0x7F) << 21)
                | ((data[offset + 1] & 0x7F) << 14)
                | ((data[offset + 2] & 0x7F) << 7)
                | (data[offset + 3] & 0x7F)
    }

    private static int bigEndianInt(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 24)
                | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8)
                | (data[offset + 3] & 0xFF)
    }
}