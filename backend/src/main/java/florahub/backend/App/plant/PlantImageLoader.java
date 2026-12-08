package florahub.backend.App.plant;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

import org.springframework.ai.content.Media;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeType;

/**
 * Converte a imagem enviada (URL pública http/https ou data URI em base64) em um {@link Media}
 * para a IA. Bloqueia URLs que apontam para endereços privados/locais.
 */
@Component
public class PlantImageLoader {

    private static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;
    private static final Duration HTTP_TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(HTTP_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public Media load(String imageUrl) {
        if (imageUrl.startsWith("data:")) {
            return buildMediaFromDataUri(imageUrl);
        }
        return buildMediaFromUrl(imageUrl);
    }

    private Media buildMediaFromUrl(String imageUrl) {
        URI uri = parsePublicImageUri(imageUrl);

        HttpResponse<byte[]> response;
        try {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(HTTP_TIMEOUT)
                    .header("User-Agent", "FloraHub/1.0")
                    .GET()
                    .build();
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        } catch (Exception e) {
            throw new IllegalArgumentException("Não foi possível baixar a imagem informada: " + imageUrl, e);
        }

        if (response.statusCode() != 200) {
            throw new IllegalArgumentException(
                    "Não foi possível baixar a imagem informada (HTTP " + response.statusCode() + ").");
        }

        byte[] bytes = response.body();
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("A URL informada não retornou nenhum conteúdo de imagem.");
        }
        if (bytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("A imagem informada excede o tamanho máximo permitido (10 MB).");
        }

        MimeType mimeType = resolveMimeType(response, bytes)
                .orElseThrow(() -> new IllegalArgumentException(
                        "A URL informada não aponta para uma imagem válida: " + imageUrl));

        return Media.builder().mimeType(mimeType).data(bytes).build();
    }

    private URI parsePublicImageUri(String imageUrl) {
        URI uri;
        try {
            uri = new URI(imageUrl);
        } catch (Exception e) {
            throw new IllegalArgumentException("URL de imagem inválida: " + imageUrl, e);
        }

        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("URL de imagem inválida: apenas http/https são suportados.");
        }
        if (uri.getHost() == null) {
            throw new IllegalArgumentException("URL de imagem inválida: " + imageUrl);
        }

        try {
            for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
                if (address.isLoopbackAddress() || address.isAnyLocalAddress()
                        || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    throw new IllegalArgumentException(
                            "URL de imagem não permitida: aponta para um endereço privado/local.");
                }
            }
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Não foi possível resolver o host da URL informada.", e);
        }

        return uri;
    }

    private Optional<MimeType> resolveMimeType(HttpResponse<byte[]> response, byte[] bytes) {
        String contentType = response.headers().firstValue("Content-Type").orElse(null);
        if (contentType != null) {
            String normalized = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (normalized.startsWith("image/")) {
                return Optional.of(MimeType.valueOf(normalized));
            }
        }
        return sniffImageMimeType(bytes);
    }

    private Optional<MimeType> sniffImageMimeType(byte[] bytes) {
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return Optional.of(MimeType.valueOf("image/jpeg"));
        }
        if (bytes.length >= 8 && (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') {
            return Optional.of(MimeType.valueOf("image/png"));
        }
        if (bytes.length >= 6 && bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F') {
            return Optional.of(MimeType.valueOf("image/gif"));
        }
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return Optional.of(MimeType.valueOf("image/webp"));
        }
        return Optional.empty();
    }

    private Media buildMediaFromDataUri(String dataUri) {
        int comma = dataUri.indexOf(',');
        if (comma < 0 || !dataUri.substring(0, comma).contains(";base64")) {
            throw new IllegalArgumentException("Formato de imagem em base64 inválido.");
        }

        String header = dataUri.substring("data:".length(), comma);
        String mimeType = header.substring(0, header.indexOf(';'));

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(dataUri.substring(comma + 1));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Conteúdo base64 da imagem inválido.", e);
        }

        return Media.builder().mimeType(MimeType.valueOf(mimeType)).data(bytes).build();
    }
}
