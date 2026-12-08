package cl.duoc.trekrent.modelo;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;

public class ArriendoCarpa extends Arriendo {
    private int capacidadPersonas;

    public ArriendoCarpa() {
        super();
    }

    public ArriendoCarpa(String codigo, Cliente cliente, int dias, int tarifaDiaria, int capacidadPersonas) throws ReglaNegocioException {
        super(codigo, cliente, dias, tarifaDiaria);
        setCapacidadPersonas(capacidadPersonas);
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public void setCapacidadPersonas(int capacidadPersonas) throws ReglaNegocioException {
        if (capacidadPersonas <= 0) {
            throw new ReglaNegocioException("La capacidad de la carpa debe ser mayor a 0 personas.");
        }
        this.capacidadPersonas = capacidadPersonas;
    }

    @Override
    public String getTipoEquipo() {
        return "CARPA";
    }

    @Override
    public String describirEquipo() {
        return "Carpa para " + capacidadPersonas + (capacidadPersonas == 1 ? " persona" : " personas");
    }
}