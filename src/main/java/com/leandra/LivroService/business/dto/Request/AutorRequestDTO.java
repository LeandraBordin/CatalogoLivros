package com.leandra.LivroService.business.dto.Request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class AutorRequestDTO {
    private String nome;
    private String nacionalidade;
}
