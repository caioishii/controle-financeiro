package br.com.caioishii.financeiro.repository;

import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    List<Lancamento> findByUsuarioAndDataBetweenOrderByDataDescIdDesc(Usuario usuario, LocalDate inicio, LocalDate fim);

    Optional<Lancamento> findByIdAndUsuario(Long id, Usuario usuario);

    boolean existsByCategoria(Categoria categoria);
}
