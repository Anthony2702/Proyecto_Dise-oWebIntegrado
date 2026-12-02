package pe.utp.autodev.entidad;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convierte {@link EstadoRegistro} al caracter que usa la base de datos y viceversa.
 * Se aplica automaticamente a todos los atributos de ese tipo.
 */
@Converter(autoApply = true)
public class EstadoRegistroConverter implements AttributeConverter<EstadoRegistro, String> {

    @Override
    public String convertToDatabaseColumn(EstadoRegistro estado) {
        return estado == null ? null : estado.getCodigo();
    }

    @Override
    public EstadoRegistro convertToEntityAttribute(String codigo) {
        return codigo == null ? null : EstadoRegistro.desdeCodigo(codigo);
    }
}
