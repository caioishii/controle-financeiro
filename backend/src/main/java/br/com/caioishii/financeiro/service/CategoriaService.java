package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.CategoriaRequest;
import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.repository.CategoriaRepository;
import br.com.caioishii.financeiro.repository.LancamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LancamentoRepository lancamentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, LancamentoRepository lancamentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    public List<Categoria> listar(Usuario usuario) {
        return categoriaRepository.findByUsuarioOrderByNome(usuario);
    }

    // Só acha categorias do próprio usuário; a de outra pessoa dá 404, como se não existisse
    public Categoria buscar(Usuario usuario, Long id) {
        return categoriaRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));
    }

    public Categoria criar(Usuario usuario, CategoriaRequest dados) {
        String nome = dados.nome().trim();
        verificarNomeRepetido(usuario, nome);
        return categoriaRepository.save(new Categoria(nome, usuario));
    }

    public Categoria atualizar(Usuario usuario, Long id, CategoriaRequest dados) {
        Categoria categoria = buscar(usuario, id);
        String nome = dados.nome().trim();
        if (!categoria.getNome().equalsIgnoreCase(nome)) {
            verificarNomeRepetido(usuario, nome);
        }
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    public void remover(Usuario usuario, Long id) {
        Categoria categoria = buscar(usuario, id);
        if (lancamentoRepository.existsByCategoria(categoria)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A categoria tem lançamentos e não pode ser removida");
        }
        categoriaRepository.delete(categoria);
    }

    private void verificarNomeRepetido(Usuario usuario, String nome) {
        if (categoriaRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma categoria com esse nome");
        }
    }
}
