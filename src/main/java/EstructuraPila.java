public class EstructuraPila {

    private int[] contenedor;
    private int indiceActual;
    private int capacidadMaxima;

    public EstructuraPila(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        this.contenedor = new int[capacidadMaxima];
        this.indiceActual = -1;
    }

    public void insertar(int valor) {
        if (!estaLlena()) {
            contenedor[++indiceActual] = valor;
        }
    }

    public int extraer() {
        if (!estaVacia()) {
            return contenedor[indiceActual--];
        }
        return -1;
    }

    public int cima() {
        if (!estaVacia()) {
            return contenedor[indiceActual];
        }
        return -1;
    }

    public boolean estaVacia() {
        return indiceActual == -1;
    }

    public boolean estaLlena() {
        return indiceActual == capacidadMaxima - 1;
    }

    public int[] obtenerContenido() {
        int[] copia = new int[indiceActual + 1];
        System.arraycopy(contenedor, 0, copia, 0, indiceActual + 1);
        return copia;
    }

    public int cantidadElementos() {
        return indiceActual + 1;
    }
}
