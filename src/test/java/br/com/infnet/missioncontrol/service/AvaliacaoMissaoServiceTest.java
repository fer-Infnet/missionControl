package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    private Missao missaoValida;

    @BeforeEach
    void setup() {

        missaoValida = new Missao(
                1L,
                "Apollo",
                "Lua",
                Year.now().getValue(),
                StatusMissao.PLANEJADA,
                new ArrayList<>(List.of("Neil")),
                "teste@teste.com"
        );
    }

    @Test
    void deveAprovarMissaoQuandoTodosCriteriosForemAtendidos() {

        when(missaoService.buscarPeloId(1L))
                .thenReturn(missaoValida);

        AvaliacaoMissaoResponse response =
                avaliacaoMissaoService.avaliar(1L);

        assertTrue(response.prontaParaLancamento());

        verify(missaoService, times(1))
                .buscarPeloId(1L);
    }

    @Test
    void deveReprovarQuandoStatusNaoForPlanejada() {

        missaoValida.setStatus(StatusMissao.EM_ANDAMENTO);

        when(missaoService.buscarPeloId(1L))
                .thenReturn(missaoValida);

        AvaliacaoMissaoResponse response =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(response.prontaParaLancamento());

        verify(missaoService, times(1))
                .buscarPeloId(1L);
    }

    @Test
    void deveReprovarQuandoNaoPossuirTripulantes() {

        missaoValida.setTripulantes(new ArrayList<>());

        when(missaoService.buscarPeloId(1L))
                .thenReturn(missaoValida);

        AvaliacaoMissaoResponse response =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(response.prontaParaLancamento());

        verify(missaoService, times(1))
                .buscarPeloId(1L);
    }

    @Test
    void deveReprovarQuandoAnoLancamentoEstiverNoPassado() {

        missaoValida.setAnoLancamento(
                Year.now().getValue() - 1
        );

        when(missaoService.buscarPeloId(1L))
                .thenReturn(missaoValida);

        AvaliacaoMissaoResponse response =
                avaliacaoMissaoService.avaliar(1L);

        assertFalse(response.prontaParaLancamento());

        verify(missaoService, times(1))
                .buscarPeloId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoMissaoNaoExistir() {

        when(missaoService.buscarPeloId(999L))
                .thenReturn(null);

        assertThrows(
                NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(999L)
        );

        verify(missaoService, times(1))
                .buscarPeloId(999L);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(null)
        );

        verify(missaoService, never())
                .buscarPeloId(any());
    }

    @Test
    void deveLancarExcecaoQuandoIdForZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(0L)
        );

        verify(missaoService, never())
                .buscarPeloId(any());
    }

    @Test
    void deveLancarExcecaoQuandoIdForNegativo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(-10L)
        );

        verify(missaoService, never())
                .buscarPeloId(any());
    }
}