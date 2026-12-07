package com.leandra.LivroService.api;

import com.leandra.LivroService.api.request.AutorRequestDTOFixture;
import com.leandra.LivroService.api.response.AutorResponseDTOFixture;
import com.leandra.LivroService.business.AutorService;
import com.leandra.LivroService.business.dto.Request.AutorRequestDTO;
import com.leandra.LivroService.business.dto.Response.AutorResponseDTO;
import com.leandra.LivroService.controller.AutorController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(MockitoExtension.class)
@WebMvcTest(AutorController.class)
public class AutorControllerTest {

    @InjectMocks
    AutorController autorController;

    @Mock
    AutorService autorService;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String url;

    private AutorRequestDTO autorRequestDTO;
    private AutorResponseDTO autorResponseDTO;

    private String json;

    @BeforeEach
    void setup(){
        mockMvc = MockMvcBuilders.standaloneSetup(autorController).alwaysDo(print()).build();
        url = "/autores";
        autorRequestDTO = AutorRequestDTOFixture.build("J. R. R. Tolkien", "britânica");
        autorResponseDTO = AutorResponseDTOFixture.build(1L, "J. R. R. Tolkien", "britânica");
        json = objectMapper.writeValueAsString(autorRequestDTO);
    }

    @Test
    void deveSalvarNovoAutor() throws Exception {
        when(autorService.salvarAutor(autorRequestDTO)).thenReturn(autorResponseDTO);

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isCreated());

        verify(autorService).salvarAutor(autorRequestDTO);
        verifyNoMoreInteractions(autorService);
    }
    @Test
    void naoDeveSalvarNovoAutorCasoJsonNull() throws Exception {
        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(autorService);
    }
    @Test
    void deveAtualizarAutor() throws Exception {
        Long id = 1L;
        AutorRequestDTO requestDTO = AutorRequestDTO.builder().nome("John Ronald Reuel Tolkien").build();

        AutorResponseDTO responseAtualizado = AutorResponseDTOFixture.build(1L, "John Ronald Reuel Tolkien", "britânica");
        String jsonAtualizado = objectMapper.writeValueAsString(requestDTO);

        when(autorService.atualizaAutor(eq(id), any(AutorRequestDTO.class)))
                .thenReturn(responseAtualizado);

        mockMvc.perform(put(url+"/{id}",id)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(jsonAtualizado)
        ).andExpect(status().isOk());

        verify(autorService).atualizaAutor(id,requestDTO);
        verifyNoMoreInteractions(autorService);
    }
    @Test
    void naoDeveAtualizarAutorCasoJsonNull() throws Exception {
        Long id = 1L;
        mockMvc.perform(put(url+"/{id}",id)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());


        verifyNoMoreInteractions(autorService);
    }
    @Test
    void deveListarAutoresCadastrados() throws Exception {
        when(autorService.listarAutores()).thenReturn(List.of(autorResponseDTO));

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)).andExpect(status().isOk());

        verify(autorService).listarAutores();
        verifyNoMoreInteractions(autorService);
    }
}
