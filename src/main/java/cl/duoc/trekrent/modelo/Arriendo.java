package cl.duoc.trekrent.modelo;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;

public abstract class Arriendo implements DescribeEquipo {
    private String codigo;
    private Cliente cliente;
    private int dias;
    private int tarifaDiaria;
    private EstadoArriendo estado;

    public Arriendo() {
        this.estado = EstadoArriendo.SOLICITADO;
    }

    public Arriendo(String codigo, Cliente cliente, int dias, int tarifaDiaria) throws ReglaNegocioException {
        setCodigo(codigo);
        setCliente(cliente);
        setDias(dias);
        setTarifaDiaria(tarifaDiaria);
        this.estado = EstadoArriendo.SOLICITADO;
    }

    public abstract String getTipoEquipo();

    public int calcularTotal() {
        return dias * tarifaDiaria;
    }

    // Sobrecarga de método: permite calcular el total aplicando un porcentaje de descuento
    public int calcularTotal(double porcentajeDescuento) throws ReglaNegocioException {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new ReglaNegocioException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double factor = 1.0 - (porcentajeDescuento / 100.0);
        return (int) Math.round(calcularTotal() * factor);
    }

    public void marcarEntregado() throws ReglaNegocioException {
        if (this.estado != EstadoArriendo.SOLICITADO) {
            throw new ReglaNegocioException("Solo se puede marcar como ENTREGADO un arriendo en estado SOLICITADO.");
        }
        this.estado = EstadoArriendo.ENTREGADO;
    }

    public void marcarDevuelto() throws ReglaNegocioException {
        if (this.estado != EstadoArriendo.ENTREGADO) {
            throw new ReglaNegocioException("Solo se puede marcar como DEVUELTO un arriendo en estado ENTREGADO.");
        }
        this.estado = EstadoArriendo.DEVUELTO;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ReglaNegocioException {
        if (codigo == null || !codigo.trim().matches("^ARR-(00[1-9]|0[1-9][0-9]|[1-9][0-9]{2})$")) {
            throw new ReglaNegocioException("El código del arriendo debe tener el formato ARR-001 a ARR-999.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ReglaNegocioException {
        if (cliente == null) {
            throw new ReglaNegocioException("Debe asociar un cliente válido al arriendo.");
        }
        this.cliente = cliente;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) throws ReglaNegocioException {
        if (dias <= 0) {
            throw new ReglaNegocioException("La cantidad de días de arriendo debe ser mayor a 0.");
        }
        this.dias = dias;
    }

    public int getTarifaDiaria() {
        return tarifaDiaria;
    }

    public void setTarifaDiaria(int tarifaDiaria) throws ReglaNegocioException {
        if (tarifaDiaria <= 0) {
            throw new ReglaNegocioException("La tarifa diaria debe ser mayor a $0.");
        }
        this.tarifaDiaria = tarifaDiaria;
    }

    public EstadoArriendo getEstado() {
        return estado;
    }

    public void setEstado(EstadoArriendo estado) throws ReglaNegocioException {
        if (estado == null) {
            throw new ReglaNegocioException("El estado del arriendo no puede ser nulo.");
        }
        this.estado = estado;
    }

    // Getters auxiliares para facilitar el enlace de columnas en JavaFX TableView
    public String getNombreCliente() {
        return cliente != null ? cliente.getNombre() : "";
    }

    public String getCodigoCliente() {
        return cliente != null ? cliente.getCodigo() : "";
    }

    public int getTotal() {
        return calcularTotal();
    }

    @Override
    public String toString() {
        return codigo + " [" + getTipoEquipo() + "] - " + getNombreCliente() + " (" + estado + ")";
    }
}