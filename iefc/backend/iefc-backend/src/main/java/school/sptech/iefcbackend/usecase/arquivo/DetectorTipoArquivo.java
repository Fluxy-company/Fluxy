package school.sptech.iefcbackend.usecase.arquivo;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class DetectorTipoArquivo {

    public static final String JPEG = "image/jpeg";
    public static final String PNG = "image/png";
    public static final String GIF = "image/gif";
    public static final String WEBP = "image/webp";
    public static final String PDF = "application/pdf";
    public static final String DOC = "application/msword";
    public static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private DetectorTipoArquivo() {
    }

    public static Optional<String> detectarImagem(byte[] b) {
        if (comecaCom(b, 0xFF, 0xD8, 0xFF)) {
            return Optional.of(JPEG);
        }
        if (comecaCom(b, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return Optional.of(PNG);
        }
        if (comecaCom(b, 'G', 'I', 'F', '8')) {
            return Optional.of(GIF);
        }
        if (b.length >= 12 && comecaCom(b, 'R', 'I', 'F', 'F')
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return Optional.of(WEBP);
        }
        return Optional.empty();
    }

    public static Optional<String> detectarDocumento(byte[] b) {
        if (comecaCom(b, '%', 'P', 'D', 'F', '-')) {
            return Optional.of(PDF);
        }
        if (comecaCom(b, 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1)) {
            return Optional.of(DOC);
        }
        if (comecaCom(b, 'P', 'K', 0x03, 0x04) && contemEntradaWord(b)) {
            return Optional.of(DOCX);
        }
        return Optional.empty();
    }

    public static String extensaoDe(String contentType) {
        return switch (contentType) {
            case JPEG -> "jpg";
            case PNG -> "png";
            case GIF -> "gif";
            case WEBP -> "webp";
            case PDF -> "pdf";
            case DOC -> "doc";
            case DOCX -> "docx";
            default -> throw new IllegalArgumentException("Tipo de arquivo não suportado");
        };
    }

    private static boolean comecaCom(byte[] b, int... assinatura) {
        if (b.length < assinatura.length) {
            return false;
        }
        for (int i = 0; i < assinatura.length; i++) {
            if ((b[i] & 0xFF) != assinatura[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean contemEntradaWord(byte[] b) {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(b))) {
            ZipEntry entrada;
            int lidas = 0;
            while ((entrada = zip.getNextEntry()) != null && lidas++ < 1000) {
                if (entrada.getName().equals("word/document.xml")) {
                    return true;
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }
}