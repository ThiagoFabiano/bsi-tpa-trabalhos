package grafo;

public class Aresta<T> {
    private Vertice<T> destino;
    private float peso;

    public Aresta(Vertice<T> destino, float peso) {
        this.destino = destino;
        this.peso = peso;
    }

    public Vertice<T> getDestino() {
        return destino;
    }

    public float getPeso() {
        return peso;
    }
}
