package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.LancamentoRequest;
import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.repository.LancamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;

@Service
public class LancamentoService {

    private final LancamentoRepository lancamentoRepository;
    private final CategoriaService categoriaService;

    public LancamentoService(LancamentoRepository lancamentoRepository, CategoriaService categoriaService) {
        this.lancamentoRepository = lancamentoRepository;
        this.categoriaService = categoriaService;
    }

    // Lançamentos do mês, do dia 1 até o último dia, mais recentes primeiro
    public List<Lancamento> listar(Usuario usuario, YearMonth mes) {
        return lancamentoRepository.findByUsuarioAndDataBetweenOrderByDataDescIdDesc(
                usuario, mes.atDay(1), mes.atEndOfMonth());
    }

    public Lancamento buscar(Usuario usuario, Long id) {
        return lancamentoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado"));
    }

    public Lancamento criar(Usuario usuario, LancamentoRequest dados) {
        Lancamento lancamento = new Lancamento();
        lancamento.setUsuario(usuario);
        preencher(lancamento, usuario, dados);
        return lancamentoRepository.save(lancamento);
    }

    public Lancamento atualizar(Usuario usuario, Long id, LancamentoRequest dados) {
        Lancamento lancamento = buscar(usuario, id);
        preencher(lancamento, usuario, dados);
        return lancamentoRepository.save(lancamento);
    }

    public void remover(Usuario usuario, Long id) {
        lancamentoRepository.delete(buscar(usuario, id));
    }

    private void preencher(Lancamento lancamento, Usuario usuario, LancamentoRequest dados) {
        // A categoria também precisa ser do usuário logado
        Categoria categoria = categoriaService.buscar(usuario, dados.categoriaId());
        // Sempre com 2 casas (3000 vira 3000.00); a validação já garante no máximo 2
        lancamento.setValor(dados.valor().setScale(2));
        lancamento.setTipo(dados.tipo());
        lancamento.setData(dados.data());
        lancamento.setDescricao(dados.descricao() == null ? null : dados.descricao().trim());
        lancamento.setCategoria(categoria);
    }
}
