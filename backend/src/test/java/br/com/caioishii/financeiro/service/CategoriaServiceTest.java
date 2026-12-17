package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.CategoriaRequest;
import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.repository.CategoriaRepository;
import br.com.caioishii.financeiro.repository.LancamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private LancamentoRepository lancamentoRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private final Usuario usuario = new Usuario();

    @Test
    void naoDeixaCriarCategoriaComNomeRepetido() {
        when(categoriaRepository.existsByUsuarioAndNomeIgnoreCase(usuario, "Mercado")).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> categoriaService.criar(usuario, new CategoriaRequest(" Mercado ")));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void naoRemoveCategoriaQueTemLancamentos() {
        Categoria mercado = new Categoria("Mercado", usuario);
        when(categoriaRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(mercado));
        when(lancamentoRepository.existsByCategoria(mercado)).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> categoriaService.remover(usuario, 1L));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void removeCategoriaSemLancamentos() {
        Categoria lazer = new Categoria("Lazer", usuario);
        when(categoriaRepository.findByIdAndUsuario(2L, usuario)).thenReturn(Optional.of(lazer));
        when(lancamentoRepository.existsByCategoria(lazer)).thenReturn(false);

        categoriaService.remover(usuario, 2L);

        verify(categoriaRepository).delete(lazer);
    }
}
