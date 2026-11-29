package grafo;

// Resultado do passeio aleatório: um vértice e quantas vezes ele foi visitado
public class Visita<T> {
    private T valor;
    private int visitas;

    public Visita(T valor, int visitas) {
        this.valor = valor;
        this.visitas = visitas;
    }

    public T getValor() {
        return valor;
    }

    public int getVisitas() {
        return visitas;
    }

    @Override
    public String toString() {
        return valor + " (" + visitas + ")";
    }
}
