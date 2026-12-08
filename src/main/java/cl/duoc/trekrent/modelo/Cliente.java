package cl.duoc.trekrent.modelo;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;

public class Cliente {
    private String codigo;
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String codigo, String nombre, String telefono) throws ReglaNegocioException {
        setCodigo(codigo);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ReglaNegocioException {
        if (codigo == null || !codigo.trim().matches("^CL-(00[1-9]|0[1-9][0-9]|[1-9][0-9]{2})$")) {
            throw new ReglaNegocioException("El código del cliente debe tener el formato CL-001 a CL-999.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ReglaNegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ReglaNegocioException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ReglaNegocioException("El teléfono del cliente no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}