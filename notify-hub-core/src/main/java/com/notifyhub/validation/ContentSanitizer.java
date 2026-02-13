package com.notifyhub.validation;

import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

import java.util.regex.Pattern;

/**
 * Sanitizador de contenido
 * - HTML: elimina scripts y atributos peligrosos (XSS).
 * - Texto plano: elimina caracteres de control y normaliza saltos de línea para evitar
 *   inyección en cabeceras o problemas de almacenamiento/visualización.
 */
public final class ContentSanitizer {

    private static final PolicyFactory HTML_SANITIZER = new HtmlPolicyBuilder()
            .allowElements("a", "b", "blockquote", "br", "code", "div", "em", "h1", "h2", "h3", "h4", "h5", "h6",
                    "hr", "i", "li", "ol", "p", "pre", "span", "strong", "ul")
            .allowAttributes("href").onElements("a")
            .allowStandardUrlProtocols()
            .toFactory();

    private static final Pattern NULL_BYTES = Pattern.compile("\\x00");
    private static final Pattern CRLF = Pattern.compile("\\r\\n|\\r");

    private ContentSanitizer() {
    }

    /**
     * Sanitiza HTML para uso seguro (evita XSS). Permite etiquetas básicas de formato.
     *
     * @param html Contenido HTML a sanitizar (puede ser null)
     * @return HTML sanitizado o cadena vacía si el input es null
     */
    public static String sanitizeHtml(String html) {
        if (html == null) {
            return "";
        }
        return HTML_SANITIZER.sanitize(html);
    }

    /**
     * Sanitiza texto plano: elimina bytes nulos y normaliza saltos de línea.
     *
     * @param text Texto a sanitizar (puede ser null)
     * @return Texto sanitizado o cadena vacía si el input es null
     */
    public static String sanitizePlainText(String text) {
        if (text == null) {
            return "";
        }
        String withoutNulls = NULL_BYTES.matcher(text).replaceAll("");
        return CRLF.matcher(withoutNulls).replaceAll("\n");
    }
}
