package com.leandra.LivroService.business;

import com.leandra.LivroService.business.converter.LivroConverter;
import com.leandra.LivroService.business.dto.Request.LivroRequestDTO;
import com.leandra.LivroService.business.dto.Response.LivroResponseDTO;
import com.leandra.LivroService.infrastructure.entity.Autor;
import com.leandra.LivroService.infrastructure.entity.Categoria;
import com.leandra.LivroService.infrastructure.entity.Livro;
import com.leandra.LivroService.infrastructure.repository.AutorRepository;
import com.leandra.LivroService.infrastructure.repository.CategoriaRepository;
import com.leandra.LivroService.infrastructure.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private LivroConverter livroConverter;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private AutorRepository autorRepository;

    @Mock
    private CapaService capaService;

    @Test
    void atualizarLivroMantemAsCategoriasEAutoresSelecionados() {
        Categoria fantasia = Categoria.builder().id(1L).nome("Fantasia").build();
        Categoria infantil = Categoria.builder().id(2L).nome("Infantil").build();
        Autor rowling = Autor.builder().id(1L).nome("J.K. Rowling").build();
        Autor mauricio = Autor.builder().id(2L).nome("Mauricio de Souza").build();
        Livro livro = Livro.builder()
                .id(1L)
                .titulo("Cebolinha Vol. 3: 1975")
                .isbn("6525942233")
                .descricao("Edição especial")
                .editora("Panini")
                .anoPublicacao(1975)
                .quantidadeTotal(1)
                .quantidadeDisponivel(1)
                .capaUrl("capa.png")
                .categorias(List.of(fantasia))
                .autores(List.of(rowling))
                .build();
        LivroRequestDTO alteracoes = LivroRequestDTO.builder()
                .titulo("Cebolinha Vol. 3: 1975")
                .isbn("6525942233")
                .descricao("Edição especial")
                .editora("Panini")
                .anoPublicacao(1975)
                .quantidadeTotal(1)
                .categoriasIds(List.of(2L))
                .autoresIds(List.of(2L))
                .build();
        LivroResponseDTO resposta = LivroResponseDTO.builder().id(1L).build();
        LivroService service = new LivroService(
                livroRepository,
                livroConverter,
                categoriaRepository,
                autorRepository,
                capaService
        );

        when(livroRepository.findByIsbn("6525942233")).thenReturn(Optional.of(livro));
        when(livroConverter.updateLivro(alteracoes, livro)).thenReturn(livro);
        when(categoriaRepository.findAllById(List.of(2L))).thenReturn(List.of(infantil));
        when(autorRepository.findAllById(List.of(2L))).thenReturn(List.of(mauricio));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroConverter.paraLivroDTO(livro)).thenReturn(resposta);

        LivroResponseDTO atualizada = service.atualizarLivro("6525942233", alteracoes);

        assertEquals(List.of(infantil), livro.getCategorias());
        assertEquals(List.of(mauricio), livro.getAutores());
        assertEquals(resposta, atualizada);
        verify(livroRepository).save(livro);
    }
}
