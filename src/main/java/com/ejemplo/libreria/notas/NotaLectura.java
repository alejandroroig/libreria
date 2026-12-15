package com.ejemplo.libreria.notas;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document(collection = "nota_lectura")
@Data
@NoArgsConstructor
public class NotaLectura {

    // @Id también se puede usar, pero @MongoId(...) es más seguro y explícito
    @MongoId(FieldType.OBJECT_ID)
    private String id;

    private Long libroId;
    private String autor;
    private Integer puntuacion;
    private String comentario;
}