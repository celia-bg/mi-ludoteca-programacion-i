package presentacion;

import dominio.*;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final String FICHERO = "ludoteca.txt";

    public static void main(String[] args) {
        Ludoteca ludoteca = new Ludoteca();

        // REQ-02: cargar los datos al arrancar, antes del menú
        ludoteca.cargar(FICHERO);

        try (Scanner sc = new Scanner(System.in)) {
            int opcion;
            do {
                mostrarMenu();
                opcion = leerEntero(sc, "Opción: ", 0, 4);
                switch (opcion) {
                    case 1 -> añadirJuego(sc, ludoteca);
                    case 2 -> {
                        System.out.println("=== Listado ===");
                        ludoteca.listar();
                    }
                    case 3 -> buscarJuego(sc, ludoteca);
                    case 4 -> mostrarEstadisticas(ludoteca);
                    case 0 -> System.out.println("Saliendo...");
                }
            } while (opcion != 0);
        } catch (NoSuchElementException e) {
            // La entrada se ha cerrado (Ctrl+D / Ctrl+Z): también se sale guardando
            System.out.println();
            System.out.println("Entrada cerrada. Saliendo...");
        } finally {
            // REQ-01: guardar al salir, se salga como se salga del menú
            ludoteca.guardar(FICHERO);
        }
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== LUDOTECA =====");
        System.out.println("1. Añadir juego");
        System.out.println("2. Listar juegos");
        System.out.println("3. Buscar por título");
        System.out.println("4. Estadísticas");
        System.out.println("0. Salir");
    }

    private static void añadirJuego(Scanner sc, Ludoteca ludoteca) {
        System.out.println("Tipo: 1. Normal  2. Rol  3. Deportivo  4. Estrategia  5. Online");
        int tipo = leerEntero(sc, "Tipo: ", 1, 5);

        String titulo = leerTexto(sc, "Título: ");
        if (ludoteca.buscarPorTitulo(titulo) != null) {
            System.out.println("Ya existe un juego con el título \"" + titulo + "\".");
            return;
        }
        String plataforma = leerTexto(sc, "Plataforma: ");
        int puntuacion = leerEntero(sc, "Puntuación (0-100): ", 0, 100);
        int horas = leerEntero(sc, "Horas jugadas: ", 0, Integer.MAX_VALUE);

        Videojuego juego = switch (tipo) {
            case 2 -> new VideojuegoRol(titulo, plataforma, puntuacion, horas,
                    leerEntero(sc, "Número de misiones: ", 0, Integer.MAX_VALUE));
            case 3 -> new VideojuegoDeportivo(titulo, plataforma, puntuacion, horas,
                    leerTexto(sc, "Deporte: "));
            case 4 -> new VideojuegoEstrategia(titulo, plataforma, puntuacion, horas,
                    leerTexto(sc, "Tipo de estrategia: "));
            case 5 -> new VideojuegoOnline(titulo, plataforma, puntuacion, horas,
                    leerEntero(sc, "Número de jugadores: ", 1, Integer.MAX_VALUE));
            default -> new Videojuego(titulo, plataforma, puntuacion, horas);
        };

        ludoteca.añadir(juego);
        System.out.println("Juego añadido.");
    }

    private static void buscarJuego(Scanner sc, Ludoteca ludoteca) {
        String titulo = leerTexto(sc, "Título a buscar: ");
        Videojuego encontrado = ludoteca.buscarPorTitulo(titulo);
        if (encontrado == null) {
            System.out.println("No existe ningún juego con el título \"" + titulo + "\".");
        } else {
            encontrado.mostrarFicha();
        }
    }

    private static void mostrarEstadisticas(Ludoteca ludoteca) {
        System.out.println("=== Estadísticas ===");
        System.out.println("Puntuación media: " + ludoteca.calcularPuntuacionMedia());
        Videojuego mejor = ludoteca.obtenerMejorValorado();
        if (mejor == null) {
            System.out.println("No hay juegos para elegir el mejor valorado.");
        } else {
            System.out.print("Mejor valorado: ");
            mejor.mostrarFicha();
        }
    }

    // ---------- Lectura robusta de datos (REQ-03) ----------

    /** Repite la pregunta hasta que el usuario escriba un entero entre min y max. */
    private static int leerEntero(Scanner sc, String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                validarRango(valor, min, max);
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("\"" + entrada + "\" no es un número entero. Inténtalo de nuevo.");
            } catch (DatoInvalidoException e) {
                System.out.println(e.getMessage() + " Inténtalo de nuevo.");
            }
        }
    }

    /** Repite la pregunta hasta que el usuario escriba un texto válido. */
    private static String leerTexto(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                validarTexto(entrada);
                return entrada;
            } catch (DatoInvalidoException e) {
                System.out.println(e.getMessage() + " Inténtalo de nuevo.");
            }
        }
    }

    private static void validarRango(int valor, int min, int max) throws DatoInvalidoException {
        if (valor < min) {
            throw new DatoInvalidoException("El valor no puede ser menor que " + min + ".");
        }
        if (valor > max) {
            throw new DatoInvalidoException("El valor no puede ser mayor que " + max + ".");
        }
    }

    private static void validarTexto(String texto) throws DatoInvalidoException {
        if (texto.isEmpty()) {
            throw new DatoInvalidoException("El texto no puede estar vacío.");
        }
        if (texto.contains(";")) {
            // El ';' es el separador del fichero: si se colara, la línea quedaría rota al cargar
            throw new DatoInvalidoException("El texto no puede contener ';'.");
        }
    }
}
