package cl.duoc.trekrent.modelo;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;

public class ArriendoBicicleta extends Arriendo {
    private int aro;

    public ArriendoBicicleta() {
        super();
    }

    public ArriendoBicicleta(String codigo, Cliente cliente, int dias, int tarifaDiaria, int aro) throws ReglaNegocioException {
        super(codigo, cliente, dias, tarifaDiaria);
        setAro(aro);
    }

    public int getAro() {
        return aro;
    }

    public void setAro(int aro) throws ReglaNegocioException {
        if (aro <= 0) {
            throw new ReglaNegocioException("El aro de la bicicleta debe ser mayor a 0.");
        }
        this.aro = aro;
    }

    @Override
    public String getTipoEquipo() {
        return "BICICLETA";
    }

    @Override
    public String describirEquipo() {
        return "Bicicleta aro " + aro;
    }
}