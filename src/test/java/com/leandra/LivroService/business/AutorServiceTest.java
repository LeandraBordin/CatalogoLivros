package com.leandra.LivroService.business;

import com.leandra.LivroService.api.request.AutorRequestDTOFixture;
import com.leandra.LivroService.api.response.AutorResponseDTOFixture;
import com.leandra.LivroService.business.converter.AutorConverter;
import com.leandra.LivroService.business.dto.Request.AutorRequestDTO;
import com.leandra.LivroService.business.dto.Response.AutorResponseDTO;
import com.leandra.LivroService.infrastructure.entity.Autor;
import com.leandra.LivroService.infrastructure.entity.Livro;
import com.leandra.LivroService.infrastructure.exceptions.ConflictException;
import com.leandra.LivroService.infrastructure.repository.AutorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AutorServiceTest {


    @InjectMocks
    private AutorService autorService;

    @Mock
    private AutorConverter autorConverter;
    @Mock
    private AutorRepository autorRepository;

    private Autor autor;
    private AutorRequestDTO autorRequestDTO;
    private AutorResponseDTO autorResponseDTO;

    @BeforeEach
    public void setup() {
        autor = Autor.builder().id(1L).nome("J. R. R. Tolkien").nacionalidade("britânica").build();
        autorRequestDTO = AutorRequestDTOFixture.build("J. R. R. Tolkien", "britânica");
        autorResponseDTO = AutorResponseDTOFixture.build(1L, "J. R. R. Tolkien", "britânica");
    }
    @Test
    void deveSalvarAutorComSucesso() {
        when(autorRepository.existsByNome(autorRequestDTO.getNome())).thenReturn(false);
        when(autorConverter.paraAutor(autorRequestDTO)).thenReturn(autor);
        when(autorRepository.save(autor)).thenReturn(autor);
        when(autorConverter.paraAutorResponseDTO(autor)).thenReturn(autorResponseDTO);

        AutorResponseDTO response = autorService.salvarAutor(autorRequestDTO);

        assertEquals(autorResponseDTO, response);

        verify(autorRepository).existsByNome(autorRequestDTO.getNome());
        verify(autorConverter).paraAutor(autorRequestDTO);
        verify(autorRepository).save(autor);
        verify(autorConverter).paraAutorResponseDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverter);
    }

    @Test
    void naoDeveSalvarAutorJaCadastrado() {
        when(autorRepository.existsByNome(autorRequestDTO.getNome())).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> autorService.salvarAutor(autorRequestDTO));

        assertEquals("Autor já cadastrado", exception.getMessage());

        verify(autorRepository).existsByNome(autorRequestDTO.getNome());
        verify(autorRepository, never()).save(any());
        verifyNoMoreInteractions(autorRepository);

    }

    @Test
    void deveBuscarAutorPorNome() {
        when(autorRepository.findByNomeContainingIgnoreCase("Tolkien")).thenReturn(List.of(autor));
        when(autorConverter.paraAutorResponseDTO(autor)).thenReturn(autorResponseDTO);

        List<AutorResponseDTO> response = autorService.buscaAutorPorNome("Tolkien");

        assertEquals(1, response.size());
        assertEquals(autorResponseDTO, response.get(0));
        verify(autorRepository).findByNomeContainingIgnoreCase("Tolkien");
        verify(autorConverter).paraAutorResponseDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverter);
    }

    @Test
    void deveLancarExcecaoQuandoNenhumAutorEncontradoPorNome() {
        when(autorRepository.findByNomeContainingIgnoreCase("Machado de Assis")).thenReturn(List.of());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                autorService.buscaAutorPorNome("Machado de Assis"));

        assertEquals("Nenhum autor encontrado com o nome: Machado de Assis", exception.getMessage());

        verify(autorRepository).findByNomeContainingIgnoreCase("Machado de Assis");
        verifyNoMoreInteractions(autorRepository, autorConverter);

    }

    @Test
    void deveBuscarAutorPorID() {
        when(autorRepository.findById(autor.getId())).thenReturn(Optional.of(autor));
        when(autorConverter.paraAutorResponseDTO(autor)).thenReturn(autorResponseDTO);

        AutorResponseDTO response = autorService.buscaAutorPorId(autor.getId());


        assertEquals(autorResponseDTO, response);
        verify(autorRepository).findById(autor.getId());
        verify(autorConverter).paraAutorResponseDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverter);
    }

    @Test
    void deveLancarExcecaoQuandoAutorNaoEncontradoPorId() {
        Long id = 99L;
        when(autorRepository.findById(id)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> autorService.buscaAutorPorId(id));

        assertEquals("Autor não encontrado para o ID: 99", exception.getMessage());
        verify(autorRepository).findById(id);
        verifyNoInteractions(autorConverter);
    }

    @Test
    void deveListarAutores() {
        when(autorRepository.findAll()).thenReturn(List.of(autor));
        when(autorConverter.paraAutorResponseDTO(autor)).thenReturn(autorResponseDTO);

        List<AutorResponseDTO> response = autorService.listarAutores();

        assertEquals(List.of(autorResponseDTO), response);
        assertEquals(1, response.size());
        verify(autorRepository).findAll();
        verify(autorConverter).paraAutorResponseDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverter);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaAutores() {
        when(autorRepository.findAll()).thenReturn(List.of());

        List<AutorResponseDTO> response = autorService.listarAutores();

        assertTrue(response.isEmpty());
        verify(autorRepository).findAll();
        verifyNoInteractions(autorConverter);
    }

    @Test
    void deveAtualizarAutor() {
        Long id = 1L;
        AutorRequestDTO request = AutorRequestDTOFixture.build("John Ronald Reuel Tolkien", "britânica");
        Autor atualizado = new Autor();
        atualizado.setNome("John Ronald Reuel Tolkien");

        AutorResponseDTO responseAtualizado =
                AutorResponseDTOFixture.build(1L, "John Ronald Reuel Tolkien", "britânica");


        when(autorRepository.findById(id)).thenReturn(Optional.of(autor));
        when(autorConverter.updateAutor(request, autor)).thenReturn(atualizado);
        when(autorRepository.save(atualizado)).thenReturn(atualizado);
        when(autorConverter.paraAutorResponseDTO(atualizado)).thenReturn(responseAtualizado);

        AutorResponseDTO responseDTO = autorService.atualizaAutor(id, request);

        assertEquals(responseAtualizado, responseDTO);
        verify(autorRepository).findById(id);
        verify(autorConverter).updateAutor(request, autor);
        verify(autorRepository).save(atualizado);
        verify(autorConverter).paraAutorResponseDTO(atualizado);
        verifyNoMoreInteractions(autorRepository, autorConverter);
    }

    @Test
    void deveLancarExcecaoQuandoAutorNaoEncontradoAoAtualizar() {
        Long id = 99L;
        AutorRequestDTO request = AutorRequestDTOFixture.build("John Ronald Reuel Tolkien", "britânica");
        when(autorRepository.findById(id)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> autorService.atualizaAutor(id, request));

        assertEquals("Autor não encontrado para o ID: 99", exception.getMessage());
        verify(autorRepository).findById(id);
        verify(autorRepository, never()).save(any());
        verifyNoInteractions(autorConverter);
        verifyNoMoreInteractions(autorRepository);

    }
    @Test
    void deveDeletarAutor(){
        Long id = 1L;
        autor.setLivros(new ArrayList<>());

        when(autorRepository.findById(id)).thenReturn(Optional.of(autor));

        autorService.deletaAutor(id);

        verify(autorRepository).findById(id);
        verify(autorRepository).delete(autor);
        verifyNoMoreInteractions(autorRepository);
    }
    @Test
    void deveLancarExcecaoQuandoAutorTiverLivrosVinculados(){
        Long id = 1L;

        autor.setLivros(List.of(new Livro()));
        when(autorRepository.findById(id)).thenReturn(Optional.of(autor));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> autorService.deletaAutor(id));

        assertEquals("Não é possível excluir autor vinculado a livros.", exception.getMessage());

        verify(autorRepository).findById(id);
        verify(autorRepository,never()).delete(autor);
        verifyNoMoreInteractions(autorRepository);
    }
    @Test
    void deveLancarExcecaoAoDeletarAutorNaoEncontrado(){
        Long id = 99L;
        when(autorRepository.findById(id)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> autorService.deletaAutor(id));

        assertEquals("Autor não encontrado para o ID: 99", exception.getMessage());
        verify(autorRepository).findById(id);
        verify(autorRepository,never()).delete(any());
        verifyNoMoreInteractions(autorRepository);
    }
}