package dominio;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class Ludoteca {

    private ArrayList<Videojuego> videojuegos;

    public Ludoteca() {
        this.videojuegos = new ArrayList<>();
    }

    public void añadir(Videojuego videojuego) {
        if (videojuego != null) {
            videojuegos.add(videojuego);
        }
    }

    public Videojuego buscarPorTitulo(String titulo) {
        for (Videojuego v : videojuegos) {
            if (v.getTitulo().equals(titulo)) {
                return v;
            }
        }
        return null;
    }

    public void listar() {
        if (videojuegos.isEmpty()) {
            System.out.println("La ludoteca está vacía.");
            return;
        }
        for (Videojuego v : videojuegos) {
            v.mostrarFicha();
        }
    }

    public double calcularPuntuacionMedia() {
        if (videojuegos.isEmpty()) {
            return 0;
        }
        int suma = 0;
        for (Videojuego v : videojuegos) {
            suma += v.getPuntuacion();
        }
        return (double) suma / videojuegos.size();
    }

    public Videojuego obtenerMejorValorado() {
        Videojuego mejor = null;
        for (Videojuego v : videojuegos) {
            if (mejor == null || v.getPuntuacion() > mejor.getPuntuacion()) {
                mejor = v;
            }
        }
        return mejor;
    }

    public void guardar(String ruta) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            for (Videojuego v : videojuegos) {
                pw.println(v.aLinea());
            }
            System.out.println("Ludoteca guardada en " + ruta);
        } catch (IOException e) {
            System.out.println("Error al guardar en " + ruta + ": " + e.getMessage());
        }
    }

    public void cargar(String ruta) {
        File fichero = new File(ruta);
        if (!fichero.exists()) {
            System.out.println("No existe el fichero " + ruta + ". Se empieza con la ludoteca vacía.");
            return;
        }

        // Se lee primero a una lista temporal: si el fichero está a medias o roto,
        // la colección real no se toca y la ludoteca no queda en un estado inconsistente.
        ArrayList<Videojuego> leidos = new ArrayList<>();
        int numeroLinea = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                leidos.add(crearDesdeLinea(linea));
            }
        } catch (IOException e) {
            System.out.println("Error de lectura en " + ruta + ": " + e.getMessage());
            System.out.println("No se ha podido abrir el fichero de datos. Se iniciará una nueva ludoteca vacía.");
            return;
        } catch (IllegalArgumentException e) { // incluye NumberFormatException
            System.out.println("Línea " + numeroLinea + " incorrecta en " + ruta + ": " + e.getMessage());
            System.out.println("No se ha podido abrir el fichero de datos. Se iniciará una nueva ludoteca vacía.");
            guardarCopiaDeSeguridad(fichero);
            return;
        }

        // Todo ha ido bien: ahora sí se sustituye la colección real
        videojuegos = leidos;
        System.out.println("Cargados " + leidos.size() + " juegos desde " + ruta);
    }

    // Al salir se guardará la ludoteca vacía encima del fichero roto; se hace antes
    // una copia para no perder los juegos que sí estaban bien y poder arreglarlo a mano.
    private void guardarCopiaDeSeguridad(File fichero) {
        Path copia = Paths.get(fichero.getPath() + ".corrupto");
        try {
            Files.copy(fichero.toPath(), copia, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Se ha guardado una copia del fichero original en " + copia);
        } catch (IOException e) {
            System.out.println("No se ha podido hacer copia del fichero original: " + e.getMessage());
        }
    }

    private Videojuego crearDesdeLinea(String linea) {
        String[] campos = linea.split(";");
        String tipo = campos[0];

        switch (tipo) {
            case "ONLINE":
                comprobarCampos(campos, 6);
                return new VideojuegoOnline(campos[1], campos[2], Integer.parseInt(campos[3]),
                        Integer.parseInt(campos[4]), Integer.parseInt(campos[5]));
            case "ROL":
                comprobarCampos(campos, 6);
                return new VideojuegoRol(campos[1], campos[2], Integer.parseInt(campos[3]),
                        Integer.parseInt(campos[4]), Integer.parseInt(campos[5]));
            case "DEPORTIVO":
                comprobarCampos(campos, 6);
                return new VideojuegoDeportivo(campos[1], campos[2], Integer.parseInt(campos[3]),
                        Integer.parseInt(campos[4]), campos[5]);
            case "ESTRATEGIA":
                comprobarCampos(campos, 6);
                return new VideojuegoEstrategia(campos[1], campos[2], Integer.parseInt(campos[3]),
                        Integer.parseInt(campos[4]), campos[5]);
            default:
                comprobarCampos(campos, 4);
                return new Videojuego(campos[0], campos[1], Integer.parseInt(campos[2]),
                        Integer.parseInt(campos[3]));
        }
    }

    private void comprobarCampos(String[] campos, int esperados) {
        if (campos.length != esperados) {
            throw new IllegalArgumentException("Se esperaban " + esperados
                    + " campos y hay " + campos.length);
        }
    }

    @Override
    public String toString() {
        String resultado = "";
        for (Videojuego v : videojuegos) {
            resultado += v.toString() + "\n";
        }
        return resultado;
    }
}
