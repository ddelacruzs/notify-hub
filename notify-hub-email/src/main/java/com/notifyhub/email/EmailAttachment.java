package com.notifyhub.email;

import lombok.Builder;
import lombok.Value;

/**
 * Adjunto de email: nombre de archivo, contenido binario y tipo MIME.
 */
@Value
@Builder
public class EmailAttachment {

    String filename;
    byte[] content;
    /**
     * Tipo MIME (ej: application/pdf, image/png). Si es null se puede inferir por extensión.
     */
    String contentType;

    public long getSizeBytes() {
        return content != null ? content.length : 0L;
    }
}
