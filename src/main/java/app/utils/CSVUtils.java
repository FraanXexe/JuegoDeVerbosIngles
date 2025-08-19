package app.utils;

import app.models.Verb;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class CSVUtils {

    // CAMBIAR ESTA LÍNEA:
    private static final String FILE_PATH = "E:\\Spring Boot\\game\\verbos.csv";

    public static ObservableList<Verb> leerVerbosDesdeCSV() {
        ObservableList<Verb> lista = FXCollections.observableArrayList();

        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("Archivo no encontrado: " + FILE_PATH);
            return lista;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String linea;
            int lineaNumero = 0;
            while ((linea = br.readLine()) != null) {
                lineaNumero++;
                String[] datos = linea.split(",");

                // DEBUG: Mostrar información de cada línea
                System.out.println("Línea " + lineaNumero + ": " + linea);
                System.out.println("Columnas encontradas: " + datos.length);

                if (datos.length >= 7) {
                    lista.add(new Verb(datos[0], datos[1], datos[2], datos[3],
                            datos[4], datos[5], datos[6]));
                    System.out.println("Verbo agregado correctamente");
                } else if (datos.length >= 4) {
                    // SOLUCIÓN TEMPORAL: Agregar pronunciaciones vacías
                    String pronInf = datos.length > 4 ? datos[4] : "";
                    String pronPast = datos.length > 5 ? datos[5] : "";
                    String pronPart = datos.length > 6 ? datos[6] : "";

                    lista.add(new Verb(datos[0], datos[1], datos[2], datos[3],
                            pronInf, pronPast, pronPart));
                    System.out.println("Verbo agregado con pronunciaciones vacías");
                } else {
                    System.out.println("Línea ignorada por tener menos de 4 columnas");
                }
            }

            System.out.println("Total verbos cargados: " + lista.size());
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lista;
    }

    /*
        public static ObservableList<Verb> leerVerbosDesdeCSV() {
        ObservableList<Verb> lista = FXCollections.observableArrayList();

        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("Archivo no encontrado: " + FILE_PATH); // DEBUG
            return lista;
        }


        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length >= 7) { // CAMBIAR: 4 → 7
                    lista.add(new Verb(datos[0], datos[1], datos[2], datos[3],
                            datos[4], datos[5], datos[6]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lista;
    }
    */

    public static void guardarVerbosEnCSV(ObservableList<Verb> lista) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(FILE_PATH), StandardCharsets.UTF_8))) {
            for (Verb v : lista) {
                bw.write(v.getInfinitive() + "," +
                        v.getSimplePast() + "," +
                        v.getPastParticiple() + "," +
                        v.getSpanish());
                bw.newLine();
            }
        }
    }
}