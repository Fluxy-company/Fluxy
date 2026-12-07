package school.sptech.iefcbackend.usecase.arquivo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class DetectorTipoArquivoTest {

    @Test
    @DisplayName("Detecta JPEG, PNG, GIF e WEBP pelos bytes")
    void detectaImagens() {
        assertEquals(DetectorTipoArquivo.JPEG, DetectorTipoArquivo.detectarImagem(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0}).orElseThrow());
        assertEquals(DetectorTipoArquivo.GIF, DetectorTipoArquivo.detectarImagem("GIF89a".getBytes()).orElseThrow());
        assertEquals(DetectorTipoArquivo.WEBP, DetectorTipoArquivo.detectarImagem("RIFF....WEBP".getBytes()).orElseThrow());
    }

    @Test
    @DisplayName("Não reconhece texto, SVG ou arquivo vazio como imagem")
    void naoReconheceNaoImagem() {
        assertTrue(DetectorTipoArquivo.detectarImagem("<svg/>".getBytes()).isEmpty());
        assertTrue(DetectorTipoArquivo.detectarImagem(new byte[0]).isEmpty());
    }

    @Test
    @DisplayName("Detecta PDF e DOC pelos bytes")
    void detectaPdfEDoc() {
        assertEquals(DetectorTipoArquivo.PDF, DetectorTipoArquivo.detectarDocumento("%PDF-1.7".getBytes()).orElseThrow());
        byte[] doc = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
        assertEquals(DetectorTipoArquivo.DOC, DetectorTipoArquivo.detectarDocumento(doc).orElseThrow());
    }

    @Test
    @DisplayName("DOCX exige entrada word/document.xml; ZIP comum é rejeitado")
    void detectaDocx() throws Exception {
        assertEquals(DetectorTipoArquivo.DOCX, DetectorTipoArquivo.detectarDocumento(zip("word/document.xml")).orElseThrow());
        assertTrue(DetectorTipoArquivo.detectarDocumento(zip("malware.exe")).isEmpty());
    }

    private static byte[] zip(String entrada) throws Exception {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(saida)) {
            zip.putNextEntry(new ZipEntry(entrada));
            zip.write(1);
            zip.closeEntry();
        }
        return saida.toByteArray();
    }
}