package school.sptech.iefcbackend.usecase.conteudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImagemSiteServiceTest {

    @Mock
    private ArmazenamentoArquivoPort armazenamento;

    private ImagemSiteService service(long limite) {
        return new ImagemSiteService(armazenamento, limite);
    }

    private static byte[] png() {
        return new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    }

    @Test
    @DisplayName("Envia imagem PNG válida e devolve a URL pública")
    void enviaImagemValida() {
        when(armazenamento.urlPublica(startsWith("site/"))).thenReturn("http://host/bucket/site/x.png");

        String url = service(1024).enviar(png());

        assertEquals("http://host/bucket/site/x.png", url);
        verify(armazenamento).salvar(matches("site/[0-9a-f-]{36}\\.png"), any(InputStream.class), eq(12L), eq("image/png"));
    }

    @Test
    @DisplayName("Rejeita arquivo que não é imagem mesmo com conteúdo qualquer")
    void rejeitaArquivoQueNaoEImagem() {
        assertThrows(IllegalArgumentException.class, () -> service(1024).enviar("<svg></svg>".getBytes()));
        verifyNoInteractions(armazenamento);
    }

    @Test
    @DisplayName("Rejeita imagem maior que o limite")
    void rejeitaImagemGrande() {
        assertThrows(IllegalArgumentException.class, () -> service(5).enviar(png()));
        verifyNoInteractions(armazenamento);
    }

    @Test
    @DisplayName("Rejeita arquivo vazio")
    void rejeitaArquivoVazio() {
        assertThrows(IllegalArgumentException.class, () -> service(1024).enviar(new byte[0]));
    }
}