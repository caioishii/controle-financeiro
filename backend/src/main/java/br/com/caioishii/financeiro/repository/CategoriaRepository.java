package br.com.caioishii.financeiro.repository;

import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByUsuarioOrderByNome(Usuario usuario);

    // Busca pelo id só entre as categorias do usuário, assim ninguém acessa a de outro
    Optional<Categoria> findByIdAndUsuario(Long id, Usuario usuario);

    boolean existsByUsuarioAndNomeIgnoreCase(Usuario usuario, String nome);
}
