import javax.swing.*;
import java.awt.*;

public class PanelTorres extends JPanel {

    private EstructuraPila[] columnas;
    private int numeroDiscos;
    private int numeroTorres;
    private int totalMovimientos;
    private JLabel etiquetaContador;

    public PanelTorres(int numeroDiscos, int numeroTorres, JLabel etiquetaContador) {

        this.numeroDiscos = numeroDiscos;
        this.numeroTorres = numeroTorres;
        this.etiquetaContador = etiquetaContador;

        setBackground(Color.WHITE);

        totalMovimientos = 0;

        columnas = new EstructuraPila[numeroTorres];

        for (int i = 0; i < numeroTorres; i++) {
            columnas[i] = new EstructuraPila(numeroDiscos);
        }

        for (int i = numeroDiscos; i >= 1; i--) {
            columnas[0].insertar(i);
        }

        etiquetaContador.setText("Movimientos: 0");
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int anchoVentana = getWidth();
        int altoVentana = getHeight();

        g.setColor(Color.ORANGE);

        for (int i = 0; i < numeroTorres; i++) {
            int posicionX = anchoVentana / (numeroTorres * 2) + i * (anchoVentana / numeroTorres);
            g.fillRect(posicionX - 5, altoVentana / 4, 10, altoVentana / 2);
        }

        for (int i = 0; i < numeroTorres; i++) {

            int baseX = anchoVentana / (numeroTorres * 2) + i * (anchoVentana / numeroTorres);
            int baseY = altoVentana * 3 / 4;

            int[] discos = columnas[i].obtenerContenido();

            for (int j = 0; j < discos.length; j++) {

                int valor = discos[j];
                int anchoDisco = 20 + (valor * 20);

                g.setColor(obtenerColor(valor));
                g.fillRect(baseX - anchoDisco / 2, baseY - 20, anchoDisco, 20);

                g.setColor(Color.BLACK);
                g.drawRect(baseX - anchoDisco / 2, baseY - 20, anchoDisco, 20);

                baseY -= 25;
            }
        }
    }

    private Color obtenerColor(int numero) {

        if (numeroDiscos == 1) return Color.BLUE;

        float escala = (float) (numero - 1) / (numeroDiscos - 1) * 0.7f;
        return Color.getHSBColor(escala, 0.8f, 0.9f);
    }

    private boolean verificarMovimiento(int origen, int destino) {

        if (columnas[origen].estaVacia()) return false;
        if (columnas[destino].estaVacia()) return true;

        return columnas[origen].cima() < columnas[destino].cima();
    }

    private void moverElemento(int origen, int destino) {

        if (!verificarMovimiento(origen, destino)) return;

        int disco = columnas[origen].extraer();
        columnas[destino].insertar(disco);

        totalMovimientos++;

        SwingUtilities.invokeLater(() -> {
            etiquetaContador.setText("Movimientos: " + totalMovimientos);
            repaint();
        });

        System.out.printf("Movimiento %2d: Disco %d desde Torre %d hacia Torre %d%n",
                totalMovimientos, disco, origen, destino);

        esperarAnimacion();
    }

    private void esperarAnimacion() {
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void comenzarProceso() {

        if (numeroTorres == 3) {
            ejecutarTresTorres(numeroDiscos, 0, 2, 1);
        } else if (numeroTorres == 4) {
            ejecutarCuatroTorres(numeroDiscos, 0, 3);
        } else if (numeroTorres == 5) {
            ejecutarCincoTorres(numeroDiscos, 0, 4);
        }
    }

    private void ejecutarTresTorres(int cantidad, int inicio, int fin, int apoyo) {

        if (cantidad == 0) return;

        ejecutarTresTorres(cantidad - 1, inicio, apoyo, fin);
        moverElemento(inicio, fin);
        ejecutarTresTorres(cantidad - 1, apoyo, fin, inicio);
    }

    private void ejecutarCuatroTorres(int cantidad, int inicio, int fin) {

        if (cantidad == 0) return;

        if (cantidad == 1) {
            moverElemento(inicio, fin);
            return;
        }

        int division = cantidad / 2;

        int aux1 = -1, aux2 = -1;

        for (int i = 0; i < numeroTorres; i++) {
            if (i != inicio && i != fin) {
                if (aux1 == -1) aux1 = i;
                else aux2 = i;
            }
        }

        ejecutarCuatroTorres(division, inicio, aux1);
        ejecutarTresTorres(cantidad - division, inicio, fin, aux2);
        ejecutarCuatroTorres(division, aux1, fin);
    }

    private void ejecutarCincoTorres(int cantidad, int inicio, int fin) {

        if (cantidad == 0) return;

        if (cantidad == 1) {
            moverElemento(inicio, fin);
            return;
        }

        int division = Math.max(1, cantidad / 3);

        int[] apoyos = new int[3];
        int indice = 0;

        for (int i = 0; i < numeroTorres; i++) {
            if (i != inicio && i != fin && indice < 3) {
                apoyos[indice++] = i;
            }
        }

        ejecutarCincoTorres(division, inicio, apoyos[0]);
        ejecutarCuatroConApoyo(cantidad - division, inicio, fin, apoyos[1], apoyos[2]);
        ejecutarCincoTorres(division, apoyos[0], fin);
    }

    private void ejecutarCuatroConApoyo(int cantidad, int inicio, int fin, int aux1, int aux2) {

        if (cantidad == 0) return;

        if (cantidad == 1) {
            moverElemento(inicio, fin);
            return;
        }

        int division = cantidad / 2;

        ejecutarCuatroConApoyo(division, inicio, aux1, aux2, fin);
        ejecutarTresTorres(cantidad - division, inicio, fin, aux2);
        ejecutarCuatroConApoyo(division, aux1, fin, inicio, aux2);
    }
}
